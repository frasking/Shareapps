package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.FileCategory
import com.example.model.ShareItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilesScreen(
    files: List<ShareItem>,
    onToggleSelection: (String) -> Unit,
    onSelectAllCategory: (FileCategory, Boolean) -> Unit,
    onNavigateToSend: () -> Unit,
    onNavigateBack: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf<FileCategory?>(null) }

    val filteredFiles = if (selectedCategory == null) files else files.filter { it.category == selectedCategory }
    val selectedCount = files.count { it.isSelected }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("File Manager & Selector") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            if (selectedCount > 0) {
                Surface(
                    tonalElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("$selectedCount items selected", fontWeight = FontWeight.Bold)
                        Button(onClick = onNavigateToSend) {
                            Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Send Selected")
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Category Filter Chips
            ScrollableTabRow(
                selectedTabIndex = when (selectedCategory) {
                    null -> 0
                    FileCategory.APP -> 1
                    FileCategory.PHOTO -> 2
                    FileCategory.VIDEO -> 3
                    FileCategory.MUSIC -> 4
                    FileCategory.FILE -> 5
                },
                edgePadding = 0.dp
            ) {
                Tab(selected = selectedCategory == null, onClick = { selectedCategory = null }) {
                    Text("All (${files.size})", modifier = Modifier.padding(12.dp))
                }
                Tab(selected = selectedCategory == FileCategory.APP, onClick = { selectedCategory = FileCategory.APP }) {
                    Text("Apps", modifier = Modifier.padding(12.dp))
                }
                Tab(selected = selectedCategory == FileCategory.PHOTO, onClick = { selectedCategory = FileCategory.PHOTO }) {
                    Text("Photos", modifier = Modifier.padding(12.dp))
                }
                Tab(selected = selectedCategory == FileCategory.VIDEO, onClick = { selectedCategory = FileCategory.VIDEO }) {
                    Text("Videos", modifier = Modifier.padding(12.dp))
                }
                Tab(selected = selectedCategory == FileCategory.MUSIC, onClick = { selectedCategory = FileCategory.MUSIC }) {
                    Text("Music", modifier = Modifier.padding(12.dp))
                }
                Tab(selected = selectedCategory == FileCategory.FILE, onClick = { selectedCategory = FileCategory.FILE }) {
                    Text("Files", modifier = Modifier.padding(12.dp))
                }
            }

            // Files List
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredFiles) { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleSelection(item.id) },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (item.isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = when (item.category) {
                                            FileCategory.APP -> Icons.Default.Apps
                                            FileCategory.PHOTO -> Icons.Default.Image
                                            FileCategory.VIDEO -> Icons.Default.Videocam
                                            FileCategory.MUSIC -> Icons.Default.MusicNote
                                            FileCategory.FILE -> Icons.Default.InsertDriveFile
                                        },
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Column {
                                    Text(item.name, fontWeight = FontWeight.Bold, maxLines = 1)
                                    Text("${item.size} • ${item.date}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Checkbox(
                                checked = item.isSelected,
                                onCheckedChange = { onToggleSelection(item.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}
