package me.rerere.vexiahub.data.favorite

import me.rerere.vexiahub.data.db.entity.FavoriteEntity
import me.rerere.vexiahub.data.model.FavoriteType

interface FavoriteAdapter<T> {
    val type: FavoriteType

    fun buildRefKey(target: T): String

    fun buildFavoriteEntity(
        target: T,
        existing: FavoriteEntity? = null,
        now: Long = System.currentTimeMillis()
    ): FavoriteEntity
}
