package com.example.data

import kotlinx.coroutines.flow.Flow

class ProxyProfileRepository(private val dao: ProxyProfileDao) {
    val allProfiles: Flow<List<ProxyProfile>> = dao.getAllProfiles()

    suspend fun getProfileById(id: Int): ProxyProfile? = dao.getProfileById(id)

    suspend fun insertProfile(profile: ProxyProfile): Long = dao.insertProfile(profile)

    suspend fun updateProfile(profile: ProxyProfile) = dao.updateProfile(profile)

    suspend fun deleteProfile(profile: ProxyProfile) = dao.deleteProfile(profile)

    suspend fun updatePing(id: Int, ping: Int) = dao.updatePing(id, ping)
}
