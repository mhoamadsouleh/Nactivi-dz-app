package com.djezzy.app.ui.account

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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.djezzy.app.ui.components.GlassCard
import com.djezzy.app.ui.theme.*
import com.djezzy.app.viewmodel.AuthViewModel
import com.djezzy.app.viewmodel.HomeViewModel

@Composable
fun AccountScreen(
    authViewModel: AuthViewModel,
    homeViewModel: HomeViewModel
) {
    val session by homeViewModel.session.collectAsState()
    var showLogoutDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        // Profile header
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape    = RoundedCornerShape(24.dp),
            colors   = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Purple800, Purple600.copy(alpha = 0.7f))
                        )
                    )
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(Purple500.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("👤", fontSize = 36.sp)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text  = session?.phone ?: "",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = GreenAccent.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = "مفعّل ✓",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            color = GreenAccent,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // Account info
        Text("معلومات الحساب", style = MaterialTheme.typography.titleMedium, color = OnDark, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            InfoRow(icon = Icons.Default.Phone, label = "رقم الهاتف", value = session?.phone ?: "-")
            Divider(color = Purple700.copy(alpha = 0.3f), modifier = Modifier.padding(vertical = 10.dp))
            InfoRow(icon = Icons.Default.SimCard, label = "الشبكة", value = "Djezzy الجزائر")
        }

        Spacer(Modifier.height(24.dp))

        // App info
        Text("حول التطبيق", style = MaterialTheme.typography.titleMedium, color = OnDark, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            InfoRow(icon = Icons.Default.Apps, label = "اسم التطبيق", value = "جيزي بلس")
            Divider(color = Purple700.copy(alpha = 0.3f), modifier = Modifier.padding(vertical = 10.dp))
            InfoRow(icon = Icons.Default.Info, label = "الإصدار", value = "1.0.0")
            Divider(color = Purple700.copy(alpha = 0.3f), modifier = Modifier.padding(vertical = 10.dp))
            InfoRow(icon = Icons.Default.Wifi, label = "API", value = "Djezzy v1 (apim.djezzy.dz)")
        }

        Spacer(Modifier.height(24.dp))

        // Services summary
        Text("الخدمات المتاحة", style = MaterialTheme.typography.titleMedium, color = OnDark, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))

        listOf(
            "📊" to "عرض الرصيد والباقات النشطة",
            "🎁" to "تفعيل 2Go أسبوعية مجاناً",
            "📦" to "13 عرض بيانات مدفوع",
            "👥" to "دعوة صديق والحصول على 1GB",
            "🔄" to "تحويل نوع الشريحة"
        ).forEach { (emoji, service) ->
            Row(
                modifier = Modifier.padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(emoji, fontSize = 18.sp)
                Spacer(Modifier.width(10.dp))
                Text(service, color = OnDark, style = MaterialTheme.typography.bodyMedium)
            }
        }

        Spacer(Modifier.height(32.dp))

        // Logout
        OutlinedButton(
            onClick = { showLogoutDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape  = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = RedAccent),
            border = BorderStroke(1.dp, RedAccent.copy(alpha = 0.5f))
        ) {
            Icon(Icons.Default.Logout, contentDescription = null, tint = RedAccent, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("تسجيل الخروج", fontWeight = FontWeight.SemiBold, color = RedAccent)
        }

        Spacer(Modifier.height(32.dp))
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest  = { showLogoutDialog = false },
            containerColor    = DarkCard,
            titleContentColor = Color.White,
            textContentColor  = OnDarkMuted,
            icon  = { Icon(Icons.Default.Logout, contentDescription = null, tint = RedAccent, modifier = Modifier.size(32.dp)) },
            title = { Text("تسجيل الخروج", fontWeight = FontWeight.Bold) },
            text  = { Text("هل أنت متأكد من تسجيل الخروج؟") },
            confirmButton = {
                Button(
                    onClick = { authViewModel.logout(); showLogoutDialog = false },
                    colors  = ButtonDefaults.buttonColors(containerColor = RedAccent)
                ) {
                    Text("خروج", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("إلغاء", color = OnDarkMuted)
                }
            }
        )
    }
}

@Composable
private fun InfoRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = Purple400, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(label, color = OnDarkMuted, style = MaterialTheme.typography.bodyMedium)
        }
        Text(value, color = OnDark, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}
