package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProxyProfileDao {
    @Query("SELECT * FROM proxy_profiles ORDER BY id DESC")
    fun getAllProfiles(): Flow<List<ProxyProfile>>

    @Query("SELECT * FROM proxy_profiles WHERE id = :id LIMIT 1")
    suspend fun getProfileById(id: Int): ProxyProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: ProxyProfile): Long

    @Update
    suspend fun updateProfile(profile: ProxyProfile)

    @Delete
    suspend fun deleteProfile(profile: ProxyProfile)

    @Query("UPDATE proxy_profiles SET ping = :ping WHERE id = :id")
    suspend fun updatePing(id: Int, ping: Int)
}
