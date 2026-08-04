package com.djezzy.app.ui.mgm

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.djezzy.app.data.models.UiState
import com.djezzy.app.ui.components.*
import com.djezzy.app.ui.theme.*
import com.djezzy.app.viewmodel.HomeViewModel

@Composable
fun MgmScreen(viewModel: HomeViewModel) {
    val mgmState by viewModel.mgmState.collectAsState()

    var receiverPhone by remember { mutableStateOf("") }
    var banner        by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var phoneError    by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(mgmState) {
        when (val s = mgmState) {
            is UiState.Success -> { banner = Pair(true, s.data); viewModel.resetMgmState() }
            is UiState.Error   -> { banner = Pair(false, s.message); viewModel.resetMgmState() }
            else -> {}
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            SectionHeader(
                title    = "دعوة صديق",
                subtitle = "ادعُ صديقاً واحصل على 1GB مجاناً!"
            )

            Spacer(Modifier.height(20.dp))

            // How it works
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
                                colors = listOf(Color(0xFF1E1B4B), Color(0xFF312E81).copy(alpha = 0.7f))
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Text("كيف يعمل؟", color = Purple300, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(14.dp))
                        listOf(
                            Triple("1", "أرسل دعوة", "أدخل رقم صديقك أدناه"),
                            Triple("2", "صديقك يقبل", "يُفعِّل الرقم في شبكة جيزي"),
                            Triple("3", "تفعيل المكافأة", "اضغط تفعيل المكافأة للحصول على 1GB"),
                        ).forEach { (num, title, desc) ->
                            Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(vertical = 4.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Purple600),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(num, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                                    Text(desc, color = Purple300, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // Invite form
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("رقم صديقك", style = MaterialTheme.typography.labelLarge, color = OnDarkMuted)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = receiverPhone,
                    onValueChange = {
                        receiverPhone = it.replace(Regex("[^0-9]"), "")
                        phoneError = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("07XXXXXXXX", color = OnDarkMuted.copy(0.4f)) },
                    leadingIcon = {
                        Icon(Icons.Default.PersonAdd, contentDescription = null, tint = Purple400)
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = Purple500,
                        unfocusedBorderColor = Purple700.copy(alpha = 0.4f),
                        focusedTextColor     = Color.White,
                        unfocusedTextColor   = Color.White,
                        cursorColor          = Purple400
                    ),
                    shape   = RoundedCornerShape(14.dp),
                    isError = phoneError != null
                )
                if (phoneError != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(phoneError!!, color = RedAccent, style = MaterialTheme.typography.bodyMedium)
                }
                Spacer(Modifier.height(14.dp))
                PrimaryButton(
                    text      = "إرسال الدعوة",
                    onClick   = {
                        val cleaned = receiverPhone.replace(Regex("[^0-9]"), "")
                        if (!cleaned.matches(Regex("^07[0-9]{8}$"))) {
                            phoneError = "رقم غير صحيح، يجب أن يبدأ بـ 07"
                        } else {
                            viewModel.sendMgmInvite(cleaned)
                        }
                    },
                    isLoading = mgmState is UiState.Loading,
                    enabled   = receiverPhone.length >= 10,
                    icon      = Icons.Default.Send
                )
            }

            Spacer(Modifier.height(16.dp))

            // Activate reward
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("تفعيل المكافأة", color = OnDark, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text("بعد قبول صديقك للدعوة، فعّل 1GB مجاناً", color = OnDarkMuted, style = MaterialTheme.typography.bodyMedium)
                    }
                    Spacer(Modifier.width(12.dp))
                    FilledTonalButton(
                        onClick = { viewModel.activateMgmReward() },
                        shape   = RoundedCornerShape(14.dp),
                        colors  = ButtonDefaults.filledTonalButtonColors(
                            containerColor = GreenAccent.copy(alpha = 0.2f),
                            contentColor   = GreenAccent
                        ),
                        enabled = mgmState !is UiState.Loading
                    ) {
                        Text("🎁 تفعيل", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Limits info
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape    = RoundedCornerShape(14.dp),
                colors   = CardDefaults.cardColors(containerColor = AmberAccent.copy(alpha = 0.08f)),
                border   = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.3f))
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "يمكنك دعوة 5 أصدقاء كحد أقصى. تأكد أن صديقك مشترك في شبكة جيزي.",
                        color = AmberAccent.copy(alpha = 0.9f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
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

        if (mgmState is UiState.Loading) LoadingOverlay()
    }
}
