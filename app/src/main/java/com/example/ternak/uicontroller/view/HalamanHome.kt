package com.example.ternak.uicontroller.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternak.R
import com.example.ternak.modeldata.DataTernak
import com.example.ternak.uicontroller.viewmodel.HomeViewModel
import com.example.ternak.uicontroller.viewmodel.StatusUiTernak
import com.example.ternak.viewmodel.PenyediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navigateToItemEntry: () -> Unit,
    navigateToItemUpdate: (Int) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    Scaffold(
        containerColor = DarkBg,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Pets, contentDescription = null, tint = EmeraldPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("TernakKU", fontWeight = FontWeight.Bold, color = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBg),
                actions = {
                    IconButton(onClick = { viewModel.logout(onLogout) }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Logout",
                            tint = Color(0xFFF85149)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = navigateToItemEntry,
                containerColor = EmeraldPrimary,
                contentColor = Color(0xFF052E16),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.entry_ternak))
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            // Bento Summary Card
            if (viewModel.listTernak is StatusUiTernak.Success) {
                val daftar = (viewModel.listTernak as StatusUiTernak.Success).ternak
                val tersedia = daftar.count { it.status.equals("tersedia", ignoreCase = true) }
                val terjual = daftar.count { it.status.equals("terjual", ignoreCase = true) }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatBox("Total Ternak", "${daftar.size}", EmeraldPrimary, Modifier.weight(1f))
                    StatBox("Tersedia", "$tersedia", Color(0xFF38BDF8), Modifier.weight(1f))
                    StatBox("Terjual", "$terjual", Color(0xFFFBBF24), Modifier.weight(1f))
                }
            }

            // Search Bar
            OutlinedTextField(
                value = viewModel.searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                placeholder = { Text("Cari nama, jenis, atau status...", color = TextSecondary) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = EmeraldPrimary) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = DarkCard,
                    unfocusedContainerColor = DarkCard,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedBorderColor = EmeraldPrimary,
                    unfocusedBorderColor = DarkBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )

            HomeBody(
                statusUiTernak = viewModel.listTernak,
                onTernakClick = navigateToItemUpdate,
                retryAction = { viewModel.loadTernak() },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun StatBox(label: String, nilai: String, accentColor: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(DarkCard)
            .border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Text(text = label, fontSize = 11.sp, color = TextSecondary)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = nilai, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = accentColor)
    }
}

@Composable
fun HomeBody(
    statusUiTernak: StatusUiTernak,
    onTernakClick: (Int) -> Unit,
    retryAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        when (statusUiTernak) {
            is StatusUiTernak.Loading -> CircularProgressIndicator(color = EmeraldPrimary)
            is StatusUiTernak.Success -> {
                if (statusUiTernak.ternak.isEmpty()) {
                    Text("Belum ada data hewan ternak", color = TextSecondary)
                } else {
                    DaftarTernak(
                        itemTernak = statusUiTernak.ternak,
                        onTernakClick = { onTernakClick(it.id) },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            is StatusUiTernak.Error -> ErrorScreen(retryAction = retryAction)
        }
    }
}

@Composable
fun ErrorScreen(retryAction: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = stringResource(R.string.gagal), color = TextSecondary, modifier = Modifier.padding(16.dp))
        Button(
            onClick = retryAction,
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.Black)
        ) {
            Text(stringResource(R.string.retry), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun DaftarTernak(
    itemTernak: List<DataTernak>,
    onTernakClick: (DataTernak) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 80.dp)
    ) {
        items(items = itemTernak, key = { it.id }) { ternak ->
            ItemTernak(
                ternak = ternak,
                modifier = Modifier.clickable { onTernakClick(ternak) }
            )
        }
    }
}

@Composable
fun ItemTernak(
    ternak: DataTernak,
    modifier: Modifier = Modifier
) {
    val isTersedia = ternak.status.equals("tersedia", ignoreCase = true)
    val badgeBg = if (isTersedia) EmeraldPrimary.copy(alpha = 0.15f) else Color(0xFFF85149).copy(alpha = 0.15f)
    val badgeText = if (isTersedia) EmeraldPrimary else Color(0xFFF85149)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.horizontalGradient(listOf(DarkCard, Color(0xFF1C232D)))
            )
            .border(1.dp, DarkBorder, RoundedCornerShape(18.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(EmeraldPrimary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Pets, contentDescription = null, tint = EmeraldPrimary)
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = ternak.nama,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = "${ternak.jenis} • Rp ${ternak.harga}",
                fontSize = 13.sp,
                color = TextSecondary
            )
            if (!ternak.tanggalLahir.isNullOrBlank()) {
                Text(
                    text = "Lahir: ${ternak.tanggalLahir}",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(badgeBg)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = ternak.status.uppercase(),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = badgeText
            )
        }
    }
}