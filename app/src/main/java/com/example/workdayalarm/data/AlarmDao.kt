package com.example.workdayalarm.data
import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Dao
interface AlarmDao {
    @Query("SELECT * FROM alarms ORDER BY hour, minute") fun observeAll(): Flow<List<AlarmEntity>>
    @Query("SELECT * FROM alarms WHERE enabled = 1") suspend fun getEnabled(): List<AlarmEntity>
    @Query("SELECT * FROM alarms WHERE id = :id") suspend fun getById(id: Long): AlarmEntity?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsert(alarm: AlarmEntity): Long
    @Update suspend fun update(alarm: AlarmEntity)
    @Delete suspend fun delete(alarm: AlarmEntity)
}