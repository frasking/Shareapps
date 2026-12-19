package com.example.ui.viewmodel

import android.app.Application
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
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

data class PeerDevice(
    val id: String,
    val name: String,
    val deviceType: String,
    val distance: String,
    val avatarColor: String
)

data class InstalledAppItem(
    val packageName: String,
    val appName: String,
    val icon: Drawable?,
    val size: String,
    val isSelected: Boolean = false
)

class ShareViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ShareRepository()

    private val _currentScreen = MutableStateFlow("home")
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    private val _history = MutableStateFlow<List<TransferRecord>>(emptyList())
    val history: StateFlow<List<TransferRecord>> = _history.asStateFlow()

    private val _installedApps = MutableStateFlow<List<InstalledAppItem>>(emptyList())
    val installedApps: StateFlow<List<InstalledAppItem>> = _installedApps.asStateFlow()

    private val _isTransferring = MutableStateFlow(false)
    val isTransferring: StateFlow<Boolean> = _isTransferring.asStateFlow()

    private val _transferProgress = MutableStateFlow(0f)
    val transferProgress: StateFlow<Float> = _transferProgress.asStateFlow()

    private val _transferSpeed = MutableStateFlow("0 MB/s")
    val transferSpeed: StateFlow<String> = _transferSpeed.asStateFlow()

    private val _activeTargetPeer = MutableStateFlow<PeerDevice?>(null)
    val activeTargetPeer: StateFlow<PeerDevice?> = _activeTargetPeer.asStateFlow()

    init {
        loadRealInstalledApps()
    }

    private fun loadRealInstalledApps() {
        viewModelScope.launch(Dispatchers.IO) {
            val appList = mutableListOf<InstalledAppItem>()
            val context = getApplication<Application>()
            val pm = context.packageManager

            try {
                val packages = pm.getInstalledPackages(PackageManager.GET_META_DATA)
                for (pkg in packages) {
                    val appInfo = pkg.applicationInfo
                    if (appInfo != null && (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) == 0) {
                        val appName = pm.getApplicationLabel(appInfo).toString()
                        val icon = try { pm.getApplicationIcon(appInfo) } catch (e: Exception) { null }
                        val sourceDir = appInfo.sourceDir
                        val file = if (sourceDir != null) java.io.File(sourceDir) else null
                        val sizeMb = if (file != null && file.exists()) String.format("%.1f MB", file.length() / (1024.0 * 1024.0)) else "15.0 MB"

                        appList.add(
                            InstalledAppItem(
                                packageName = pkg.packageName ?: "",
                                appName = appName,
                                icon = icon,
                                size = sizeMb
                            )
                        )
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            withContext(Dispatchers.Main) {
                _installedApps.value = appList
            }
        }
    }

    fun toggleAppSelection(packageName: String) {
        _installedApps.update { list ->
            list.map { if (it.packageName == packageName) it.copy(isSelected = !it.isSelected) else it }
        }
    }

    fun navigateTo(screen: String) {
        _currentScreen.value = screen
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
            val selectedApps = _installedApps.value.filter { it.isSelected }
            val fileName = if (selectedApps.isNotEmpty()) "${selectedApps.first().appName}.apk" else "تطبيقات_مرسلة_${System.currentTimeMillis()}.zip"
            val totalSize = if (selectedApps.isNotEmpty()) "${selectedApps.size} تطبيق" else "15.4 MB"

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
