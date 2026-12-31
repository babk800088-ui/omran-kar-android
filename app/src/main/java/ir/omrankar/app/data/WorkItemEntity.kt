package ir.omrankar.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "work_items")
data class WorkItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val title: String,
    val unit: String,
    val estimatedQuantity: Double,
    val executedQuantity: Double = 0.0,
    val unitPrice: Double = 0.0,
    val notes: String = "",
    val sectionName: String = "سایر",
    val createdAt: Long = System.currentTimeMillis()
) {
    val quantityDifference: Double get() = executedQuantity - estimatedQuantity
    val estimatedCost: Double get() = estimatedQuantity * unitPrice
    val executedCost: Double get() = executedQuantity * unitPrice
}
