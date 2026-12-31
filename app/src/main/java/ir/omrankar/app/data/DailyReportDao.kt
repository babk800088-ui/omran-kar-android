package ir.omrankar.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyReportDao {
    @Query("SELECT * FROM daily_reports ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<DailyReportEntity>>

    @Insert
    suspend fun insert(report: DailyReportEntity): Long

    @Delete
    suspend fun delete(report: DailyReportEntity)

    @Query("DELETE FROM daily_reports WHERE projectId = :projectId")
    suspend fun deleteForProject(projectId: Long)
}
