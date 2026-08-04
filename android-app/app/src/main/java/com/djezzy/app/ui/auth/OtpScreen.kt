package com.djezzy.app.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.djezzy.app.data.models.UiState
import com.djezzy.app.ui.components.*
import com.djezzy.app.ui.theme.*
import com.djezzy.app.viewmodel.AuthViewModel
import kotlinx.coroutines.delay

@Composable
fun OtpScreen(
    viewModel: AuthViewModel,
    onVerified: () -> Unit,
    onBack: () -> Unit
) {
    val verifyState by viewModel.verifyOtpState.collectAsState()
    val phone       by viewModel.currentPhone.collectAsState()

    var otp       by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf<String?>(null) }
    var countdown by remember { mutableIntStateOf(60) }
    var canResend by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (countdown > 0) { delay(1000L); countdown-- }
        canResend = true
    }

    LaunchedEffect(verifyState) {
        when (val s = verifyState) {
            is UiState.Success -> {
                viewModel.resetVerifyState()
                onVerified()
            }
            is UiState.Error -> {
                showError = s.message
                otp = ""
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
            // Back
            Row(modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "رجوع", tint = OnDarkMuted)
                }
            }

            Spacer(Modifier.height(16.dp))

            Text("✉️", fontSize = 60.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(20.dp))

            Text(
                text  = "رمز التحقق",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text  = "أدخل الرمز المُرسل إلى\n$phone",
                style = MaterialTheme.typography.bodyLarge,
                color = Purple300,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(36.dp))

            // OTP input
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = otp,
                    onValueChange = {
                        if (it.length <= 6) {
                            otp = it.replace(Regex("[^0-9]"), "")
                            showError = null
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("XXXXXX", color = OnDarkMuted.copy(alpha = 0.4f), textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(), letterSpacing = 10.sp)
                    },
                    textStyle = LocalTextStyle.current.copy(
                        textAlign = TextAlign.Center,
                        fontSize = 28.sp,
                        letterSpacing = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = Purple500,
                        unfocusedBorderColor = Purple700.copy(alpha = 0.4f),
                        cursorColor          = Purple400,
                        focusedTextColor     = Color.White,
                        unfocusedTextColor   = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    isError = showError != null
                )

                AnimatedVisibility(showError != null) {
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = RedAccent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(showError ?: "", color = RedAccent, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            PrimaryButton(
                text      = "تحقق",
                onClick   = { if (otp.length == 6) viewModel.verifyOtp(otp) },
                isLoading = verifyState is UiState.Loading,
                enabled   = otp.length == 6
            )

            Spacer(Modifier.height(20.dp))

            // Resend
            if (canResend) {
                TextButton(onClick = {
                    viewModel.sendOtp(phone)
                    countdown = 60
                    canResend = false
                    otp = ""
                }) {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = Purple400, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("إعادة إرسال الرمز", color = Purple400, fontWeight = FontWeight.Medium)
                }
            } else {
                Text(
                    text  = "إعادة الإرسال بعد $countdown ثانية",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnDarkMuted
                )
            }
        }

        if (verifyState is UiState.Loading) LoadingOverlay()
    }
}
