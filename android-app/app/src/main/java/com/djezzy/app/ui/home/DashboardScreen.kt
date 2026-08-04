package com.djezzy.app.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import com.djezzy.app.data.models.UiState
import com.djezzy.app.ui.components.*
import com.djezzy.app.ui.theme.*
import com.djezzy.app.viewmodel.HomeViewModel

@Composable
fun DashboardScreen(viewModel: HomeViewModel) {
    val balanceState by viewModel.balanceState.collectAsState()
    val walkState    by viewModel.walkState.collectAsState()
    val session      by viewModel.session.collectAsState()

    var banner by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    LaunchedEffect(Unit) { viewModel.loadBalance() }

    LaunchedEffect(walkState) {
        when (val s = walkState) {
            is UiState.Success -> {
                banner = Pair(true, s.data)
                viewModel.resetWalkState()
            }
            is UiState.Error -> {
                banner = Pair(false, s.message)
                viewModel.resetWalkState()
            }
            else -> {}
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Purple800.copy(alpha = 0.9f), DarkBg)
                        )
                    )
                    .padding(24.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("مرحباً! 👋", style = MaterialTheme.typography.labelLarge, color = Purple300)
                            Text(
                                session?.phone ?: "",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IconButton(
                            onClick = { viewModel.loadBalance() },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Purple800.copy(alpha = 0.6f))
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "تحديث", tint = Purple300)
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            // Balance
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                when (val s = balanceState) {
                    is UiState.Loading -> {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            shape  = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = DarkCard)
                        ) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = Purple400, strokeWidth = 2.dp)
                            }
                        }
                    }
                    is UiState.Success -> {
                        BalanceCard(
                            balance          = s.data.balance,
                            phone            = s.data.phone,
                            subscriptionType = s.data.subscriptionType
                        )
                    }
                    is UiState.Error -> {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(s.message, color = AmberAccent, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                    else -> {}
                }

                Spacer(Modifier.height(20.dp))

                // Walk 2Go
                Text("الخدمات المجانية", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape    = RoundedCornerShape(20.dp),
                    colors   = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFF064E3B), Color(0xFF065F46).copy(alpha = 0.7f))
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(GreenAccent.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🎁", fontSize = 26.sp)
                            }
                            Spacer(Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("2Go أسبوعية مجانية", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Text("جيغا أسبوعية بدون تكلفة", color = GreenAccent.copy(alpha = 0.8f), style = MaterialTheme.typography.bodyMedium)
                            }
                            Spacer(Modifier.width(8.dp))
                            FilledTonalButton(
                                onClick = { viewModel.activateWalk2Go() },
                                shape   = RoundedCornerShape(12.dp),
                                colors  = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = GreenAccent.copy(alpha = 0.25f),
                                    contentColor   = GreenAccent
                                ),
                                enabled = walkState !is UiState.Loading
                            ) {
                                if (walkState is UiState.Loading) {
                                    CircularProgressIndicator(color = GreenAccent, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                } else {
                                    Text("تفعيل", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                // Active packages
                if (balanceState is UiState.Success) {
                    val info = (balanceState as UiState.Success).data
                    if (info.products.isNotEmpty()) {
                        Text("الباقات النشطة", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        info.products.forEach { product ->
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(Cyan500.copy(alpha = 0.15f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.DataUsage, contentDescription = null, tint = Cyan400, modifier = Modifier.size(20.dp))
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column {
                                            Text(product.name, color = OnDark, fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodyMedium)
                                            if (product.expiryAt != null)
                                                Text("ينتهي: ${product.expiryAt}", color = OnDarkMuted, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                    Text(product.remaining, color = Cyan400, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                        }
                    } else {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                                Text("لا توجد باقات نشطة", color = OnDarkMuted, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }

        // Banner
        banner?.let { (isSuccess, msg) ->
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                Column(modifier = Modifier.padding(bottom = 16.dp)) {
                    StatusBanner(message = msg, isSuccess = isSuccess) { banner = null }
                }
            }
        }

        if (walkState is UiState.Loading) LoadingOverlay()
    }
}
