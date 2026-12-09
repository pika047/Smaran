package com.smaran.core.domain.backup

import com.smaran.core.model.Note
import com.smaran.core.model.NotebookNote
import com.smaran.core.model.Occasion
import com.smaran.core.model.OccasionKind
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.MonthDay
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

/**
 * The backup file's layout, independent of the database, so a backup made by one version of
 * the app can be read by later ones.
 *
 * Header: "SMARAN" magic, format version (1 byte), lock method (1 byte, see [BackupSealer]).
 * Body: the sealed, gzip-compressed records.
 *
 * Phone calendar event ids are left out on purpose: they mean nothing on another phone.
 */
object BackupFile {
    const val FORMAT_VERSION: Byte = 1
    private val MAGIC = "SMARAN".toByteArray(Charsets.US_ASCII)
    private const val HEADER_SIZE = 8
    private const val MAX_ITEMS = 1_000_000
    private const val MAX_TEXT_BYTES = 4 * 1024 * 1024

    fun write(snapshot: BackupSnapshot, sealer: BackupSealer): ByteArray {
        val body = ByteArrayOutputStream()
        DataOutputStream(GZIPOutputStream(body)).use { out -> out.writeSnapshot(snapshot) }
        return MAGIC + byteArrayOf(FORMAT_VERSION, sealer.method) + sealer.seal(body.toByteArray())
    }

    /** Reads a backup made by [write]. [sealerFor] gives the sealer for a lock method, or null if unknown. */
    fun read(bytes: ByteArray, sealerFor: (method: Byte) -> BackupSealer?): BackupSnapshot {
        if (bytes.size < HEADER_SIZE || !bytes.copyOfRange(0, MAGIC.size).contentEquals(MAGIC)) {
            throw BackupFormatException(BackupFormatException.Problem.NotABackup)
        }
        val version = bytes[MAGIC.size]
        if (version > FORMAT_VERSION) throw BackupFormatException(BackupFormatException.Problem.MadeByNewerApp)
        val sealer = sealerFor(bytes[MAGIC.size + 1])
            ?: throw BackupFormatException(BackupFormatException.Problem.UnknownLock)
        return try {
            val plain = sealer.open(bytes.copyOfRange(HEADER_SIZE, bytes.size))
            DataInputStream(GZIPInputStream(ByteArrayInputStream(plain))).use { it.readSnapshot() }
        } catch (e: BackupFormatException) {
            throw e
        } catch (e: Exception) {
            // IOException, a bad enum name, or an impossible date all mean a damaged file.
            throw BackupFormatException(BackupFormatException.Problem.Damaged, e)
        }
    }

    private fun DataOutputStream.writeSnapshot(s: BackupSnapshot) {
        writeLong(s.takenAt.toEpochMilli())

        writeInt(s.notes.size)
        s.notes.forEach { n ->
            writeLong(n.id)
            writeText(n.text)
            writeLong(n.date.toEpochDay())
            writeInt(n.remindAt?.toSecondOfDay() ?: -1)
            writeBoolean(n.isDone)
            writeLong(n.createdAt.toEpochMilli())
            writeOptionalInstant(n.snoozedUntil)
        }

        writeInt(s.notebook.size)
        s.notebook.forEach { n ->
            writeLong(n.id)
            writeText(n.text)
            writeLong(n.createdAt.toEpochMilli())
            writeLong(n.updatedAt.toEpochMilli())
        }

        writeInt(s.occasions.size)
        s.occasions.forEach { o ->
            writeLong(o.id)
            writeText(o.kind.name)
            writeText(o.name)
            writeInt(o.monthDay.monthValue)
            writeInt(o.monthDay.dayOfMonth)
        }
    }

    private fun DataInputStream.readSnapshot(): BackupSnapshot {
        val takenAt = Instant.ofEpochMilli(readLong())
        val notes = List(readCount()) {
            Note(
                id = readLong(),
                text = readText(),
                date = LocalDate.ofEpochDay(readLong()),
                remindAt = readInt().takeIf { it >= 0 }?.let { LocalTime.ofSecondOfDay(it.toLong()) },
                isDone = readBoolean(),
                createdAt = Instant.ofEpochMilli(readLong()),
                snoozedUntil = readOptionalInstant(),
            )
        }
        val notebook = List(readCount()) {
            NotebookNote(
                id = readLong(),
                text = readText(),
                createdAt = Instant.ofEpochMilli(readLong()),
                updatedAt = Instant.ofEpochMilli(readLong()),
            )
        }
        val occasions = List(readCount()) {
            Occasion(
                id = readLong(),
                kind = OccasionKind.valueOf(readText()),
                name = readText(),
                monthDay = MonthDay.of(readInt(), readInt()),
                calendarEventId = null,
            )
        }
        return BackupSnapshot(takenAt, notes, notebook, occasions)
    }

    private fun DataOutputStream.writeText(text: String) {
        val bytes = text.toByteArray(Charsets.UTF_8)
        writeInt(bytes.size)
        write(bytes)
    }

    private fun DataInputStream.readText(): String {
        val size = readInt()
        if (size !in 0..MAX_TEXT_BYTES) throw IOException("Text size out of range: $size")
        return String(ByteArray(size).also { readFully(it) }, Charsets.UTF_8)
    }

    private fun DataInputStream.readCount(): Int =
        readInt().also { if (it !in 0..MAX_ITEMS) throw IOException("Count out of range: $it") }

    private fun DataOutputStream.writeOptionalInstant(value: Instant?) {
        writeBoolean(value != null)
        if (value != null) writeLong(value.toEpochMilli())
    }

    private fun DataInputStream.readOptionalInstant(): Instant? =
        if (readBoolean()) Instant.ofEpochMilli(readLong()) else null
}

/** The backup could not be read. */
class BackupFormatException(val problem: Problem, cause: Throwable? = null) : Exception(problem.name, cause) {
    enum class Problem { NotABackup, MadeByNewerApp, UnknownLock, Damaged }
}
