package com.example.baliklagi.ui.screens.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.baliklagi.data.local.LocalArchiveItem
import com.example.baliklagi.data.local.TokenManager
import com.example.baliklagi.ui.components.EmptyStateCard
import com.example.baliklagi.ui.components.VipForestHeaderBrush
import com.example.baliklagi.ui.theme.*
import com.example.baliklagi.viewmodel.ArchiveViewModel
import com.example.baliklagi.viewmodel.ArchiveViewModelFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileAndArchiveScreen(
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context) }
    val factory = remember { ArchiveViewModelFactory(context) }
    val viewModel: ArchiveViewModel = viewModel(key = "archive_vm", factory = factory)
    val state by viewModel.uiState.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var deletingFile by remember { mutableStateOf<String?>(null) }
    var viewingFile by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(state.feedbackMessage) {
        state.feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    Scaffold(
        containerColor = SurfaceBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Profil Card VIP Forest
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(VipForestHeaderBrush)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = CardWhite,
                            modifier = Modifier.size(64.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = tokenManager.getFullName().take(1).uppercase(),
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldPrimary
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = tokenManager.getFullName(),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = CardWhite
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Surface(
                            color = AmberBright.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (tokenManager.getRole() == "ADMIN_UMKM") "ADMIN UMKM" else "CUSTOMER",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = AmberBright,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = tokenManager.getEmail(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = EmeraldSoft
                        )
                        Text(
                            text = tokenManager.getPhoneNumber(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = EmeraldSoft
                        )

                        Spacer(modifier = Modifier.height(24.dp))
                        
                        OutlinedButton(
                            onClick = { showLogoutDialog = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorSoft),
                            border = BorderStroke(1.dp, ErrorSoft),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Keluar (Logout)", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Arsip File Lokal (Akses Offline)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = EmeraldPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (state.isLoading && state.files.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = EmeraldPrimary)
                }
            } else if (state.files.isEmpty()) {
                EmptyStateCard(
                    title = "Arsip Kosong",
                    subtitle = "Belum ada file tersimpan di penyimpanan internal perangkat."
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(state.files, key = { it.fileName }) { file ->
                        FileItemCard(
                            file = file,
                            onClick = { 
                                viewingFile = file.fileName
                                viewModel.openFile(file.fileName)
                            },
                            onDelete = { deletingFile = file.fileName }
                        )
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = CardWhite,
            title = { Text("Konfirmasi Logout", color = TextPrimary) },
            text = { Text("Yakin ingin keluar dari akun ini?", color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed, contentColor = CardWhite)
                ) {
                    Text("Keluar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }

    deletingFile?.let { fileName ->
        AlertDialog(
            onDismissRequest = { deletingFile = null },
            containerColor = CardWhite,
            title = { Text("Hapus File?", color = TextPrimary) },
            text = { Text("Yakin ingin menghapus arsip \"$fileName\" secara permanen dari perangkat?", color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteFile(fileName)
                        deletingFile = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed, contentColor = CardWhite)
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingFile = null }) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }

    viewingFile?.let { fileName ->
        if (state.fileContent != null) {
            AlertDialog(
                onDismissRequest = { 
                    viewingFile = null
                    viewModel.closeFile()
                },
                containerColor = SurfaceBg,
                title = { Text(fileName, fontWeight = FontWeight.SemiBold, color = TextPrimary) },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(modifier = Modifier.padding(bottom = 8.dp), color = BorderSoft)
                        Text(
                            text = state.fileContent!!,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            color = TextPrimary,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = { 
                            viewingFile = null
                            viewModel.closeFile()
                        }
                    ) {
                        Text("Tutup", color = EmeraldPrimary)
                    }
                }
            )
        }
    }
}

@Composable
private fun FileItemCard(
    file: LocalArchiveItem,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val formatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("in", "ID"))
    val dateString = formatter.format(Date(file.lastModified))
    val sizeKb = file.sizeBytes / 1024

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = EmeraldSoft,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = file.fileName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$dateString • $sizeKb KB",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = ErrorRed)
            }
        }
    }
}
