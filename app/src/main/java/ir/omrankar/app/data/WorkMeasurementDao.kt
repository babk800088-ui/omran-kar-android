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

    @Delete
    suspend fun delete(item: WorkMeasurementEntity)
}