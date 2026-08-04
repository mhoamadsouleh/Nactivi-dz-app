package com.djezzy.app.ui.offers

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.djezzy.app.data.models.Offer
import com.djezzy.app.data.models.PAID_OFFERS
import com.djezzy.app.data.models.UiState
import com.djezzy.app.ui.components.*
import com.djezzy.app.ui.theme.*
import com.djezzy.app.viewmodel.HomeViewModel

private val DURATION_MAP = mapOf(
    "BTLINTSPEEDDAY2Go"          to "24 ساعة",
    "DOVINTSPEEDDAY1GoPRE"       to "24 ساعة",
    "DOVINTSPEEDDAY100MoPRE"     to "24 ساعة",
    "DOVINTSPEEDDAY250MoPRE"     to "24 ساعة",
    "DOVINTSPEEDWEEK2GoPRE"      to "7 أيام",
    "DOVINTSPEEDWEEK3GoPRE"      to "7 أيام",
    "BTL4GBDAY"                  to "72 ساعة",
    "1GBFB3DAY"                  to "3 أيام",
    "DOVINTSPEEDMONTH6GoPRE"     to "30 يوماً",
    "DOVINTSPEEDMONTH15GoPRE"    to "30 يوماً",
    "DOVINTSPEEDMONTH30GoPRE"    to "30 يوماً",
    "DOVINTSPEEDMONTH100GoPRE5G" to "30 يوماً",
    "DOVINTSPEEDMONTH220GoPRE5G" to "30 يوماً",
)

@Composable
fun OffersScreen(viewModel: HomeViewModel) {
    val offerState by viewModel.offerState.collectAsState()

    var selectedFilter  by remember { mutableStateOf("الكل") }
    var confirmOffer    by remember { mutableStateOf<Offer?>(null) }
    var banner          by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    val filters = listOf("الكل", "24h", "أسبوع", "شهر")

    val filteredOffers = when (selectedFilter) {
        "24h"   -> PAID_OFFERS.filter { DURATION_MAP[it.code]?.contains("24") == true || DURATION_MAP[it.code]?.contains("72") == true || DURATION_MAP[it.code]?.contains("3") == true }
        "أسبوع" -> PAID_OFFERS.filter { DURATION_MAP[it.code]?.contains("7") == true }
        "شهر"   -> PAID_OFFERS.filter { DURATION_MAP[it.code]?.contains("30") == true }
        else    -> PAID_OFFERS
    }

    LaunchedEffect(offerState) {
        when (val s = offerState) {
            is UiState.Success -> { banner = Pair(true, s.data); viewModel.resetOfferState() }
            is UiState.Error   -> { banner = Pair(false, s.message); viewModel.resetOfferState() }
            else -> {}
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            // Header
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp)) {
                    SectionHeader(title = "العروض المدفوعة", subtitle = "اختر العرض المناسب وفعّله مباشرة")
                    Spacer(Modifier.height(16.dp))

                    // Filter chips
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        filters.forEach { filter ->
                            FilterChip(
                                selected = selectedFilter == filter,
                                onClick  = { selectedFilter = filter },
                                label    = { Text(filter, fontSize = 13.sp) },
                                colors   = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Purple600,
                                    selectedLabelColor     = Color.White,
                                    containerColor         = DarkCard,
                                    labelColor             = OnDarkMuted
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled           = true,
                                    selected          = selectedFilter == filter,
                                    selectedBorderColor = Purple500.copy(alpha = 0.6f),
                                    borderColor       = Purple800.copy(alpha = 0.3f)
                                )
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }

            // Offers
            items(filteredOffers) { offer ->
                Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 5.dp)) {
                    OfferCard(
                        emoji    = offer.emoji,
                        name     = offer.name,
                        amount   = offer.amount,
                        price    = offer.price,
                        duration = DURATION_MAP[offer.code] ?: "",
                        onActivate = {
                            confirmOffer = offer
                        }
                    )
                }
            }
        }

        // Confirmation dialog
        confirmOffer?.let { offer ->
            AlertDialog(
                onDismissRequest = { confirmOffer = null },
                containerColor   = DarkCard,
                titleContentColor = Color.White,
                textContentColor  = OnDarkMuted,
                title = { Text("تأكيد التفعيل", fontWeight = FontWeight.Bold) },
                text  = {
                    Column {
                        Text("هل تريد تفعيل:")
                        Spacer(Modifier.height(10.dp))
                        Card(
                            shape  = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = DarkElevated)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(offer.emoji + "  " + offer.name, color = OnDark, fontWeight = FontWeight.SemiBold)
                                Text("الحجم: ${offer.amount}", color = Purple300, style = MaterialTheme.typography.bodyMedium)
                                Text("السعر: ${offer.price} دج", color = Pink400, style = MaterialTheme.typography.bodyMedium)
                                Text("المدة: ${DURATION_MAP[offer.code] ?: ""}", color = OnDarkMuted, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.activateOffer(offer)
                            confirmOffer = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Purple500)
                    ) {
                        Text("تفعيل الآن", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { confirmOffer = null }) {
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

        if (offerState is UiState.Loading) LoadingOverlay()
    }
}
