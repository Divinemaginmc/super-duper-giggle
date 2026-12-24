package me.rerere.vexiahub.data.db

import androidx.room.withTransaction
import me.rerere.vexiahub.service.chat.CommandTransactionRunner

/** Main-database transaction adapter for durable command authority state. */
class RoomCommandTransactionRunner(
    private val database: AppDatabase,
) : CommandTransactionRunner {
    override suspend fun <T> inTransaction(block: suspend () -> T): T =
        database.withTransaction { block() }
}
