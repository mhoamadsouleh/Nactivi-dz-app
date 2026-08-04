package com.djezzy.app.ui.auth

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.djezzy.app.data.models.UiState
import com.djezzy.app.ui.components.*
import com.djezzy.app.ui.theme.*
import com.djezzy.app.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onOtpSent: () -> Unit
) {
    val sendState by viewModel.sendOtpState.collectAsState()

    var phone by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(sendState) {
        when (val s = sendState) {
            is UiState.Success -> {
                viewModel.resetSendOtpState()
                onOtpSent()
            }
            is UiState.Error -> {
                showError = s.message
            }
            else -> {}
        }
    }

    GradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(Modifier.height(48.dp))

            // Logo section
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Purple600, Purple900)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("📶", fontSize = 44.sp)
            }

            Spacer(Modifier.height(24.dp))

            Text(
                text = "جيزي بلس",
                style = MaterialTheme.typography.displayMedium,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "خدمات جيزي في مكان واحد",
                style = MaterialTheme.typography.bodyLarge,
                color = Purple300,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(48.dp))

            // Phone field
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text  = "رقم الهاتف",
                    style = MaterialTheme.typography.labelLarge,
                    color = OnDarkMuted
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = {
                        phone = it.replace(Regex("[^0-9]"), "")
                        showError = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("07XXXXXXXX", color = OnDarkMuted.copy(alpha = 0.5f))
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Phone, contentDescription = null, tint = Purple400)
                    },
                    prefix = { Text("+213 | ", color = Purple400, fontWeight = FontWeight.Medium) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = Purple500,
                        unfocusedBorderColor = Purple700.copy(alpha = 0.4f),
                        focusedTextColor     = Color.White,
                        unfocusedTextColor   = Color.White,
                        cursorColor          = Purple400
                    ),
                    shape = RoundedCornerShape(14.dp),
                    isError = showError != null
                )

                AnimatedVisibility(showError != null) {
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = RedAccent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(showError ?: "", color = RedAccent, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            PrimaryButton(
                text      = "إرسال رمز التحقق",
                onClick   = { viewModel.sendOtp(phone) },
                isLoading = sendState is UiState.Loading,
                enabled   = phone.length >= 10,
                icon      = Icons.Default.Send
            )

            Spacer(Modifier.height(32.dp))

            // Info chips
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                listOf("⚡ سريع", "🔒 آمن", "✅ مجاني").forEach { label ->
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape    = RoundedCornerShape(10.dp),
                        color    = DarkCard
                    ) {
                        Text(
                            text     = label,
                            modifier = Modifier.padding(8.dp),
                            style    = MaterialTheme.typography.labelSmall,
                            color    = OnDarkMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        if (sendState is UiState.Loading) {
            LoadingOverlay()
        }
    }
}
