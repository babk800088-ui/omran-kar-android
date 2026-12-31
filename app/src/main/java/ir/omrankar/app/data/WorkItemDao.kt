package ir.omrankar.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkItemDao {
    @Query("SELECT * FROM work_items ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<WorkItemEntity>>

    @Query("SELECT * FROM work_items WHERE projectId = :projectId ORDER BY createdAt DESC")
    fun observeForProject(projectId: Long): Flow<List<WorkItemEntity>>

    @Insert
    suspend fun insert(item: WorkItemEntity): Long

    @Query("SELECT * FROM work_items WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): WorkItemEntity?

    @Update
    suspend fun update(item: WorkItemEntity)

    @Delete
    suspend fun delete(item: WorkItemEntity)

    @Query("DELETE FROM work_items WHERE projectId = :projectId")
    suspend fun deleteForProject(projectId: Long)
}
