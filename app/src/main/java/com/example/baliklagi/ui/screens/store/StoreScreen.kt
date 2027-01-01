package com.example.baliklagi.ui.screens.store

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.Storefront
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
import com.example.baliklagi.data.remote.RetrofitClient
import com.example.baliklagi.data.remote.StoreDto
import com.example.baliklagi.ui.components.PointsBadgePill
import com.example.baliklagi.ui.components.EmptyStateCard
import com.example.baliklagi.ui.components.ErrorStateCard
import com.example.baliklagi.ui.components.VipGradientButton
import com.example.baliklagi.ui.components.VipStatTile
import com.example.baliklagi.ui.theme.*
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
    var selectedCategory by remember { mutableStateOf("Semua") }

    LaunchedEffect(state.feedbackMessage) {
        state.feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    val categories = remember(state.stores) {
        listOf("Semua") + state.stores.map { it.category }.distinct().sorted()
    }
    
    val filteredStores = remember(state.stores, selectedCategory) {
        if (selectedCategory == "Semua") state.stores else state.stores.filter { it.category == selectedCategory }
    }

    Scaffold(
        containerColor = SurfaceBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(
                    onClick = {
                        editingStore = null
                        showFormDialog = true
                    },
                    containerColor = EmeraldPrimary,
                    contentColor = CardWhite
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
                modifier = Modifier.fillMaxWidth().height(52.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = { viewModel.onSearchQueryChange(it) },
                    placeholder = { Text("Cari toko atau kategori...", color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis) },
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
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
                IconButton(
                    onClick = { viewModel.loadStores() },
                    modifier = Modifier.size(52.dp).background(EmeraldSoft, RoundedCornerShape(16.dp))
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Muat ulang", tint = EmeraldPrimary)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            VipStatTile(
                label = if (isAdmin) "Kelola toko & rasio poin UMKM" else "Kumpulkan poin di UMKM favoritmu",
                value = "Total Toko: ${state.stores.size}",
                icon = Icons.Default.Storefront
            )

            Spacer(modifier = Modifier.height(16.dp))
            
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, fontWeight = if (selectedCategory == cat) FontWeight.Bold else FontWeight.Normal) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldSoft,
                            selectedLabelColor = EmeraldPrimary
                        )
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Daftar Toko UMKM",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "${filteredStores.size} Toko",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))

            // 4 Kondisi Layar: Loading, Error, Empty, Success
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
                            onRetry = { viewModel.loadStores() }
                        )
                    }
                }

                filteredStores.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        EmptyStateCard(
                            title = if (state.searchQuery.isNotBlank() || selectedCategory != "Semua") "Tidak Ditemukan" else "Belum Ada UMKM",
                            subtitle = if (state.searchQuery.isNotBlank() || selectedCategory != "Semua") {
                                "Toko yang dicari tidak ditemukan."
                            } else if (isAdmin) {
                                "Tekan tombol + di pojok kanan bawah untuk mendaftarkan tokomu."
                            } else {
                                "Saat ini belum ada toko UMKM yang terdaftar di sistem."
                            }
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = if (isAdmin) 80.dp else 16.dp)
                    ) {
                        items(filteredStores, key = { it.id }) { store ->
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

    // Dialog Konfirmasi Hapus
    deletingStore?.let { store ->
        AlertDialog(
            onDismissRequest = { deletingStore = null },
            title = { Text("Hapus Toko?", color = TextPrimary) },
            text = {
                Text("Yakin ingin menghapus \"${store.name}\"? Seluruh reward dan data kartu member terkait toko ini juga akan terhapus.", color = TextSecondary)
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteStore(store.id)
                        deletingStore = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed, contentColor = CardWhite)
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingStore = null }) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }

    // Dialog Detail Toko (REQ-UMKM-02)
    selectedDetailStore?.let { store ->
        AlertDialog(
            onDismissRequest = { selectedDetailStore = null },
            containerColor = CardWhite,
            title = { Text(store.name, fontWeight = FontWeight.Bold, color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Kategori: ${store.category}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Text("Alamat: ${store.address}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    if (!store.description.isNullOrBlank()) {
                        Text("Deskripsi: ${store.description}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    HorizontalDivider(color = BorderSoft)
                    Text(
                        text = "Aturan Poin: Belanja ${formatRupiah(store.minSpendAmount)} = +${store.pointsPerSpend} Poin",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = EmeraldPrimary
                    )
                    store.owner?.let { owner ->
                        Text(
                            text = "Pemilik: ${owner.fullName}" +
                                    (owner.phoneNumber?.let { " ($it)" } ?: ""),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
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
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = CardWhite)
                    ) {
                        Text("Gabung Member")
                    }
                } else {
                    TextButton(onClick = { selectedDetailStore = null }) {
                        Text("Tutup", color = EmeraldPrimary)
                    }
                }
            },
            dismissButton = {
                if (!isAdmin) {
                    TextButton(onClick = { selectedDetailStore = null }) {
                        Text("Batal", color = TextSecondary)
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
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Store Icon + Details
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.Top) {
                    Surface(
                        color = EmeraldSoft,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Storefront,
                                contentDescription = null,
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = store.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            color = EmeraldSoft,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = store.category,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = ForestDark,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                if (isAdmin) {
                    Row {
                        IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "Edit Toko",
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Hapus Toko",
                                tint = ErrorRed,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = TextSecondary
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = store.address,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            PointsBadgePill(text = "+${store.pointsPerSpend} Poin / ${formatRupiah(store.minSpendAmount)}")
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = onOpenRewards,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = CardWhite),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text(
                    text = if (isAdmin) "Kelola Katalog Reward" else "Lihat Katalog Reward",
                    fontWeight = FontWeight.Bold
                )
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
        containerColor = CardWhite,
        title = {
            Text(
                text = if (initialStore == null) "Tambah Toko UMKM" else "Ubah Toko UMKM",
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

private fun formatRupiah(amount: Int): String {
    val formatter = NumberFormat.getNumberInstance(Locale("in", "ID"))
    return "Rp${formatter.format(amount)}"
}