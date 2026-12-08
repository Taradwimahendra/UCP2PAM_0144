package com.example.ternak.uicontroller.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternak.R
import com.example.ternak.modeldata.DataTernak
import com.example.ternak.uicontroller.route.DestinasiDetail
import com.example.ternak.uicontroller.viewmodel.DetailViewModel
import com.example.ternak.uicontroller.viewmodel.StatusUiDetail
import com.example.ternak.viewmodel.PenyediaViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailTernakScreen(
    navigateToEditItem: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    Scaffold(
        containerColor = DarkBg,
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiDetail.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        floatingActionButton = {
            val uiState = viewModel.statusUiDetail
            FloatingActionButton(
                onClick = {
                    if (uiState is StatusUiDetail.Success) {
                        navigateToEditItem(uiState.satuTernak.id)
                    }
                },
                containerColor = EmeraldPrimary,
                contentColor = Color(0xFF052E16),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = stringResource(R.string.edit_ternak)
                )
            }
        },
        modifier = modifier
    ) { innerPadding ->
        val coroutineScope = rememberCoroutineScope()
        BodyDetailTernak(
            statusUiDetail = viewModel.statusUiDetail,
            onDelete = {
                coroutineScope.launch {
                    viewModel.hapusSatuTernak()
                    navigateBack()
                }
            },
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        )
    }
}

@Composable
private fun BodyDetailTernak(
    statusUiDetail: StatusUiDetail,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        var deleteConfirmationRequired by rememberSaveable { mutableStateOf(false) }

        when (statusUiDetail) {
            is StatusUiDetail.Loading -> Box(
                modifier = Modifier.fillMaxWidth().padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = EmeraldPrimary)
            }
            is StatusUiDetail.Error -> Text(stringResource(R.string.gagal), color = Color(0xFFF85149))
            is StatusUiDetail.Success -> {
                DetailDataTernak(
                    ternak = statusUiDetail.satuTernak,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = { deleteConfirmationRequired = true },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color(0xFFF85149)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color(0xFFF85149).copy(alpha = 0.1f),
                        contentColor = Color(0xFFF85149)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.delete), fontWeight = FontWeight.Bold)
                }
            }
        }

        if (deleteConfirmationRequired) {
            DeleteConfirmationDialog(
                onDeleteConfirm = {
                    deleteConfirmationRequired = false
                    onDelete()
                },
                onDeleteCancel = { deleteConfirmationRequired = false }
            )
        }
    }
}

@Composable
fun DetailDataTernak(
    ternak: DataTernak,
    modifier: Modifier = Modifier
) {
    val isTersedia = ternak.status.equals("tersedia", ignoreCase = true)
    val badgeColor = if (isTersedia) EmeraldPrimary else Color(0xFFF85149)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(DarkCard)
            .border(1.dp, DarkBorder, RoundedCornerShape(24.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(EmeraldPrimary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Pets, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(28.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = ternak.nama, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text(text = ternak.jenis, fontSize = 14.sp, color = TextSecondary)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(badgeColor.copy(alpha = 0.15f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = ternak.status.uppercase(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = badgeColor
                )
            }
        }

        HorizontalDivider(color = DarkBorder)

        BarisDetailData("ID Hewan", "#${ternak.id}")
        BarisDetailData("Tanggal Lahir", ternak.tanggalLahir ?: "-")
        BarisDetailData("Harga Jual", "Rp ${ternak.harga}", valueColor = EmeraldPrimary)
    }
}

@Composable
private fun BarisDetailData(
    labelResID: String,
    itemDetail: String,
    modifier: Modifier = Modifier,
    valueColor: Color = TextPrimary
) {
    Row(modifier = modifier.fillMaxWidth()) {
        Text(text = labelResID, color = TextSecondary, fontSize = 14.sp)
        Spacer(modifier = Modifier.weight(1f))
        Text(text = itemDetail, fontWeight = FontWeight.Bold, color = valueColor, fontSize = 15.sp)
    }
}

@Composable
private fun DeleteConfirmationDialog(
    onDeleteConfirm: () -> Unit,
    onDeleteCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        onDismissRequest = onDeleteCancel,
        containerColor = DarkCard,
        title = { Text(stringResource(R.string.attention), color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = { Text(stringResource(R.string.tanya), color = TextSecondary) },
        modifier = modifier,
        dismissButton = {
            TextButton(onClick = onDeleteCancel) {
                Text(stringResource(R.string.no), color = TextSecondary)
            }
        },
        confirmButton = {
            TextButton(onClick = onDeleteConfirm) {
                Text(stringResource(R.string.yes), color = Color(0xFFF85149), fontWeight = FontWeight.Bold)
            }
        }
    )
}