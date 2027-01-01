package com.example.baliklagi.ui.screens.redemption

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.baliklagi.viewmodel.ArchiveViewModel
import com.example.baliklagi.viewmodel.ArchiveViewModelFactory
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.baliklagi.data.remote.RedemptionDto
import com.example.baliklagi.ui.components.EmptyStateCard
import com.example.baliklagi.ui.components.ErrorStateCard
import com.example.baliklagi.ui.components.PointsBadgePill
import com.example.baliklagi.ui.components.StatusBadgePill
import com.example.baliklagi.ui.theme.*
import com.example.baliklagi.viewmodel.RedemptionViewModel
import com.example.baliklagi.viewmodel.RedemptionViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RedemptionScreen(isAdmin: Boolean) {
    val context = LocalContext.current
    val factory = remember { RedemptionViewModelFactory(context) }
    val viewModel: RedemptionViewModel = viewModel(key = "redemption_vm_$isAdmin", factory = factory)
    
    val archiveFactory = remember { ArchiveViewModelFactory(context) }
    val archiveViewModel: ArchiveViewModel = viewModel(key = "archive_vm_redemption", factory = archiveFactory)
    
    val state by viewModel.uiState.collectAsState()
    val archiveState by archiveViewModel.uiState.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var targetRedemption by remember { mutableStateOf<RedemptionDto?>(null) }
    var actionType by remember { mutableStateOf("") } // "APPROVE", "REJECT", "CANCEL"

    LaunchedEffect(state.feedbackMessage, archiveState.feedbackMessage) {
        state.feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
        archiveState.feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            archiveViewModel.clearFeedback()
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
            // Search Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = { viewModel.onSearchQueryChange(it) },
                    placeholder = { Text("Cari kode tiket atau reward...", color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = EmeraldPrimary) },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Hapus pencarian", tint = TextSecondary)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CardWhite,
                        unfocusedContainerColor = CardWhite,
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = BorderSoft
                    ),
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { viewModel.loadRedemptions() }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Muat ulang", tint = EmeraldPrimary)
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))

            // Filter Chips
            val statusOptions = listOf("ALL" to "Semua", "PENDING" to "Pending", "COMPLETED" to "Selesai", "REJECTED" to "Ditolak")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(statusOptions) { (key, label) ->
                    FilterChip(
                        selected = state.statusFilter == key,
                        onClick = { viewModel.onStatusFilterChange(key) },
                        label = { Text(label, fontWeight = if (state.statusFilter == key) FontWeight.Bold else FontWeight.Normal) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldSoft,
                            selectedLabelColor = EmeraldPrimary,
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // UI States
            when {
                state.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = EmeraldPrimary)
                    }
                }
                state.errorMessage != null -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        ErrorStateCard(
                            message = state.errorMessage!!,
                            onRetry = { viewModel.loadRedemptions() }
                        )
                    }
                }
                state.redemptions.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        EmptyStateCard(
                            title = "Tidak Ditemukan",
                            subtitle = "Belum ada tiket penukaran reward."
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(state.redemptions, key = { it.id }) { red ->
                            RedemptionCardItem(
                                redemption = red,
                                isAdmin = isAdmin,
                                onApprove = { targetRedemption = red; actionType = "APPROVE" },
                                onReject = { targetRedemption = red; actionType = "REJECT" },
                                onCancel = { targetRedemption = red; actionType = "CANCEL" },
                                onSaveLocal = {
                                    val content = """
                                        BUKTI TIKET PENUKARAN REWARD
                                        ============================
                                        Kode Tiket   : ${red.redeemCode}
                                        Nama Reward  : ${red.reward?.title ?: "-"}
                                        Poin Dipakai : ${red.pointsUsed}
                                        Status       : ${red.status}
                                        Toko         : ${red.memberCard?.store?.name ?: "-"}
                                        Pelanggan    : ${red.memberCard?.customer?.fullName ?: "-"}
                                        Telepon      : ${red.memberCard?.customer?.phoneNumber ?: "-"}
                                        Waktu        : ${red.redeemedAt ?: "-"}
                                    """.trimIndent()
                                    archiveViewModel.saveFile("tiket_${red.redeemCode}.txt", content)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Action Confirmation Dialog
    targetRedemption?.let { red ->
        AlertDialog(
            onDismissRequest = { targetRedemption = null },
            containerColor = CardWhite,
            title = {
                Text(
                    text = when (actionType) {
                        "APPROVE" -> "Setujui Penukaran?"
                        "REJECT" -> "Tolak Penukaran?"
                        "CANCEL" -> "Batalkan Tiket?"
                        else -> ""
                    },
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    text = when (actionType) {
                        "APPROVE" -> "Tandai tiket ${red.redeemCode} sebagai SELESAI? Pastikan pelanggan sudah menerima hadiah/reward-nya."
                        "REJECT" -> "Yakin menolak tiket ${red.redeemCode}? Poin pelanggan akan dikembalikan."
                        "CANCEL" -> "Yakin membatalkan tiket ${red.redeemCode}? Poin Anda akan otomatis dikembalikan ke saldo kartu member."
                        else -> ""
                    },
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        when (actionType) {
                            "APPROVE" -> viewModel.updateStatus(red.id, "COMPLETED")
                            "REJECT" -> viewModel.updateStatus(red.id, "REJECTED")
                            "CANCEL" -> viewModel.deleteRedemption(red.id)
                        }
                        targetRedemption = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (actionType == "APPROVE") EmeraldPrimary else ErrorRed
                    )
                ) {
                    Text("Ya, Lanjutkan")
                }
            },
            dismissButton = {
                TextButton(onClick = { targetRedemption = null }) {
                    Text("Kembali", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun RedemptionCardItem(
    redemption: RedemptionDto,
    isAdmin: Boolean,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    onCancel: () -> Unit,
    onSaveLocal: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = SurfaceBg,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = redemption.redeemCode,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 2.sp,
                        color = EmeraldPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                StatusBadgePill(status = redemption.status)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = redemption.reward?.title ?: "Reward Tidak Diketahui",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            PointsBadgePill(text = "${redemption.pointsUsed} Poin")

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = BorderSoft)
            Spacer(modifier = Modifier.height(12.dp))

            if (isAdmin) {
                Text(
                    text = "Pelanggan: ${redemption.memberCard?.customer?.fullName ?: "-"}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                Text(
                    text = "No. HP: ${redemption.memberCard?.customer?.phoneNumber ?: "-"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            } else {
                Text(
                    text = "Toko: ${redemption.memberCard?.store?.name ?: "-"}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
            }
            
            Text(
                text = "Waktu: ${redemption.redeemedAt ?: "-"}",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )

            if (redemption.status == "PENDING") {
                Spacer(modifier = Modifier.height(16.dp))
                if (isAdmin) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onReject,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed),
                            border = BorderStroke(1.dp, ErrorRed)
                        ) {
                            Text("Tolak", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = onApprove,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                        ) {
                            Text("Setujui", fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed),
                        border = BorderStroke(1.dp, ErrorRed)
                    ) {
                        Text("Batalkan Tiket", fontWeight = FontWeight.Bold)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = onSaveLocal,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldPrimary),
                border = BorderStroke(1.dp, EmeraldPrimary)
            ) {
                Icon(Icons.Default.SaveAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Simpan Tiket (.txt)", fontWeight = FontWeight.Bold)
            }
        }
    }
}