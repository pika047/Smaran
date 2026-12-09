package com.smaran.core.drive

import com.smaran.core.domain.backup.BackupAccess
import com.smaran.core.domain.backup.BackupStoreException
import com.smaran.core.domain.backup.BackupStoreException.Reason
import com.smaran.core.domain.backup.RemoteBackupInfo
import com.smaran.core.domain.backup.RemoteBackupStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.time.Instant
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Keeps the backup in the person's Google Drive "app data" folder: hidden from them and from
 * every other app, and only reachable by Smaran signed in to the same Google account.
 * Uses the Drive REST API directly, to avoid pulling in Google's large client libraries.
 */
@Singleton
internal class DriveAppDataStore @Inject constructor() : RemoteBackupStore {

    override suspend fun find(access: BackupAccess): RemoteBackupInfo? = io {
        newestFile(access)?.let { RemoteBackupInfo(it.modifiedTime, it.size) }
    }

    /**
     * Uploads a new file first and only then deletes older ones, so a failed upload
     * (for example, the internet dropping halfway) never leaves the person without a backup.
     */
    override suspend fun save(access: BackupAccess, bytes: ByteArray) = io {
        val older = listFiles(access)
        upload(access, bytes)
        older.forEach { file ->
            runCatching { call(access, "DELETE", "$API/files/${file.id}") }
        }
    }

    override suspend fun load(access: BackupAccess): ByteArray? = io {
        newestFile(access)?.let { call(access, "GET", "$API/files/${it.id}?alt=media") }
    }

    override suspend fun accountName(access: BackupAccess): String? = io {
        runCatching {
            val about = JSONObject(String(call(access, "GET", "$API/about?fields=user(emailAddress)")))
            about.optJSONObject("user")?.optString("emailAddress")?.takeIf { it.isNotBlank() }
        }.getOrNull()
    }

    private fun newestFile(access: BackupAccess): DriveFile? = listFiles(access).maxByOrNull { it.modifiedTime }

    private fun listFiles(access: BackupAccess): List<DriveFile> {
        val query = URLEncoder.encode("name = '$FILE_NAME' and trashed = false", "UTF-8")
        val fields = URLEncoder.encode("files(id,modifiedTime,size)", "UTF-8")
        val json = JSONObject(
            String(call(access, "GET", "$API/files?spaces=appDataFolder&q=$query&fields=$fields&pageSize=20")),
        )
        val files: JSONArray = json.optJSONArray("files") ?: return emptyList()
        return List(files.length()) { i ->
            val f = files.getJSONObject(i)
            DriveFile(f.getString("id"), Instant.parse(f.getString("modifiedTime")), f.optString("size", "0").toLong())
        }
    }

    private fun upload(access: BackupAccess, bytes: ByteArray) {
        val boundary = "smaran-" + UUID.randomUUID()
        val metadata = JSONObject()
            .put("name", FILE_NAME)
            .put("parents", JSONArray().put("appDataFolder"))
            .toString()
        val body = buildString {
            append("--$boundary\r\n")
            append("Content-Type: application/json; charset=UTF-8\r\n\r\n")
            append(metadata).append("\r\n")
            append("--$boundary\r\n")
            append("Content-Type: application/octet-stream\r\n\r\n")
        }.toByteArray() + bytes + "\r\n--$boundary--\r\n".toByteArray()

        call(
            access,
            "POST",
            "$UPLOAD_API/files?uploadType=multipart&fields=id",
            body = body,
            contentType = "multipart/related; boundary=$boundary",
        )
    }

    private fun call(
        access: BackupAccess,
        method: String,
        url: String,
        body: ByteArray? = null,
        contentType: String? = null,
    ): ByteArray {
        val connection = try {
            URL(url).openConnection() as HttpURLConnection
        } catch (e: IOException) {
            throw BackupStoreException(Reason.NoInternet, e)
        }
        try {
            connection.requestMethod = method
            connection.connectTimeout = CONNECT_TIMEOUT_MS
            connection.readTimeout = READ_TIMEOUT_MS
            connection.setRequestProperty("Authorization", "Bearer ${access.token}")
            if (body != null) {
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", contentType)
                connection.setFixedLengthStreamingMode(body.size)
                connection.outputStream.use { it.write(body) }
            }
            val code = connection.responseCode
            if (code in 200..299) return connection.inputStream.use { it.readBytes() }

            val error = connection.errorStream?.use { String(it.readBytes()) }.orEmpty()
            throw BackupStoreException(
                when {
                    code == 401 -> Reason.AccessExpired
                    "storageQuotaExceeded" in error -> Reason.StorageFull
                    else -> Reason.Unknown
                },
                IOException("Drive answered $code for $method"),
            )
        } catch (e: IOException) {
            // No connection, the connection dropped, or Drive took too long to answer.
            throw BackupStoreException(Reason.NoInternet, e)
        } finally {
            connection.disconnect()
        }
    }

    private suspend fun <T> io(block: () -> T): T = withContext(Dispatchers.IO) { block() }

    private data class DriveFile(val id: String, val modifiedTime: Instant, val size: Long)

    private companion object {
        const val API = "https://www.googleapis.com/drive/v3"
        const val UPLOAD_API = "https://www.googleapis.com/upload/drive/v3"
        const val FILE_NAME = "smaran-backup.bin"
        const val CONNECT_TIMEOUT_MS = 15_000
        const val READ_TIMEOUT_MS = 60_000
    }
}
