package com.example.baliklagi.ui.screens.reward

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.baliklagi.data.remote.RewardDto
import com.example.baliklagi.data.remote.RetrofitClient
import com.example.baliklagi.ui.components.EmptyStateCard
import com.example.baliklagi.ui.components.ErrorStateCard
import com.example.baliklagi.ui.components.PointsBadgePill
import com.example.baliklagi.ui.components.StatusBadgePill
import com.example.baliklagi.ui.theme.*
import com.example.baliklagi.viewmodel.RewardViewModel
import com.example.baliklagi.viewmodel.RewardViewModelFactory

@Composable
fun RewardScreen(
    storeId: Long,
    storeName: String,
    isAdmin: Boolean
) {
    val context = LocalContext.current
    val factory = remember(storeId, isAdmin) {
        RewardViewModelFactory(context, storeId = storeId, activeOnly = !isAdmin)
    }
    val viewModel: RewardViewModel = viewModel(
        key = "rewards_vm_${storeId}_$isAdmin",
        factory = factory
    )
    val state by viewModel.uiState.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var showFormDialog by remember { mutableStateOf(false) }
    var editingReward by remember { mutableStateOf<RewardDto?>(null) }
    var deletingReward by remember { mutableStateOf<RewardDto?>(null) }
    var redeemingReward by remember { mutableStateOf<RewardDto?>(null) }

    LaunchedEffect(state.feedbackMessage) {
        state.feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    Scaffold(
        containerColor = SurfaceBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(
                    onClick = {
                        editingReward = null
                        showFormDialog = true
                    },
                    containerColor = EmeraldPrimary,
                    contentColor = CardWhite
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Reward")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Store Info Banner
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = EmeraldSoft),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Katalog reward untuk UMKM:",
                        style = MaterialTheme.typography.bodySmall,
                        color = ForestDark
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = storeName,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = { viewModel.onSearchQueryChange(it) },
                    placeholder = { Text("Cari nama hadiah atau voucher...", color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis) },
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
                IconButton(onClick = { viewModel.loadRewards() }, modifier = Modifier.padding(start = 4.dp)) {
                    Icon(Icons.Default.Refresh, contentDescription = "Muat ulang", tint = EmeraldPrimary)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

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
                            onRetry = { viewModel.loadRewards() }
                        )
                    }
                }

                state.rewards.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        EmptyStateCard(
                            title = if (state.searchQuery.isNotBlank()) "Tidak Ditemukan" else "Katalog Kosong",
                            subtitle = if (state.searchQuery.isNotBlank()) {
                                "Reward \"${state.searchQuery}\" tidak ditemukan."
                            } else if (isAdmin) {
                                "Belum ada katalog reward. Tekan tombol + untuk menambahkan hadiah."
                            } else {
                                "Toko ini belum menyediakan reward aktif."
                            }
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = if (isAdmin) 80.dp else 16.dp)
                    ) {
                        items(state.rewards, key = { it.id }) { reward ->
                            RewardCardItem(
                                reward = reward,
                                isAdmin = isAdmin,
                                onEdit = {
                                    editingReward = reward
                                    showFormDialog = true
                                },
                                onDelete = { deletingReward = reward },
                                onRedeem = { redeemingReward = reward }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showFormDialog) {
        RewardFormDialog(
            initialReward = editingReward,
            isSubmitting = state.isSubmitting,
            onDismiss = { if (!state.isSubmitting) showFormDialog = false },
            onSubmit = { title: String, desc: String?, points: Int, stock: Int, isActive: Boolean ->
                val target = editingReward
                if (target == null) {
                    viewModel.createReward(title, desc, points, stock, isActive) {
                        showFormDialog = false
                    }
                } else {
                    viewModel.updateReward(target.id, title, desc, points, stock, isActive) {
                        showFormDialog = false
                    }
                }
            }
        )
    }

    deletingReward?.let { reward ->
        AlertDialog(
            onDismissRequest = { deletingReward = null },
            containerColor = CardWhite,
            title = { Text("Hapus Reward?", color = TextPrimary) },
            text = { Text("Yakin ingin menghapus hadiah \"${reward.title}\" dari katalog toko ini?", color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteReward(reward.id)
                        deletingReward = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed, contentColor = CardWhite)
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingReward = null }) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }

    redeemingReward?.let { reward ->
        AlertDialog(
            onDismissRequest = { if (!state.isSubmitting) redeemingReward = null },
            containerColor = CardWhite,
            title = { Text("Tukar Reward?", color = TextPrimary) },
            text = { Text("Anda akan menukarkan ${reward.pointsRequired} poin untuk mendapatkan \"${reward.title}\".", color = TextSecondary) },
            confirmButton = {
                Button(
                    enabled = !state.isSubmitting,
                    onClick = {
                        viewModel.redeemReward(reward.id, RetrofitClient.getApiService(context)) {
                            redeemingReward = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = CardWhite)
                ) {
                    Text(if (state.isSubmitting) "Memproses..." else "Tukar Sekarang")
                }
            },
            dismissButton = {
                TextButton(onClick = { redeemingReward = null }, enabled = !state.isSubmitting) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
fun RewardCardItem(
    reward: RewardDto,
    isAdmin: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onRedeem: () -> Unit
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
                verticalAlignment = Alignment.Top
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.Top) {
                    Surface(
                        color = AmberSoft,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = AmberBright,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = reward.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        if (!reward.description.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = reward.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }

                if (isAdmin) {
                    Row {
                        IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "Edit Reward",
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Hapus Reward",
                                tint = ErrorRed,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PointsBadgePill(text = "${reward.pointsRequired} Poin")

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (reward.stock > 0) "Stok: ${reward.stock}" else "Stok Habis",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (reward.stock > 0) TextSecondary else ErrorRed
                    )
                    if (isAdmin) {
                        StatusBadgePill(status = if (reward.isActive) "ACTIVE" else "INACTIVE")
                    }
                }
            }
            
            if (!isAdmin) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onRedeem,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    enabled = reward.stock > 0,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = CardWhite)
                ) {
                    Text(if (reward.stock > 0) "Tukar Poin" else "Stok Habis", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun RewardFormDialog(
    initialReward: RewardDto?,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, String?, Int, Int, Boolean) -> Unit
) {
    var title by remember { mutableStateOf(initialReward?.title ?: "") }
    var description by remember { mutableStateOf(initialReward?.description ?: "") }
    var pointsText by remember { mutableStateOf((initialReward?.pointsRequired ?: 50).toString()) }
    var stockText by remember { mutableStateOf((initialReward?.stock ?: 10).toString()) }
    var isActive by remember { mutableStateOf(initialReward?.isActive ?: true) }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = {
            Text(
                text = if (initialReward == null) "Tambah Reward" else "Ubah Reward",
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; errorText = null },
                    label = { Text("Nama Hadiah / Voucher") },
                    placeholder = { Text("contoh: Gratis 1 Es Kopi Susu") },
                    singleLine = true,
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Syarat & Deskripsi (Opsional)") },
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = pointsText,
                    onValueChange = { pointsText = it.filter { ch -> ch.isDigit() }; errorText = null },
                    label = { Text("Poin yang Dibutuhkan") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = stockText,
                    onValueChange = { stockText = it.filter { ch -> ch.isDigit() }; errorText = null },
                    label = { Text("Jumlah Stok") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Tampilkan Aktif di Katalog", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Switch(
                        checked = isActive,
                        onCheckedChange = { isActive = it },
                        enabled = !isSubmitting,
                        colors = SwitchDefaults.colors(checkedThumbColor = EmeraldPrimary, checkedTrackColor = EmeraldSoft)
                    )
                }
                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        color = ErrorRed,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting,
                onClick = {
                    val points = pointsText.toIntOrNull() ?: 0
                    val stock = stockText.toIntOrNull() ?: -1
                    when {
                        title.isBlank() -> errorText = "Nama reward wajib diisi"
                        points <= 0 -> errorText = "Poin dibutuhkan harus lebih dari 0"
                        stock < 0 -> errorText = "Stok tidak boleh negatif"
                        else -> onSubmit(title, description, points, stock, isActive)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = CardWhite)
            ) {
                Text(if (isSubmitting) "Menyimpan..." else "Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                Text("Batal", color = TextSecondary)
            }
        }
    )
}