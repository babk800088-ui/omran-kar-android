package ir.omrankar.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "work_measurements", indices = [androidx.room.Index("workItemId")])
data class WorkMeasurementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workItemId: Long,
    val description: String,
    val method: String,
    val length: Double = 0.0,
    val width: Double = 0.0,
    val height: Double = 0.0,
    val count: Double = 1.0,
    val quantity: Double,
    val createdAt: Long = System.currentTimeMillis()
)