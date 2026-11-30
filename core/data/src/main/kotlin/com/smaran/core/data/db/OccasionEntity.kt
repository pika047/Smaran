package com.smaran.core.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.smaran.core.model.Occasion
import com.smaran.core.model.OccasionKind
import java.time.MonthDay

@Entity(tableName = "occasions", indices = [Index("month", "day")])
data class OccasionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** Stored by name ("Birthday"), so never rename an [OccasionKind] value without a migration. */
    val kind: OccasionKind,
    val name: String,
    val month: Int,
    val day: Int,
    val year: Int?,
    val calendarEventId: Long?,
)

fun OccasionEntity.toModel() = Occasion(id, kind, name, MonthDay.of(month, day), year, calendarEventId)
