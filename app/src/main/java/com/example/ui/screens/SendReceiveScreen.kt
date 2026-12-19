package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.model.FileCategory
import com.example.model.ShareItem
import com.example.ui.viewmodel.PeerDevice

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SendReceiveScreen(
    initialMode: String, // "send" or "receive"
    files: List<ShareItem>,
    peers: List<PeerDevice>,
    isTransferring: Boolean,
    transferProgress: Float,
    transferSpeed: String,
    activePeer: PeerDevice?,
    onToggleFileSelection: (String) -> Unit,
    onStartTransfer: (PeerDevice) -> Unit,
    onCancelTransfer: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    var mode by remember { mutableStateOf(initialMode) }
    var sendStep by remember { mutableStateOf(1) }
    var selectedCategory by remember { mutableStateOf<FileCategory?>(null) }

    // Permissions check
    val requiredPermissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        arrayOf(
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_MEDIA_VIDEO,
            Manifest.permission.READ_MEDIA_AUDIO,
            Manifest.permission.CAMERA
        )
    } else {
        arrayOf(
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.CAMERA
        )
    }

    var hasPermissions by remember {
        mutableStateOf(
            requiredPermissions.all {
                ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
            }
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissionsMap ->
        hasPermissions = permissionsMap.values.all { it }
    }

    LaunchedEffect(Unit) {
        if (!hasPermissions) {
            permissionLauncher.launch(requiredPermissions)
        }
    }

    val filteredFiles = if (selectedCategory == null) files else files.filter { it.category == selectedCategory }
    val selectedFilesCount = files.count { it.isSelected }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    if (sendStep == 2 && mode == "send") {
                        sendStep = 1
                    } else {
                        onNavigateBack()
                    }
                },
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                    .minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "رجوع")
            }
            Text(
                text = if (mode == "send") {
                    if (sendStep == 1) "اختر ما تريد إرساله" else "مسح QR للاستلام"
                } else "استقبال الملفات",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            if (sendStep == 1) {
                SingleChoiceSegmentedButtonRow {
                    SegmentedButton(
                        selected = mode == "send",
                        onClick = {
                            mode = "send"
                            sendStep = 1
                        },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                    ) {
                        Text("إرسال")
                    }
                    SegmentedButton(
                        selected = mode == "receive",
                        onClick = {
                            mode = "receive"
                            sendStep = 1
                        },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                    ) {
                        Text("استقبال")
                    }
                }
            } else {
                Box(modifier = Modifier.width(48.dp))
            }
        }

        if (!hasPermissions) {
            // Permission request card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(Icons.Default.Security, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onErrorContainer)
                    Text(
                        text = "صلاحيات الوصول مطلوبة",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Text(
                        text = "يحتاج تطبيق Shareapps إلى إذن الوصول للذاكرة الداخلية (الصور، الفيديوهات، الموسيقى، الملفات) والكاميرا لمسح رمز QR ونقل الملفات بسلاسة.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Button(
                        onClick = { permissionLauncher.launch(requiredPermissions) },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("منح الصلاحيات الآن")
                    }
                }
            }
        } else if (isTransferring) {
            // Transfer Progress Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = null,
                            modifier = Modifier.size(36.dp),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    Text(
                        text = "جاري إرسال الملفات إلى الجهاز المستقبل...",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = transferSpeed,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    LinearProgressIndicator(
                        progress = { transferProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${(transferProgress * 100).toInt()}% مكتمل",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                    OutlinedButton(
                        onClick = onCancelTransfer,
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Text("إلغاء الإرسال")
                    }
                }
            }
        } else if (mode == "send" && sendStep == 1) {
            // Step 1: Browse phone storage & select files
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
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
                        Text("الكل (${files.size})", modifier = Modifier.padding(10.dp))
                    }
                    Tab(selected = selectedCategory == FileCategory.APP, onClick = { selectedCategory = FileCategory.APP }) {
                        Text("تطبيقات", modifier = Modifier.padding(10.dp))
                    }
                    Tab(selected = selectedCategory == FileCategory.PHOTO, onClick = { selectedCategory = FileCategory.PHOTO }) {
                        Text("صور", modifier = Modifier.padding(10.dp))
                    }
                    Tab(selected = selectedCategory == FileCategory.VIDEO, onClick = { selectedCategory = FileCategory.VIDEO }) {
                        Text("فيديو", modifier = Modifier.padding(10.dp))
                    }
                    Tab(selected = selectedCategory == FileCategory.MUSIC, onClick = { selectedCategory = FileCategory.MUSIC }) {
                        Text("موسيقى", modifier = Modifier.padding(10.dp))
                    }
                    Tab(selected = selectedCategory == FileCategory.FILE, onClick = { selectedCategory = FileCategory.FILE }) {
                        Text("ملفات", modifier = Modifier.padding(10.dp))
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredFiles) { item ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleFileSelection(item.id) },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (item.isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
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
                                    onCheckedChange = { onToggleFileSelection(item.id) }
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                tonalElevation = 8.dp,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("تم تحديد: $selectedFilesCount عنصر", fontWeight = FontWeight.Bold)
                        Text("اختر الملفات ثم اضغط تم", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(
                        onClick = {
                            if (selectedFilesCount > 0) {
                                sendStep = 2
                            }
                        },
                        enabled = selectedFilesCount > 0
                    ) {
                        Text("تم (متابعة)")
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        } else if (mode == "send" && sendStep == 2) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Card(
                    modifier = Modifier.size(280.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "الكاميرا",
                                modifier = Modifier.size(72.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "جاري تشغيل الكاميرا لمسح رمز QR الخاص بالجهاز المستقبل...",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "وجه الكاميرا نحو رمز QR على الجهاز الآخر",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        val defaultPeer = peers.firstOrNull() ?: PeerDevice("p1", "الجهاز المستقبل", "هاتف", "0.5م", "#4CAF50")
                        onStartTransfer(defaultPeer)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("تم المسح بنجاح • بدء الإرسال", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Card(
                    modifier = Modifier.size(280.dp),
                    shape = RoundedCornerShape(32.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCode2,
                                contentDescription = "رمز الاستجابة السريع",
                                modifier = Modifier.size(170.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Shareapps - QR Connect",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.DarkGray
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "جاهز لاستقبال الملفات والتطبيقات",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "اطلب من المرسل مسح رمز QR أعلاه بكامرته للاتصال وبدء الإرسال الفوري.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}
