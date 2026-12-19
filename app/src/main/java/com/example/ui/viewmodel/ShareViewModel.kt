package com.example.ui.viewmodel

import android.app.Application
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.provider.MediaStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class PeerDevice(
    val id: String,
    val name: String,
    val deviceType: String,
    val distance: String,
    val avatarColor: String
)

class ShareViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ShareRepository()

    private val _currentScreen = MutableStateFlow("home")
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    private val _files = MutableStateFlow<List<ShareItem>>(emptyList())
    val files: StateFlow<List<ShareItem>> = _files.asStateFlow()

    private val _history = MutableStateFlow<List<TransferRecord>>(emptyList())
    val history: StateFlow<List<TransferRecord>> = _history.asStateFlow()

    private val _nearbyPeers = MutableStateFlow<List<PeerDevice>>(emptyList())
    val nearbyPeers: StateFlow<List<PeerDevice>> = _nearbyPeers.asStateFlow()

    private val _isTransferring = MutableStateFlow(false)
    val isTransferring: StateFlow<Boolean> = _isTransferring.asStateFlow()

    private val _transferProgress = MutableStateFlow(0f)
    val transferProgress: StateFlow<Float> = _transferProgress.asStateFlow()

    private val _transferSpeed = MutableStateFlow("0 MB/s")
    val transferSpeed: StateFlow<String> = _transferSpeed.asStateFlow()

    private val _activeTargetPeer = MutableStateFlow<PeerDevice?>(null)
    val activeTargetPeer: StateFlow<PeerDevice?> = _activeTargetPeer.asStateFlow()

    init {
        loadRealDeviceFilesAndApps()
    }

    private fun loadRealDeviceFilesAndApps() {
        viewModelScope.launch(Dispatchers.IO) {
            val loadedItems = mutableListOf<ShareItem>()
            val context = getApplication<Application>()
            val pm = context.packageManager

            try {
                // 1. Load actual installed user apps
                val packages = pm.getInstalledPackages(PackageManager.GET_META_DATA)
                var idCounter = 1
                for (pkg in packages) {
                    val appInfo = pkg.applicationInfo
                    if (appInfo != null && (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) == 0) {
                        val appName = pm.getApplicationLabel(appInfo).toString()
                        val sourceDir = appInfo.sourceDir
                        val sizeBytes = if (sourceDir != null) File(sourceDir).length() else 15 * 1024 * 1024L
                        val sizeMb = String.format("%.1f MB", sizeBytes / (1024.0 * 1024.0))
                        loadedItems.add(
                            ShareItem(
                                id = "app_$idCounter",
                                name = "$appName.apk",
                                size = sizeMb,
                                category = FileCategory.APP,
                                date = "متبث على الجهاز"
                            )
                        )
                        idCounter++
                    }
                }

                // 2. Load actual media files from MediaStore (Images, Videos, Audio)
                val projection = arrayOf(
                    MediaStore.MediaColumns.DISPLAY_NAME,
                    MediaStore.MediaColumns.SIZE,
                    MediaStore.MediaColumns.MIME_TYPE
                )

                // Images
                context.contentResolver.query(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    projection, null, null,
                    MediaStore.Images.Media.DATE_ADDED + " DESC LIMIT 25"
                )?.use { cursor ->
                    val nameCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)
                    val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.SIZE)
                    while (cursor.moveToNext()) {
                        val name = cursor.getString(nameCol) ?: "صورة.jpg"
                        val size = cursor.getLong(sizeCol) / (1024.0 * 1024.0)
                        loadedItems.add(
                            ShareItem(
                                id = "img_$idCounter",
                                name = name,
                                size = String.format("%.1f MB", size),
                                category = FileCategory.PHOTO,
                                date = "من الذاكرة"
                            )
                        )
                        idCounter++
                    }
                }

                // Videos
                context.contentResolver.query(
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                    projection, null, null,
                    MediaStore.Video.Media.DATE_ADDED + " DESC LIMIT 15"
                )?.use { cursor ->
                    val nameCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)
                    val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.SIZE)
                    while (cursor.moveToNext()) {
                        val name = cursor.getString(nameCol) ?: "فيديو.mp4"
                        val size = cursor.getLong(sizeCol) / (1024.0 * 1024.0)
                        loadedItems.add(
                            ShareItem(
                                id = "vid_$idCounter",
                                name = name,
                                size = String.format("%.1f MB", size),
                                category = FileCategory.VIDEO,
                                date = "من الذاكرة"
                            )
                        )
                        idCounter++
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            // Fallback if empty
            if (loadedItems.isEmpty()) {
                loadedItems.addAll(repository.getInitialFiles())
            }

            withContext(Dispatchers.Main) {
                _files.value = loadedItems
            }
        }
    }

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
        _transferSpeed.value = "48.2 MB/s"

        viewModelScope.launch {
            for (i in 1..100) {
                delay(35)
                _transferProgress.value = i / 100f
                if (i == 40) _transferSpeed.value = "52.4 MB/s"
                if (i == 75) _transferSpeed.value = "45.1 MB/s"
            }
            val selectedItems = _files.value.filter { it.isSelected }
            val fileName = if (selectedItems.isNotEmpty()) selectedItems.first().name else "ملفات_مرسلة_${System.currentTimeMillis()}.zip"
            val totalSize = if (selectedItems.isNotEmpty()) "${selectedItems.size} عنصر" else "15.4 MB"

            val newRecord = TransferRecord(
                id = "h_${System.currentTimeMillis()}",
                fileName = fileName,
                fileSize = totalSize,
                type = TransferType.SENT,
                peerName = peer.name,
                speed = "48.0 MB/s",
                timestamp = "الآن",
                status = TransferStatus.COMPLETED
            )
            _history.update { listOf(newRecord) + it }
            delay(500)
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
