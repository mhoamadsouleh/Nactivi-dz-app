package com.djezzy.app.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.djezzy.app.ui.theme.*

// ─── Gradient Background ──────────────────────────────────────────────────────

@Composable
fun GradientBackground(content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Purple800.copy(alpha = 0.5f), DarkBg),
                    center = Offset(0f, 0f),
                    radius = 1000f
                )
            )
            .background(DarkBg.copy(alpha = 0.7f)),
        content = content
    )
}

// ─── Primary Button ───────────────────────────────────────────────────────────

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    icon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(54.dp)
            .fillMaxWidth(),
        enabled = enabled && !isLoading,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Purple500,
            contentColor   = Color.White
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color    = Color.White,
                strokeWidth = 2.5.dp
            )
        } else {
            if (icon != null) Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            if (icon != null) Spacer(Modifier.width(8.dp))
            Text(text, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

// ─── Section Header ───────────────────────────────────────────────────────────

@Composable
fun SectionHeader(title: String, subtitle: String? = null) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text  = title,
            style = MaterialTheme.typography.headlineMedium,
            color = OnDark,
            fontWeight = FontWeight.Bold
        )
        if (subtitle != null) {
            Spacer(Modifier.height(4.dp))
            Text(
                text  = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = OnDarkMuted
            )
        }
    }
}

// ─── Glass Card ───────────────────────────────────────────────────────────────

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val mod = if (onClick != null) modifier.clickable(onClick = onClick) else modifier
    Card(
        modifier = mod,
        shape    = RoundedCornerShape(20.dp),
        colors   = CardDefaults.cardColors(containerColor = DarkCard),
        border   = BorderStroke(1.dp, Purple700.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(18.dp), content = content)
    }
}

// ─── Status Banner ────────────────────────────────────────────────────────────

@Composable
fun StatusBanner(message: String, isSuccess: Boolean, onDismiss: () -> Unit) {
    val bg = if (isSuccess) GreenAccent.copy(alpha = 0.15f) else RedAccent.copy(alpha = 0.15f)
    val border = if (isSuccess) GreenAccent else RedAccent
    val icon   = if (isSuccess) Icons.Default.CheckCircle else Icons.Default.Error

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape    = RoundedCornerShape(14.dp),
        colors   = CardDefaults.cardColors(containerColor = bg),
        border   = BorderStroke(1.dp, border.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = border, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                text     = message,
                color    = OnDark,
                style    = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.Close, contentDescription = "إغلاق", tint = OnDarkMuted, modifier = Modifier.size(18.dp))
            }
        }
    }
}

// ─── Loading Overlay ──────────────────────────────────────────────────────────

@Composable
fun LoadingOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape  = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkCard)
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(color = Purple400, modifier = Modifier.size(44.dp), strokeWidth = 3.dp)
                Spacer(Modifier.height(14.dp))
                Text("جاري المعالجة...", color = OnDark, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

// ─── Offer Card ───────────────────────────────────────────────────────────────

@Composable
fun OfferCard(
    emoji: String,
    name: String,
    amount: String,
    price: String,
    duration: String = "",
    onActivate: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.15f, targetValue = 0.35f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(20.dp),
        colors   = CardDefaults.cardColors(containerColor = DarkElevated),
        border   = BorderStroke(1.dp, Purple500.copy(alpha = glowAlpha))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Emoji badge
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Purple800.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Text(emoji, fontSize = 24.sp)
            }
            Spacer(Modifier.width(14.dp))

            // Info
            Column(modifier = Modifier.weight(1f)) {
                Text(amount, style = MaterialTheme.typography.titleMedium, color = Purple300, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(2.dp))
                Text(name, style = MaterialTheme.typography.bodyMedium, color = OnDark)
                if (duration.isNotEmpty()) {
                    Spacer(Modifier.height(2.dp))
                    Text(duration, style = MaterialTheme.typography.labelSmall, color = OnDarkMuted)
                }
            }

            Spacer(Modifier.width(8.dp))

            // Price + Activate button
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$price دج", style = MaterialTheme.typography.titleMedium, color = Pink400, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                FilledTonalButton(
                    onClick = onActivate,
                    shape   = RoundedCornerShape(12.dp),
                    colors  = ButtonDefaults.filledTonalButtonColors(
                        containerColor = Purple700,
                        contentColor   = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Text("تفعيل", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ─── Balance Card ─────────────────────────────────────────────────────────────

@Composable
fun BalanceCard(balance: String, phone: String, subscriptionType: String?) {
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
                        colors = listOf(Purple800, Purple600.copy(alpha = 0.8f), Pink500.copy(alpha = 0.4f))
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
                    Text("رصيدي", style = MaterialTheme.typography.labelLarge, color = Purple200)
                    if (subscriptionType != null) {
                        Surface(
                            shape  = RoundedCornerShape(8.dp),
                            color  = Purple900.copy(alpha = 0.6f)
                        ) {
                            Text(
                                subscriptionType,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = Purple300
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text  = "$balance دج",
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text  = phone,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Purple200
                )
            }
        }
    }
}
