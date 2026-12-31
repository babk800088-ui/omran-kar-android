package ir.omrankar.app.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "daily_reports", indices = [Index("projectId"), Index("createdAt")])
data class DailyReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val reportDate: String,
    val workforce: String = "",
    val equipment: String = "",
    val weather: String = "",
    val activities: String = "",
    val obstacles: String = "",
    val photoUris: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
