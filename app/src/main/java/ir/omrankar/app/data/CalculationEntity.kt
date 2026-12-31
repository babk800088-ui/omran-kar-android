package ir.omrankar.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calculations")
data class CalculationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long? = null,
    val title: String,
    val formula: String,
    val resultValue: Double,
    val unit: String,
    val createdAt: Long = System.currentTimeMillis()
)
