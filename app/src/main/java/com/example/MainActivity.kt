package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.ShareViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: ShareViewModel = viewModel()
                val currentScreen by viewModel.currentScreen.collectAsState()
                val history by viewModel.history.collectAsState()
                val installedApps by viewModel.installedApps.collectAsState()
                val isTransferring by viewModel.isTransferring.collectAsState()
                val transferProgress by viewModel.transferProgress.collectAsState()
                val transferSpeed by viewModel.transferSpeed.collectAsState()
                val activePeer by viewModel.activeTargetPeer.collectAsState()

                BackHandler(enabled = currentScreen != "home") {
                    viewModel.navigateTo("home")
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (currentScreen) {
                            "home" -> HomeScreen(
                                history = history,
                                onNavigate = { viewModel.navigateTo(it) }
                            )
                            "send" -> SendReceiveScreen(
                                initialMode = "send",
                                installedApps = installedApps,
                                isTransferring = isTransferring,
                                transferProgress = transferProgress,
                                transferSpeed = transferSpeed,
                                activePeer = activePeer,
                                onToggleAppSelection = { viewModel.toggleAppSelection(it) },
                                onStartTransfer = { viewModel.startTransfer(it) },
                                onCancelTransfer = { viewModel.cancelTransfer() },
                                onNavigateBack = { viewModel.navigateTo("home") }
                            )
                            "receive" -> SendReceiveScreen(
                                initialMode = "receive",
                                installedApps = installedApps,
                                isTransferring = isTransferring,
                                transferProgress = transferProgress,
                                transferSpeed = transferSpeed,
                                activePeer = activePeer,
                                onToggleAppSelection = { viewModel.toggleAppSelection(it) },
                                onStartTransfer = { viewModel.startTransfer(it) },
                                onCancelTransfer = { viewModel.cancelTransfer() },
                                onNavigateBack = { viewModel.navigateTo("home") }
                            )
                            "history" -> HistoryScreen(
                                history = history,
                                onClearHistory = { viewModel.clearHistory() },
                                onNavigateBack = { viewModel.navigateTo("home") }
                            )
                            "ai_organizer" -> AiOrganizerScreen(
                                onNavigateBack = { viewModel.navigateTo("home") }
                            )
                            "settings" -> SettingsScreen(
                                onNavigateBack = { viewModel.navigateTo("home") }
                            )
                        }
                    }
                }
            }
        }
    }
}
