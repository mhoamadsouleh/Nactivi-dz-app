package com.djezzy.app.ui.migration

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.djezzy.app.data.models.MigrationOption
import com.djezzy.app.data.models.UiState
import com.djezzy.app.ui.components.*
import com.djezzy.app.ui.theme.*
import com.djezzy.app.viewmodel.HomeViewModel

@Composable
fun MigrationScreen(viewModel: HomeViewModel) {
    val optionsState  by viewModel.migrationOptions.collectAsState()
    val resultState   by viewModel.migrationResult.collectAsState()

    var confirmOption by remember { mutableStateOf<MigrationOption?>(null) }
    var banner        by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    LaunchedEffect(Unit) { viewModel.loadMigrationOptions() }

    LaunchedEffect(resultState) {
        when (val s = resultState) {
            is UiState.Success -> {
                banner = Pair(true, s.data)
                viewModel.resetMigrationResult()
                viewModel.loadMigrationOptions()
            }
            is UiState.Error -> {
                banner = Pair(false, s.message)
                viewModel.resetMigrationResult()
            }
            else -> {}
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp)) {
                    SectionHeader(
                        title    = "تحويل نوع الشريحة",
                        subtitle = "غيّر خطتك حسب احتياجاتك"
                    )
                    Spacer(Modifier.height(16.dp))

                    // Info banner
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape    = RoundedCornerShape(16.dp),
                        colors   = CardDefaults.cardColors(containerColor = Color.Transparent)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Cyan500.copy(alpha = 0.15f), Purple600.copy(alpha = 0.1f))
                                    )
                                )
                                .padding(16.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = Cyan400, modifier = Modifier.size(24.dp))
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text  = "اختر الخطة التي تريد الانتقال إليها. التغيير فوري.",
                                    color = OnDark,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Refresh button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { viewModel.loadMigrationOptions() }) {
                            Icon(Icons.Default.Refresh, contentDescription = null, tint = Purple400, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("تحديث", color = Purple400)
                        }
                    }
                }
            }

            when (val s = optionsState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Purple400)
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Warning, null, tint = AmberAccent, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(s.message, color = AmberAccent, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
                is UiState.Success -> {
                    if (s.data.isEmpty()) {
                        item {
                            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Box(Modifier.fillMaxWidth().padding(8.dp), contentAlignment = Alignment.Center) {
                                        Text("لا توجد خيارات تحويل متاحة حالياً", color = OnDarkMuted, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        }
                    } else {
                        items(s.data) { option ->
                            MigrationOptionCard(
                                option    = option,
                                onSelect  = { confirmOption = option },
                                modifier  = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
                else -> {}
            }
        }

        // Confirmation dialog
        confirmOption?.let { option ->
            val name = option.name?.ar ?: option.name?.fr ?: "خيار ${option.id}"
            val desc = option.description?.ar ?: option.description?.fr

            AlertDialog(
                onDismissRequest  = { confirmOption = null },
                containerColor    = DarkCard,
                titleContentColor = Color.White,
                textContentColor  = OnDarkMuted,
                title = { Text("تأكيد التحويل", fontWeight = FontWeight.Bold) },
                text  = {
                    Column {
                        Text("هل تريد الانتقال إلى:")
                        Spacer(Modifier.height(10.dp))
                        Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = DarkElevated)) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(name, color = OnDark, fontWeight = FontWeight.SemiBold)
                                if (desc != null) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(desc, color = OnDarkMuted, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.executeMigration(option); confirmOption = null },
                        colors  = ButtonDefaults.buttonColors(containerColor = Cyan500)
                    ) {
                        Text("تحويل الآن", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { confirmOption = null }) {
                        Text("إلغاء", color = OnDarkMuted)
                    }
                }
            )
        }

        // Banner
        banner?.let { (isSuccess, msg) ->
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                Column(modifier = Modifier.padding(bottom = 16.dp)) {
                    StatusBanner(message = msg, isSuccess = isSuccess) { banner = null }
                }
            }
        }

        if (resultState is UiState.Loading) LoadingOverlay()
    }
}

@Composable
fun MigrationOptionCard(
    option: MigrationOption,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val name = option.name?.ar ?: option.name?.fr ?: "خيار ${option.id}"
    val desc = option.description?.ar ?: option.description?.fr

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect),
        shape    = RoundedCornerShape(18.dp),
        colors   = CardDefaults.cardColors(containerColor = DarkElevated),
        border   = BorderStroke(1.dp, Cyan500.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(Cyan500.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = Cyan400, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(name, color = Color.White, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
                if (desc != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(desc, color = OnDarkMuted, style = MaterialTheme.typography.bodyMedium)
                }
            }
            Icon(Icons.Default.ArrowForwardIos, contentDescription = null, tint = Cyan400, modifier = Modifier.size(18.dp))
        }
    }
}
