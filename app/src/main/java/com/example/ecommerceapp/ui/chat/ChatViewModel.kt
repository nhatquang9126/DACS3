package com.example.ecommerceapp.ui.chat

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecommerceapp.domain.model.Chat
import com.example.ecommerceapp.domain.model.Message
import com.example.ecommerceapp.domain.repository.ChatRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ChatUiState(
    val chats: List<Chat> = emptyList(),
    val messages: List<Message> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val currentChatId: String? = null
)

class ChatViewModel(
    private val chatRepository: ChatRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    fun loadChatList() {
        chatRepository.getChatList()
            .onStart { _uiState.update { it.copy(isLoading = true) } }
            .onEach { chats -> _uiState.update { it.copy(chats = chats, isLoading = false) } }
            .catch { e -> _uiState.update { it.copy(error = e.message, isLoading = false) } }
            .launchIn(viewModelScope)
    }

    fun loadMessages(chatId: String) {
        _uiState.update { it.copy(currentChatId = chatId) }
        chatRepository.getMessages(chatId)
            .onEach { messages -> _uiState.update { it.copy(messages = messages) } }
            .catch { e -> _uiState.update { it.copy(error = e.message) } }
            .launchIn(viewModelScope)
    }

    fun sendMessage(text: String) {
        val chatId = _uiState.value.currentChatId ?: return
        if (text.isBlank()) return
        viewModelScope.launch {
            try {
                chatRepository.sendMessage(chatId, text)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun sendImage(uri: Uri) {
        val chatId = _uiState.value.currentChatId ?: return
        viewModelScope.launch {
            try {
                val imageUrl = chatRepository.uploadImage(uri)
                chatRepository.sendMessage(chatId, imageUrl, type = "IMAGE")
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    suspend fun startChatWithShop(shopId: String): String? {
        return try {
            chatRepository.getOrCreateChat(shopId)
        } catch (e: Exception) {
            _uiState.update { it.copy(error = e.message) }
            null
        }
    }
}
