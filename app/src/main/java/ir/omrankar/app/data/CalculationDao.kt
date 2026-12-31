package ir.omrankar.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CalculationDao {
    @Query("SELECT * FROM calculations ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<CalculationEntity>>

    @Query("SELECT * FROM calculations WHERE projectId = :projectId ORDER BY createdAt DESC")
    fun observeForProject(projectId: Long): Flow<List<CalculationEntity>>

    @Insert
    suspend fun insert(calculation: CalculationEntity): Long

    @Delete
    suspend fun delete(calculation: CalculationEntity)

    @Query("DELETE FROM calculations WHERE projectId = :projectId")
    suspend fun deleteForProject(projectId: Long)
}
