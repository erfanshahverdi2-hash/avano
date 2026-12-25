package com.avano.data.repository

import com.avano.data.local.dao.DietDao
import com.avano.data.local.dao.ProfileDao
import com.avano.data.local.entity.DietPlanEntity
import com.avano.data.local.entity.ProfileEntity
import kotlinx.coroutines.flow.Flow


class ProfileRepository constructor(
    private val profileDao: ProfileDao,
    private val dietDao: DietDao
) {
    fun observeProfile(): Flow<ProfileEntity?> = profileDao.observe()
    suspend fun profile(): ProfileEntity? = profileDao.get()
    suspend fun saveProfile(p: ProfileEntity) = profileDao.upsert(p)

    fun observeLatestPlan(): Flow<DietPlanEntity?> = dietDao.observeLatest()
    suspend fun savePlan(plan: DietPlanEntity) = dietDao.insert(plan)
}
