package com.example.data.local

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

class AbExperimentRepository(
    private val dao: AbExperimentDao,
    private val sessionManager: SessionManager,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    val experimentsForCurrentUser: Flow<List<AbExperimentEntity>> =
        sessionManager.activeUserId.flatMapLatest { userId ->
            if (userId == null) flowOf(emptyList()) else dao.observeForUser(userId)
        }

    suspend fun createExperiment(
        userId: Long,
        videoTitle: String,
        experimentType: String,
        variantA: String,
        variantB: String,
        hypothesis: String,
    ) {
        dao.insert(
            AbExperimentEntity(
                ownerUserId = userId,
                videoTitle = videoTitle.trim(),
                experimentType = experimentType,
                variantA = variantA.trim(),
                variantB = variantB.trim(),
                hypothesis = hypothesis.trim(),
                status = AbExperimentEntity.STATUS_PLANNING,
            ),
        )
    }

    suspend fun cycleStatus(id: Long, userId: Long, currentStatus: String) {
        dao.updateStatus(id, userId, AbExperimentEntity.nextStatus(currentStatus))
    }

    suspend fun saveResults(id: Long, userId: Long, ctrA: Double?, ctrB: Double?) {
        val nextStatus = if (ctrA != null && ctrB != null) {
            AbExperimentEntity.STATUS_CONCLUDED
        } else {
            AbExperimentEntity.STATUS_RUNNING
        }
        dao.updateResults(
            id = id,
            userId = userId,
            ctrA = ctrA?.coerceIn(0.0, 100.0),
            ctrB = ctrB?.coerceIn(0.0, 100.0),
            status = nextStatus,
        )
    }

    suspend fun deleteExperiment(id: Long, userId: Long) {
        dao.deleteById(id, userId)
    }

    suspend fun clearAllForUser(userId: Long) {
        dao.deleteAllForUser(userId)
    }
}
