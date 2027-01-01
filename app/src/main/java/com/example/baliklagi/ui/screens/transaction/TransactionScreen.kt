package com.example.baliklagi.ui.screens.transaction

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.baliklagi.viewmodel.ArchiveViewModel
import com.example.baliklagi.viewmodel.ArchiveViewModelFactory
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.baliklagi.data.remote.PointTransactionDto
import com.example.baliklagi.data.remote.MemberCardDto
import com.example.baliklagi.ui.components.EmptyStateCard
import com.example.baliklagi.ui.components.ErrorStateCard
import com.example.baliklagi.ui.components.PointsBadgePill
import com.example.baliklagi.ui.theme.*
import com.example.baliklagi.viewmodel.TransactionViewModel
import com.example.baliklagi.viewmodel.TransactionViewModelFactory
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionScreen(
    isAdmin: Boolean
) {
    val context = LocalContext.current
    val factory = remember(isAdmin) { TransactionViewModelFactory(context, isAdmin) }
    val viewModel: TransactionViewModel = viewModel(
        key = "transaction_vm_$isAdmin",
        factory = factory
    )
    val state by viewModel.uiState.collectAsState()

    val archiveFactory = remember { ArchiveViewModelFactory(context) }
    val archiveViewModel: ArchiveViewModel = viewModel(key = "archive_vm_tx", factory = archiveFactory)
    val archiveState by archiveViewModel.uiState.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var showFormDialog by remember { mutableStateOf(false) }
    var editingTx by remember { mutableStateOf<PointTransactionDto?>(null) }
    var deletingTx by remember { mutableStateOf<PointTransactionDto?>(null) }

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
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End) {
                if (isAdmin) {
                    FloatingActionButton(
                        onClick = {
                            editingTx = null
                            showFormDialog = true
                        },
                        containerColor = EmeraldPrimary,
                        contentColor = CardWhite
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Tambah Transaksi")
                    }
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
                        Text(if (isAdmin) "Cari nama atau nomor nota..." else "Cari toko atau nota...", color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                IconButton(onClick = { viewModel.loadTransactions() }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Muat ulang", tint = EmeraldPrimary)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            if (isAdmin && state.transactions.isNotEmpty()) {
                OutlinedButton(
                    onClick = {
                        val content = state.transactions.joinToString("\n\n") { tx ->
                            """
                                Waktu   : ${tx.createdAt}
                                Member  : ${tx.memberCard?.customer?.fullName} (${tx.memberCard?.memberCode})
                                Toko    : ${tx.store?.name}
                                Total   : ${formatRupiah(tx.transactionAmount)}
                                Poin    : +${tx.pointsEarned}
                                Nota    : ${tx.receiptNote ?: "-"}
                            """.trimIndent()
                        }
                        archiveViewModel.saveFile("ringkasan_transaksi_${System.currentTimeMillis()}.txt", "DAFTAR TRANSAKSI\n\n$content")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldPrimary),
                    border = BorderStroke(1.dp, EmeraldPrimary)
                ) {
                    Icon(Icons.Default.SaveAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Simpan Ringkasan (.txt)", fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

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
                            onRetry = { viewModel.loadTransactions() }
                        )
                    }
                }
                state.transactions.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        EmptyStateCard(
                            title = if (state.searchQuery.isNotBlank()) "Tidak Ditemukan" else "Belum Ada Transaksi",
                            subtitle = if (state.searchQuery.isNotBlank()) {
                                "Transaksi \"${state.searchQuery}\" tidak ditemukan."
                            } else if (isAdmin) {
                                "Tekan tombol + untuk mencatat transaksi dan memberikan poin pelanggan."
                            } else {
                                "Belum ada riwayat transaksi atau poin masuk."
                            }
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = if (isAdmin) 80.dp else 16.dp)
                    ) {
                        items(state.transactions, key = { it.id }) { tx ->
                            TransactionCardItem(
                                tx = tx,
                                isAdmin = isAdmin,
                                onEdit = {
                                    editingTx = tx
                                    showFormDialog = true
                                },
                                onDelete = { deletingTx = tx }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showFormDialog) {
        TransactionFormDialog(
            initialTx = editingTx,
            members = state.members,
            isSubmitting = state.isSubmitting,
            onDismiss = { if (!state.isSubmitting) showFormDialog = false },
            onSubmit = { cardId, amount, note ->
                if (editingTx == null) {
                    viewModel.createTransaction(cardId, amount, note) { showFormDialog = false }
                } else {
                    viewModel.updateTransaction(editingTx!!.id, amount, note) { showFormDialog = false }
                }
            }
        )
    }

    deletingTx?.let { tx ->
        AlertDialog(
            onDismissRequest = { deletingTx = null },
            containerColor = CardWhite,
            title = { Text("Hapus Transaksi?", color = TextPrimary) },
            text = {
                Text("Yakin ingin menghapus transaksi ini? Poin yang sudah diberikan (+${tx.pointsEarned}) akan ditarik kembali dari saldo pelanggan.", color = TextSecondary)
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteTransaction(tx.id)
                        deletingTx = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed, contentColor = CardWhite)
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingTx = null }) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun TransactionCardItem(
    tx: PointTransactionDto,
    isAdmin: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            // Left Accent Strip
            Surface(
                modifier = Modifier.width(6.dp).fillMaxHeight(),
                color = EmeraldPrimary
            ) {}
            
            Column(modifier = Modifier.padding(16.dp).weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = EmeraldSoft,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Receipt, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            if (isAdmin) {
                                Text(
                                    text = tx.memberCard?.customer?.fullName ?: "Member ${tx.memberCard?.memberCode}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${tx.memberCard?.customer?.phoneNumber ?: "-"} | ${tx.store?.name ?: ""}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            } else {
                                Text(
                                    text = tx.store?.name ?: "Toko",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                    
                    PointsBadgePill(text = "+${tx.pointsEarned} Poin")
                }

                Spacer(modifier = Modifier.height(16.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = "Total Belanja:",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            text = formatRupiah(tx.transactionAmount),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = tx.createdAt ?: "-",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
            
                    if (isAdmin) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                onClick = onEdit,
                                modifier = Modifier.size(32.dp).background(EmeraldSoft, RoundedCornerShape(8.dp))
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                            }
                            IconButton(
                                onClick = onDelete,
                                modifier = Modifier.size(32.dp).background(ErrorSoft, RoundedCornerShape(8.dp))
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = ErrorRed, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
                
                if (!tx.receiptNote.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = SurfaceBg,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Catatan: ${tx.receiptNote}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransactionFormDialog(
    initialTx: PointTransactionDto?,
    members: List<MemberCardDto>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (Long, Int, String?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var selectedMember by remember { mutableStateOf<MemberCardDto?>(null) }
    var memberSearch by remember { mutableStateOf("") }
    
    // Auto-select when editing
    LaunchedEffect(initialTx, members) {
        if (initialTx != null && selectedMember == null) {
            selectedMember = members.find { it.id == initialTx.memberCardId }
        }
    }

    val filteredMembers = members.filter {
        it.customer?.fullName?.contains(memberSearch, ignoreCase = true) == true ||
        it.customer?.phoneNumber?.contains(memberSearch, ignoreCase = true) == true ||
        it.memberCode.contains(memberSearch, ignoreCase = true)
    }

    var amountText by remember { mutableStateOf((initialTx?.transactionAmount ?: "").toString()) }
    var note by remember { mutableStateOf(initialTx?.receiptNote ?: "") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = { Text(if (initialTx == null) "Catat Transaksi" else "Ubah Transaksi", fontWeight = FontWeight.Bold, color = TextPrimary) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (initialTx == null) {
                    if (members.isEmpty()) {
                        Text("Belum ada member aktif. Tambahkan member terlebih dahulu.", color = ErrorRed)
                    } else {
                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { if (!isSubmitting) expanded = !expanded }
                        ) {
                            OutlinedTextField(
                                value = selectedMember?.let { "${it.customer?.fullName} - ${it.store?.name}" } ?: "Pilih Pelanggan",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Pelanggan (Member)") },
                                modifier = Modifier.menuAnchor().fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary)
                            )
                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false },
                                containerColor = CardWhite,
                                modifier = Modifier.heightIn(max = 250.dp)
                            ) {
                                OutlinedTextField(
                                    value = memberSearch,
                                    onValueChange = { memberSearch = it },
                                    placeholder = { Text("Cari nama/HP...") },
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary)
                                )
                                filteredMembers.forEach { member ->
                                    DropdownMenuItem(
                                        text = { 
                                            Column {
                                                Text(member.customer?.fullName ?: "-", fontWeight = FontWeight.Bold, color = TextPrimary)
                                                Text("${member.customer?.phoneNumber ?: "-"} | Toko: ${member.store?.name}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                            }
                                        },
                                        onClick = {
                                            selectedMember = member
                                            expanded = false
                                            errorText = null
                                            memberSearch = ""
                                        }
                                    )
                                }
                            }
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = "${initialTx.memberCard?.customer?.fullName} - ${initialTx.store?.name}",
                        onValueChange = {},
                        readOnly = true,
                        enabled = false,
                        label = { Text("Pelanggan (Tidak dapat diubah)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() }; errorText = null },
                    label = { Text("Nominal Belanja (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary)
                )
                
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Nomor Nota / Catatan (Opsional)") },
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary)
                )

                if (errorText != null) {
                    Text(text = errorText!!, color = ErrorRed, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting && (initialTx != null || members.isNotEmpty()),
                onClick = {
                    val amount = amountText.toIntOrNull() ?: 0
                    val cardId = selectedMember?.id ?: initialTx?.memberCardId ?: 0L
                    
                    when {
                        cardId == 0L -> errorText = "Pilih pelanggan terlebih dahulu"
                        amount <= 0 -> errorText = "Nominal belanja harus lebih dari Rp0"
                        else -> onSubmit(cardId, amount, note)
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
