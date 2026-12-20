package com.example.ocula_app.domain.repository

import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.domain.model.AuthUser
import com.example.ocula_app.domain.model.SessionState
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun observeSession(): Flow<SessionState>
    suspend fun restore(): AppResult<AuthUser?>
    suspend fun loginTeacher(email: String, password: String): AppResult<AuthUser>
    suspend fun loginStudent(studentCode: String, pin: String): AppResult<AuthUser>
    suspend fun registerTeacher(displayName: String, email: String, password: String): AppResult<AuthUser>
    suspend fun registerStudent(displayName: String, studentCode: String, pin: String): AppResult<AuthUser>
    suspend fun logout(): AppResult<Unit>
    suspend fun currentUser(): AppResult<AuthUser>
}