package me.rerere.vexiahub.ui.pages.chat

import android.app.Application
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.insertSeparators
import androidx.paging.map
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import me.rerere.vexiahub.data.datastore.SettingsStore
import me.rerere.vexiahub.data.repository.ConversationRepository
import java.time.LocalDate
import java.time.ZoneId

class ChatDrawerVM(
    private val context: Application,
    settingsStore: SettingsStore,
    conversationRepo: ConversationRepository,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    val conversations: Flow<PagingData<ConversationListItem>> =
        settingsStore.settingsFlow
            .map { it.assistantId }
            .distinctUntilChanged()
            .flatMapLatest { assistantId ->
                conversationRepo.getConversationsOfAssistantPaging(assistantId)
            }
            .map { pagingData ->
                val today = LocalDate.now()
                pagingData
                    .map { ConversationListItem.Item(it) }
                    .insertSeparators { before, after ->
                        val beforeGroup = (before as? ConversationListItem.Item)
                            ?.conversation?.updateAt
                            ?.atZone(ZoneId.systemDefault())
                            ?.toLocalDate()
                            ?.historyGroup(today)
                        val afterGroup = (after as? ConversationListItem.Item)
                            ?.conversation?.updateAt
                            ?.atZone(ZoneId.systemDefault())
                            ?.toLocalDate()
                            ?.historyGroup(today)
                        when {
                            before == null && after is ConversationListItem.Item -> {
                                if (after.conversation.isPinned) {
                                    ConversationListItem.PinnedHeader
                                } else {
                                    ConversationListItem.DateHeader(
                                        date = after.conversation.updateAt
                                            .atZone(ZoneId.systemDefault())
                                            .toLocalDate(),
                                        label = afterGroup.orEmpty(),
                                    )
                                }
                            }

                            before is ConversationListItem.Item &&
                                after is ConversationListItem.Item &&
                                before.conversation.isPinned &&
                                !after.conversation.isPinned -> {
                                ConversationListItem.DateHeader(
                                    date = after.conversation.updateAt
                                        .atZone(ZoneId.systemDefault())
                                        .toLocalDate(),
                                    label = afterGroup.orEmpty(),
                                )
                            }

                            after is ConversationListItem.Item &&
                                !after.conversation.isPinned &&
                                beforeGroup != null && afterGroup != null &&
                                beforeGroup != afterGroup -> {
                                ConversationListItem.DateHeader(
                                    date = after.conversation.updateAt
                                        .atZone(ZoneId.systemDefault())
                                        .toLocalDate(),
                                    label = afterGroup,
                                )
                            }

                            else -> null
                        }
                    }
            }
            .cachedIn(viewModelScope)

    val scrollIndex: Int get() = savedStateHandle["scrollIndex"] ?: 0
    val scrollOffset: Int get() = savedStateHandle["scrollOffset"] ?: 0

    fun saveScrollPosition(index: Int, offset: Int) {
        savedStateHandle["scrollIndex"] = index
        savedStateHandle["scrollOffset"] = offset
    }

private fun LocalDate.historyGroup(today: LocalDate): String = when {
    this == today -> "TODAY"
    this == today.minusDays(1) -> "YESTERDAY"
    this >= today.minusDays(7) -> "PREVIOUS 7 DAYS"
    else -> "EARLIER"
}
}
