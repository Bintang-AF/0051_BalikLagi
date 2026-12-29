package com.example.baliklagi.ui.screens.reward

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.baliklagi.data.remote.RewardDto
import com.example.baliklagi.data.remote.RetrofitClient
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
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(
                    onClick = {
                        editingReward = null
                        showFormDialog = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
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
            Text(
                text = "Toko: $storeName",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = { viewModel.onSearchQueryChange(it) },
                    placeholder = { Text("Cari nama hadiah atau voucher...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Hapus pencarian")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { viewModel.loadRewards() }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Muat ulang")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when {
                state.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                state.errorMessage != null -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = state.errorMessage!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = { viewModel.loadRewards() }) {
                            Text("Coba Lagi")
                        }
                    }
                }

                state.rewards.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = if (state.searchQuery.isNotBlank()) {
                                "Reward \"${state.searchQuery}\" tidak ditemukan."
                            } else if (isAdmin) {
                                "Belum ada katalog reward. Tekan tombol + untuk menambahkan hadiah."
                            } else {
                                "Toko ini belum menyediakan reward aktif."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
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
            title = { Text("Hapus Reward?") },
            text = { Text("Yakin ingin menghapus hadiah \"${reward.title}\" dari katalog toko ini?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteReward(reward.id)
                        deletingReward = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingReward = null }) {
                    Text("Batal")
                }
            }
        )
    }

    redeemingReward?.let { reward ->
        AlertDialog(
            onDismissRequest = { if (!state.isSubmitting) redeemingReward = null },
            title = { Text("Tukar Reward?") },
            text = { Text("Anda akan menukarkan ${reward.pointsRequired} poin untuk mendapatkan \"${reward.title}\".") },
            confirmButton = {
                Button(
                    enabled = !state.isSubmitting,
                    onClick = {
                        viewModel.redeemReward(reward.id, RetrofitClient.getApiService(context)) {
                            redeemingReward = null
                        }
                    }
                ) {
                    Text(if (state.isSubmitting) "Memproses..." else "Tukar Sekarang")
                }
            },
            dismissButton = {
                TextButton(onClick = { redeemingReward = null }, enabled = !state.isSubmitting) {
                    Text("Batal")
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
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = reward.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (!reward.description.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = reward.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (isAdmin) {
                    Row {
                        IconButton(onClick = onEdit) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "Edit Reward",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = onDelete) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Hapus Reward",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = "${reward.pointsRequired} Poin",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (reward.stock > 0) "Stok: ${reward.stock}" else "Stok Habis",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (reward.stock > 0) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.error
                        }
                    )
                    if (isAdmin) {
                        Surface(
                            color = if (reward.isActive) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.errorContainer
                            },
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = if (reward.isActive) "Aktif" else "Nonaktif",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (reward.isActive) {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onErrorContainer
                                },
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
            
            if (!isAdmin) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onRedeem,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = reward.stock > 0
                ) {
                    Text(if (reward.stock > 0) "Tukar Poin" else "Stok Habis")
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
        title = {
            Text(
                text = if (initialReward == null) "Tambah Reward" else "Ubah Reward",
                fontWeight = FontWeight.Bold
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
                    Text("Tampilkan Aktif di Katalog", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = isActive,
                        onCheckedChange = { isActive = it },
                        enabled = !isSubmitting
                    )
                }
                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        color = MaterialTheme.colorScheme.error,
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
                }
            ) {
                Text(if (isSubmitting) "Menyimpan..." else "Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                Text("Batal")
            }
        }
    )
}