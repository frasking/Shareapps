package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PeerDevice(
    val id: String,
    val name: String,
    val deviceType: String,
    val distance: String,
    val avatarColor: String
)

class ShareViewModel : ViewModel() {
    private val repository = ShareRepository()

    private val _currentScreen = MutableStateFlow("home")
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    private val _files = MutableStateFlow(repository.getInitialFiles())
    val files: StateFlow<List<ShareItem>> = _files.asStateFlow()

    private val _history = MutableStateFlow(repository.getInitialHistory())
    val history: StateFlow<List<TransferRecord>> = _history.asStateFlow()

    private val _nearbyPeers = MutableStateFlow<List<PeerDevice>>(listOf(
        PeerDevice("p1", "Galaxy S24 Ultra", "Phone", "1.2m away", "#4CAF50"),
        PeerDevice("p2", "Pixel 9 Pro", "Phone", "2.5m away", "#2196F3"),
        PeerDevice("p3", "MacBook Pro M3", "Laptop", "3.0m away", "#FF9800"),
        PeerDevice("p4", "Xiaomi Pad 6", "Tablet", "4.1m away", "#9C27B0")
    ))
    val nearbyPeers: StateFlow<List<PeerDevice>> = _nearbyPeers.asStateFlow()

    private val _isTransferring = MutableStateFlow(false)
    val isTransferring: StateFlow<Boolean> = _isTransferring.asStateFlow()

    private val _transferProgress = MutableStateFlow(0f)
    val transferProgress: StateFlow<Float> = _transferProgress.asStateFlow()

    private val _transferSpeed = MutableStateFlow("0 MB/s")
    val transferSpeed: StateFlow<String> = _transferSpeed.asStateFlow()

    private val _activeTargetPeer = MutableStateFlow<PeerDevice?>(null)
    val activeTargetPeer: StateFlow<PeerDevice?> = _activeTargetPeer.asStateFlow()

    fun navigateTo(screen: String) {
        _currentScreen.value = screen
    }

    fun toggleFileSelection(fileId: String) {
        _files.update { list ->
            list.map { if (it.id == fileId) it.copy(isSelected = !it.isSelected) else it }
        }
    }

    fun selectAllCategory(category: FileCategory, select: Boolean) {
        _files.update { list ->
            list.map { if (it.category == category) it.copy(isSelected = select) else it }
        }
    }

    fun startTransfer(peer: PeerDevice) {
        _activeTargetPeer.value = peer
        _isTransferring.value = true
        _transferProgress.value = 0f
        _transferSpeed.value = "42.5 MB/s"

        viewModelScope.launch {
            for (i in 1..100) {
                delay(40)
                _transferProgress.value = i / 100f
                if (i == 50) _transferSpeed.value = "48.2 MB/s"
                if (i == 80) _transferSpeed.value = "39.1 MB/s"
            }
            // Add to history
            val selectedItems = _files.value.filter { it.isSelected }
            val fileName = if (selectedItems.isNotEmpty()) selectedItems.first().name else "Batch_Files_${System.currentTimeMillis()}.zip"
            val totalSize = if (selectedItems.isNotEmpty()) "${selectedItems.sumOf { it.size.replace(" MB","").replace(" GB","").toDoubleOrNull() ?: 10.0 }} MB" else "15.4 MB"

            val newRecord = TransferRecord(
                id = "h_${System.currentTimeMillis()}",
                fileName = fileName,
                fileSize = totalSize,
                type = TransferType.SENT,
                peerName = peer.name,
                speed = "44.0 MB/s",
                timestamp = "Just now",
                status = TransferStatus.COMPLETED
            )
            _history.update { listOf(newRecord) + it }
            delay(800)
            _isTransferring.value = false
        }
    }

    fun cancelTransfer() {
        _isTransferring.value = false
        _transferProgress.value = 0f
    }

    fun clearHistory() {
        _history.value = emptyList()
    }
}
