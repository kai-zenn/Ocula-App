package com.example.ocula_app.domain.repository

import com.example.ocula_app.domain.model.StoredSession

interface SessionStore {
    suspend fun read(): StoredSession?
    suspend fun write(session: StoredSession)
    suspend fun clear()
}