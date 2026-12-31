package ir.omrankar.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkMeasurementDao {
    @Query("SELECT * FROM work_measurements ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<WorkMeasurementEntity>>

    @Query("SELECT * FROM work_measurements WHERE workItemId = :workItemId ORDER BY createdAt ASC")
    fun observeForWorkItem(workItemId: Long): Flow<List<WorkMeasurementEntity>>

    @Insert
    suspend fun insert(item: WorkMeasurementEntity): Long

    @Query("SELECT COALESCE(SUM(quantity), 0) FROM work_measurements WHERE workItemId = :workItemId")
    suspend fun totalQuantity(workItemId: Long): Double

    @Delete
    suspend fun delete(item: WorkMeasurementEntity)

    @Query("DELETE FROM work_measurements WHERE workItemId IN (SELECT id FROM work_items WHERE projectId = :projectId)")
    suspend fun deleteForProject(projectId: Long)
}