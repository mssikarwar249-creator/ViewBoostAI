package com.example.data.local

import android.database.sqlite.SQLiteConstraintException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.withContext
import java.security.SecureRandom
import java.util.Locale

sealed interface AuthError {
    data object EmailAlreadyExists : AuthError
    data object InvalidCredentials : AuthError
    data object GenericFailure : AuthError
}

sealed interface AuthResult<out T> {
    data class Success<T>(val data: T) : AuthResult<T>
    data class Error(val error: AuthError) : AuthResult<Nothing>
}

@OptIn(ExperimentalCoroutinesApi::class)
class AuthRepository(
    private val userDao: UserDao,
    private val sessionManager: SessionManager,
) {
    val activeUserId: Flow<Long?> = sessionManager.activeUserId
    val guestLanguage: Flow<String> = sessionManager.guestLanguage
    val isDarkTheme: Flow<Boolean> = sessionManager.isDarkTheme

    val currentUser: Flow<UserEntity?> = sessionManager.activeUserId.flatMapLatest { id ->
        if (id == null) flowOf(null) else userDao.observeUserById(id)
    }

    val customCategories: Flow<List<CustomCategoryEntity>> = sessionManager.activeUserId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else userDao.observeCustomCategories(id)
    }

    suspend fun register(
        fullName: String,
        email: String,
        password: String,
        primaryCategoryId: String,
        channelHandle: String,
        preferredLanguage: String,
    ): AuthResult<UserEntity> = withContext(Dispatchers.IO) {
        try {
            val normalizedEmail = email.trim().lowercase(Locale.ROOT)
            if (userDao.getUserByEmail(normalizedEmail) != null) {
                return@withContext AuthResult.Error(AuthError.EmailAlreadyExists)
            }
            val hashed = PasswordHasher.hashPassword(password)
            val newUser = UserEntity(
                fullName = fullName.trim(),
                email = normalizedEmail,
                passwordHash = hashed.hashBase64,
                passwordSalt = hashed.saltBase64,
                preferredLanguage = if (preferredLanguage == "en") "en" else "hi",
                planTier = "FREE",
                primaryCategoryId = primaryCategoryId,
                channelHandle = channelHandle.trim(),
                referralCode = generateReferralCode(),
                isDarkTheme = sessionManager.isDarkTheme.value,
            )
            val id = userDao.insertUser(newUser)
            val saved = newUser.copy(id = id)
            sessionManager.setLanguage(saved.preferredLanguage)
            sessionManager.setActiveUser(id)
            AuthResult.Success(saved)
        } catch (_: SQLiteConstraintException) {
            AuthResult.Error(AuthError.EmailAlreadyExists)
        } catch (_: Exception) {
            AuthResult.Error(AuthError.GenericFailure)
        }
    }

    suspend fun login(email: String, password: String): AuthResult<UserEntity> =
        withContext(Dispatchers.IO) {
            try {
                val normalizedEmail = email.trim().lowercase(Locale.ROOT)
                val user = userDao.getUserByEmail(normalizedEmail)
                    ?: return@withContext AuthResult.Error(AuthError.InvalidCredentials)

                val valid = PasswordHasher.verifyPassword(
                    password = password,
                    expectedHashBase64 = user.passwordHash,
                    saltBase64 = user.passwordSalt,
                )
                if (!valid) {
                    return@withContext AuthResult.Error(AuthError.InvalidCredentials)
                }
                sessionManager.setLanguage(user.preferredLanguage)
                sessionManager.setDarkTheme(user.isDarkTheme)
                sessionManager.setActiveUser(user.id)
                AuthResult.Success(user)
            } catch (_: Exception) {
                AuthResult.Error(AuthError.GenericFailure)
            }
        }

    suspend fun loginOrCreateDeviceGoogleUser(
        email: String,
        displayName: String,
        preferredLanguage: String,
    ): AuthResult<UserEntity> = withContext(Dispatchers.IO) {
        try {
            val normalizedEmail = email.trim().lowercase(Locale.ROOT)
            val existing = userDao.getUserByEmail(normalizedEmail)
            if (existing != null) {
                sessionManager.setLanguage(existing.preferredLanguage)
                sessionManager.setDarkTheme(existing.isDarkTheme)
                sessionManager.setDeviceGoogleEmail(normalizedEmail)
                sessionManager.setActiveUser(existing.id)
                return@withContext AuthResult.Success(existing)
            }

            // Generate random high-entropy secret for local entity schema compatibility
            val randomBytes = ByteArray(24)
            SecureRandom().nextBytes(randomBytes)
            val randomSecret = randomBytes.joinToString("") { "%02x".format(it) }
            val hashed = PasswordHasher.hashPassword(randomSecret)
            val safeName = displayName.trim().ifBlank { normalizedEmail.substringBefore('@') }

            val newUser = UserEntity(
                fullName = safeName,
                email = normalizedEmail,
                passwordHash = hashed.hashBase64,
                passwordSalt = hashed.saltBase64,
                preferredLanguage = if (preferredLanguage == "en") "en" else "hi",
                planTier = "FREE",
                primaryCategoryId = "technology",
                channelHandle = "",
                referralCode = generateReferralCode(),
                isDarkTheme = sessionManager.isDarkTheme.value,
            )
            val id = userDao.insertUser(newUser)
            val saved = newUser.copy(id = id)
            sessionManager.setLanguage(saved.preferredLanguage)
            sessionManager.setDeviceGoogleEmail(normalizedEmail)
            sessionManager.setActiveUser(id)
            AuthResult.Success(saved)
        } catch (_: Exception) {
            AuthResult.Error(AuthError.GenericFailure)
        }
    }

    suspend fun updateLanguage(languageCode: String, user: UserEntity?) = withContext(Dispatchers.IO) {
        val code = if (languageCode == "en") "en" else "hi"
        sessionManager.setLanguage(code)
        if (user != null) {
            userDao.updateUser(user.copy(preferredLanguage = code))
        }
    }

    suspend fun updateTheme(isDark: Boolean, user: UserEntity?) = withContext(Dispatchers.IO) {
        sessionManager.setDarkTheme(isDark)
        if (user != null) {
            userDao.updateUser(user.copy(isDarkTheme = isDark))
        }
    }

    suspend fun updateProfile(
        user: UserEntity,
        fullName: String,
        channelHandle: String,
        primaryCategoryId: String,
    ) = withContext(Dispatchers.IO) {
        userDao.updateUser(
            user.copy(
                fullName = fullName.trim(),
                channelHandle = channelHandle.trim(),
                primaryCategoryId = primaryCategoryId,
            ),
        )
    }

    suspend fun addCustomCategory(userId: Long, name: String) = withContext(Dispatchers.IO) {
        val trimmed = name.trim()
        if (trimmed.isNotEmpty()) {
            userDao.insertCustomCategory(
                CustomCategoryEntity(
                    ownerUserId = userId,
                    name = trimmed,
                ),
            )
        }
    }

    suspend fun removeCustomCategory(userId: Long, categoryId: Long) = withContext(Dispatchers.IO) {
        userDao.deleteCustomCategory(categoryId, userId)
    }

    fun logout() {
        sessionManager.clearSession()
    }

    suspend fun deleteAccountAndData(userId: Long) = withContext(Dispatchers.IO) {
        userDao.deleteAllCustomCategoriesForUser(userId)
        userDao.deleteUserById(userId)
        sessionManager.clearSession()
    }

    private fun generateReferralCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val random = SecureRandom()
        val suffix = buildString {
            repeat(6) {
                append(chars[random.nextInt(chars.length)])
            }
        }
        return "VB-$suffix"
    }
}
