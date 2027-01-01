package com.example.baliklagi.ui.screens.member

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.baliklagi.data.remote.MemberCardDto
import com.example.baliklagi.data.remote.StoreDto
import com.example.baliklagi.ui.components.BalikLagiLogoBadge
import com.example.baliklagi.ui.components.EmptyStateCard
import com.example.baliklagi.ui.components.ErrorStateCard
import com.example.baliklagi.ui.components.StatusBadgePill
import com.example.baliklagi.ui.components.VipForestHeaderBrush
import com.example.baliklagi.ui.theme.*
import com.example.baliklagi.viewmodel.MemberCardViewModel
import com.example.baliklagi.viewmodel.MemberCardViewModelFactory

@Composable
fun MemberCardScreen(
    isAdmin: Boolean
) {
    val context = LocalContext.current
    val factory = remember(isAdmin) { MemberCardViewModelFactory(context, isAdmin) }
    val viewModel: MemberCardViewModel = viewModel(
        key = "member_vm_$isAdmin",
        factory = factory
    )
    val state by viewModel.uiState.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var showFormDialog by remember { mutableStateOf(false) }
    var editingCard by remember { mutableStateOf<MemberCardDto?>(null) }
    var deletingCard by remember { mutableStateOf<MemberCardDto?>(null) }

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
                        editingCard = null
                        showFormDialog = true
                    },
                    containerColor = EmeraldPrimary,
                    contentColor = CardWhite
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Member")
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = { viewModel.onSearchQueryChange(it) },
                    placeholder = { 
                        Text(if (isAdmin) "Cari nama atau No. HP..." else "Cari nama toko...", color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    },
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
                IconButton(onClick = { viewModel.loadCards() }) {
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
                            onRetry = { viewModel.loadCards() }
                        )
                    }
                }
                state.cards.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        EmptyStateCard(
                            title = if (state.searchQuery.isNotBlank()) "Tidak Ditemukan" else "Belum Ada Member",
                            subtitle = if (state.searchQuery.isNotBlank()) {
                                "Pencarian \"${state.searchQuery}\" tidak ditemukan."
                            } else if (isAdmin) {
                                "Belum ada pelanggan terdaftar. Tekan tombol + untuk menambah pelanggan."
                            } else {
                                "Anda belum memiliki kartu loyalty dari toko manapun."
                            }
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = if (isAdmin) 80.dp else 16.dp)
                    ) {
                        items(state.cards, key = { it.id }) { card ->
                            if (isAdmin) {
                                AdminMemberCardItem(
                                    card = card,
                                    onEdit = {
                                        editingCard = card
                                        showFormDialog = true
                                    },
                                    onDelete = { deletingCard = card }
                                )
                            } else {
                                CustomerLoyaltyCardItem(
                                    card = card,
                                    onLeave = { deletingCard = card }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFormDialog) {
        if (isAdmin && editingCard == null) {
            AddMemberDialog(
                stores = state.ownedStores,
                isSubmitting = state.isSubmitting,
                onDismiss = { if (!state.isSubmitting) showFormDialog = false },
                onSubmit = { storeId, phone, notes ->
                    viewModel.createMemberCard(storeId, phone, notes) {
                        showFormDialog = false
                    }
                }
            )
        } else if (isAdmin && editingCard != null) {
            EditMemberDialog(
                card = editingCard!!,
                isSubmitting = state.isSubmitting,
                onDismiss = { if (!state.isSubmitting) showFormDialog = false },
                onSubmit = { status, notes ->
                    viewModel.updateMemberCard(editingCard!!.id, status, notes) {
                        showFormDialog = false
                    }
                }
            )
        }
    }

    deletingCard?.let { card ->
        AlertDialog(
            onDismissRequest = { deletingCard = null },
            containerColor = CardWhite,
            title = { Text(if (isAdmin) "Hapus Member?" else "Keluar Member?", color = TextPrimary) },
            text = {
                Text(if (isAdmin) {
                    "Yakin ingin menghapus ${card.customer?.fullName} dari toko ${card.store?.name}? Saldo ${card.pointsBalance} poin akan hilang selamanya."
                } else {
                    "Yakin ingin keluar dari member ${card.store?.name}? Sisa ${card.pointsBalance} poin Anda akan hangus."
                }, color = TextSecondary)
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteMemberCard(card.id)
                        deletingCard = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed, contentColor = CardWhite)
                ) {
                    Text(if (isAdmin) "Hapus" else "Keluar")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingCard = null }) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun AdminMemberCardItem(
    card: MemberCardDto,
    onEdit: () -> Unit,
    onDelete: () -> Unit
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
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = EmeraldSoft,
                        shape = CircleShape,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = card.customer?.fullName?.take(1)?.uppercase() ?: "?",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = card.customer?.fullName ?: "Tanpa Nama",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = card.customer?.phoneNumber ?: "-",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Status", tint = EmeraldPrimary, modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = ErrorRed, modifier = Modifier.size(20.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Toko: ${card.store?.name}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = EmeraldPrimary
                )
                Text(
                    text = "ID: ${card.memberCode}",
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace,
                    color = TextSecondary
                )
            }
            
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = BorderSoft)
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Saldo Poin",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Text(
                        text = "${card.pointsBalance}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = AmberGold
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    StatusBadgePill(status = card.status)
                    if (!card.notes.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Catatan: ${card.notes}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomerLoyaltyCardItem(
    card: MemberCardDto,
    onLeave: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(VipForestHeaderBrush)
        ) {
            // Decorative transparent circle
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .offset(x = 200.dp, y = (-50).dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f))
            )
            
            Column(modifier = Modifier.padding(24.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BalikLagiLogoBadge(size = 32.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = card.store?.name ?: "Toko",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = CardWhite
                        )
                    }
                    StatusBadgePill(status = card.status)
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                Text(
                    text = "SALDO POIN MEMBER",
                    style = MaterialTheme.typography.labelMedium,
                    letterSpacing = 1.sp,
                    color = EmeraldSoft.copy(alpha = 0.8f)
                )
                Text(
                    text = "${card.pointsBalance} Poin",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFFBBF24) // Bright Gold for contrast against dark green
                )
                
                Spacer(modifier = Modifier.height(32.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = card.memberCode,
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 2.sp,
                        color = CardWhite.copy(alpha = 0.7f)
                    )
                    
                    TextButton(
                        onClick = onLeave,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.height(24.dp)
                    ) {
                        Text("Keluar Member", color = ErrorSoft, style = MaterialTheme.typography.labelSmall)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = ErrorSoft, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddMemberDialog(
    stores: List<StoreDto>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (Long, String, String?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var selectedStore by remember { mutableStateOf(stores.firstOrNull()) }
    var phone by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = { Text("Daftar Member Baru", fontWeight = FontWeight.Bold, color = TextPrimary) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (stores.isEmpty()) {
                    Text("Anda belum memiliki toko. Buat toko terlebih dahulu.", color = ErrorRed)
                } else {
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { if (!isSubmitting) expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = selectedStore?.name ?: "Pilih Toko",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Toko") },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EmeraldPrimary,
                                unfocusedBorderColor = BorderSoft
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            containerColor = CardWhite
                        ) {
                            stores.forEach { store ->
                                DropdownMenuItem(
                                    text = { Text(store.name, color = TextPrimary) },
                                    onClick = {
                                        selectedStore = store
                                        expanded = false
                                        errorText = null
                                    }
                                )
                            }
                        }
                    }
                    
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it; errorText = null },
                        label = { Text("Nomor HP Pelanggan") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        enabled = !isSubmitting,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = BorderSoft
                        )
                    )
                    
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Catatan (Opsional)") },
                        enabled = !isSubmitting,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = BorderSoft
                        )
                    )

                    if (errorText != null) {
                        Text(text = errorText!!, color = ErrorRed, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting && stores.isNotEmpty(),
                onClick = {
                    when {
                        selectedStore == null -> errorText = "Pilih toko terlebih dahulu"
                        phone.isBlank() -> errorText = "Nomor HP wajib diisi"
                        else -> onSubmit(selectedStore!!.id, phone.trim(), notes)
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

@Composable
private fun EditMemberDialog(
    card: MemberCardDto,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, String?) -> Unit
) {
    var isActive by remember { mutableStateOf(card.status == "ACTIVE") }
    var notes by remember { mutableStateOf(card.notes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = { Text("Ubah Status Member", fontWeight = FontWeight.Bold, color = TextPrimary) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Pelanggan: ${card.customer?.fullName ?: "-"}",
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Status Aktif", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Switch(
                        checked = isActive,
                        onCheckedChange = { isActive = it },
                        enabled = !isSubmitting,
                        colors = SwitchDefaults.colors(checkedThumbColor = EmeraldPrimary, checkedTrackColor = EmeraldSoft)
                    )
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Catatan") },
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = BorderSoft
                    )
                )
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting,
                onClick = { onSubmit(if (isActive) "ACTIVE" else "INACTIVE", notes) },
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
