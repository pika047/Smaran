package com.smaran.core.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.smaran.core.model.Birthday
import java.time.MonthDay

@Entity(tableName = "birthdays", indices = [Index("month", "day")])
data class BirthdayEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val month: Int,
    val day: Int,
    val year: Int?,
    val calendarEventId: Long?,
)

fun BirthdayEntity.toModel() = Birthday(id, name, MonthDay.of(month, day), year, calendarEventId)
