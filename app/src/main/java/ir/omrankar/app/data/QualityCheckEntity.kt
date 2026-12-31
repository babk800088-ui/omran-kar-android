package ir.omrankar.app.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "quality_checks",
    indices = [Index(value = ["projectId", "category", "itemKey"], unique = true)]
)
data class QualityCheckEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val category: String,
    val itemKey: String,
    val isApproved: Boolean,
    val note: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)
