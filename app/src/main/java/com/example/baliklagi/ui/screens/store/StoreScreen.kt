package com.example.baliklagi.ui.screens.store

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.LocationOn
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
import com.example.baliklagi.data.remote.RetrofitClient
import com.example.baliklagi.data.remote.StoreDto
import com.example.baliklagi.viewmodel.StoreViewModel
import com.example.baliklagi.viewmodel.StoreViewModelFactory
import java.text.NumberFormat
import java.util.Locale

@Composable
fun StoreScreen(
    isAdmin: Boolean,
    onOpenRewards: (StoreDto) -> Unit = {}
) {
    val context = LocalContext.current
    val factory = remember(isAdmin) { StoreViewModelFactory(context, mineOnly = isAdmin) }
    val viewModel: StoreViewModel = viewModel(
        key = if (isAdmin) "admin_stores_vm" else "customer_stores_vm",
        factory = factory
    )
    val state by viewModel.uiState.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var showFormDialog by remember { mutableStateOf(false) }
    var editingStore by remember { mutableStateOf<StoreDto?>(null) }
    var deletingStore by remember { mutableStateOf<StoreDto?>(null) }
    var selectedDetailStore by remember { mutableStateOf<StoreDto?>(null) }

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
                        editingStore = null
                        showFormDialog = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Toko")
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
            // Search Bar + tombol refresh
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = { viewModel.onSearchQueryChange(it) },
                    placeholder = { Text("Cari nama atau kategori UMKM...") },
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
                IconButton(onClick = { viewModel.loadStores() }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Muat ulang")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 4 Kondisi Layar: Loading, Error, Empty, Success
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
                        Button(onClick = { viewModel.loadStores() }) {
                            Text("Coba Lagi")
                        }
                    }
                }

                state.stores.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (state.searchQuery.isNotBlank()) {
                                "Toko \"${state.searchQuery}\" tidak ditemukan."
                            } else if (isAdmin) {
                                "Belum ada toko UMKM. Tekan tombol + untuk mendaftarkan tokomu."
                            } else {
                                "Belum ada toko UMKM yang terdaftar."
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
                        items(state.stores, key = { it.id }) { store ->
                            StoreCardItem(
                                store = store,
                                isAdmin = isAdmin,
                                onClick = { selectedDetailStore = store },
                                onEdit = {
                                    editingStore = store
                                    showFormDialog = true
                                },
                                onDelete = { deletingStore = store },
                                onOpenRewards = { onOpenRewards(store) }
                            )
                        }
                    }
                }
            }
        }
    }

    // Dialog Form Tambah / Ubah Toko (khusus ADMIN_UMKM)
    if (showFormDialog) {
        StoreFormDialog(
            initialStore = editingStore,
            isSubmitting = state.isSubmitting,
            onDismiss = { if (!state.isSubmitting) showFormDialog = false },
            onSubmit = { name, category, address, desc, minSpend, points ->
                val target = editingStore
                if (target == null) {
                    viewModel.createStore(name, category, address, desc, minSpend, points) {
                        showFormDialog = false
                    }
                } else {
                    viewModel.updateStore(target.id, name, category, address, desc, minSpend, points) {
                        showFormDialog = false
                    }
                }
            }
        )
    }

    // Dialog Konfirmasi Hapus (Wajib sesuai Bab 5.2 Safety Requirements)
    deletingStore?.let { store ->
        AlertDialog(
            onDismissRequest = { deletingStore = null },
            title = { Text("Hapus Toko?") },
            text = {
                Text("Yakin ingin menghapus \"${store.name}\"? Seluruh reward dan data kartu member terkait toko ini juga akan terhapus.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteStore(store.id)
                        deletingStore = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingStore = null }) {
                    Text("Batal")
                }
            }
        )
    }

    // Dialog Detail Toko (REQ-UMKM-02)
    selectedDetailStore?.let { store ->
        AlertDialog(
            onDismissRequest = { selectedDetailStore = null },
            title = { Text(store.name, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Kategori: ${store.category}", style = MaterialTheme.typography.bodyMedium)
                    Text("Alamat: ${store.address}", style = MaterialTheme.typography.bodyMedium)
                    if (!store.description.isNullOrBlank()) {
                        Text("Deskripsi: ${store.description}", style = MaterialTheme.typography.bodyMedium)
                    }
                    HorizontalDivider()
                    Text(
                        text = "Aturan Poin: Belanja ${formatRupiah(store.minSpendAmount)} = +${store.pointsPerSpend} Poin",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    store.owner?.let { owner ->
                        Text(
                            text = "Pemilik: ${owner.fullName}" +
                                    (owner.phoneNumber?.let { " ($it)" } ?: ""),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            confirmButton = {
                if (!isAdmin) {
                    Button(
                        enabled = !state.isSubmitting,
                        onClick = { 
                            viewModel.joinMember(store.id, RetrofitClient.getApiService(context))
                            selectedDetailStore = null
                        }
                    ) {
                        Text("Gabung Member")
                    }
                } else {
                    TextButton(onClick = { selectedDetailStore = null }) {
                        Text("Tutup")
                    }
                }
            },
            dismissButton = {
                if (!isAdmin) {
                    TextButton(onClick = { selectedDetailStore = null }) {
                        Text("Batal")
                    }
                }
            }
        )
    }
}

@Composable
private fun StoreCardItem(
    store: StoreDto,
    isAdmin: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onOpenRewards: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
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
                        text = store.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = store.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                if (isAdmin) {
                    Row {
                        IconButton(onClick = onEdit) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "Edit Toko",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = onDelete) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Hapus Toko",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = store.address,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Setiap ${formatRupiah(store.minSpendAmount)} dapat ${store.pointsPerSpend} poin",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Button(
                onClick = onOpenRewards,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isAdmin) "Kelola Katalog Reward" else "Lihat Katalog Reward")
            }
        }
    }
}

@Composable
private fun StoreFormDialog(
    initialStore: StoreDto?,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String?, Int, Int) -> Unit
) {
    var name by remember { mutableStateOf(initialStore?.name ?: "") }
    var category by remember { mutableStateOf(initialStore?.category ?: "") }
    var address by remember { mutableStateOf(initialStore?.address ?: "") }
    var description by remember { mutableStateOf(initialStore?.description ?: "") }
    var minSpendText by remember { mutableStateOf((initialStore?.minSpendAmount ?: 10000).toString()) }
    var pointsText by remember { mutableStateOf((initialStore?.pointsPerSpend ?: 10).toString()) }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialStore == null) "Tambah Toko UMKM" else "Ubah Toko UMKM",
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
                    value = name,
                    onValueChange = { name = it; errorText = null },
                    label = { Text("Nama Toko") },
                    singleLine = true,
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it; errorText = null },
                    label = { Text("Kategori (misal: Kedai Kopi)") },
                    singleLine = true,
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it; errorText = null },
                    label = { Text("Alamat Lengkap") },
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Deskripsi (Opsional)") },
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = minSpendText,
                    onValueChange = { minSpendText = it.filter { ch -> ch.isDigit() }; errorText = null },
                    label = { Text("Minimal Belanja (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = pointsText,
                    onValueChange = { pointsText = it.filter { ch -> ch.isDigit() }; errorText = null },
                    label = { Text("Poin per Kelipatan") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                )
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
                    val minSpend = minSpendText.toIntOrNull() ?: 0
                    val points = pointsText.toIntOrNull() ?: 0
                    when {
                        name.isBlank() -> errorText = "Nama toko wajib diisi"
                        category.isBlank() -> errorText = "Kategori wajib diisi"
                        address.isBlank() -> errorText = "Alamat wajib diisi"
                        minSpend <= 0 -> errorText = "Minimal belanja harus lebih dari 0"
                        points <= 0 -> errorText = "Poin per kelipatan harus lebih dari 0"
                        else -> onSubmit(name, category, address, description, minSpend, points)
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

private fun formatRupiah(amount: Int): String {
    val formatter = NumberFormat.getNumberInstance(Locale("in", "ID"))
    return "Rp${formatter.format(amount)}"
}