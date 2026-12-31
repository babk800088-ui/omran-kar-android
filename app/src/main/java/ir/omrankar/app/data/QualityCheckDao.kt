package ir.omrankar.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QualityCheckDao {
    @Query("SELECT * FROM quality_checks ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<QualityCheckEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(check: QualityCheckEntity)

    @Query("DELETE FROM quality_checks WHERE projectId = :projectId AND category = :category AND itemKey = :itemKey")
    suspend fun clear(projectId: Long, category: String, itemKey: String)

    @Query("DELETE FROM quality_checks WHERE projectId = :projectId")
    suspend fun deleteForProject(projectId: Long)
}
