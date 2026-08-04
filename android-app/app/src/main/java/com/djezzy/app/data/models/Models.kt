package com.djezzy.app.data.models

import com.google.gson.annotations.SerializedName

// ─── Auth ───────────────────────────────────────────────────────────────────

data class OtpRequest(
    @SerializedName("consent-agreement")
    val consentAgreement: List<ConsentAgreement> = listOf(ConsentAgreement()),
    @SerializedName("is-consent")
    val isConsent: Boolean = true
)

data class ConsentAgreement(
    @SerializedName("marketing-notifications")
    val marketingNotifications: Boolean = false
)

data class TokenRequest(
    val otp: String,
    val mobileNumber: String,
    val scope: String = "djezzyAppV2",
    val client_id: String = "87pIExRhxBb3_wGsA5eSEfyATloa",
    val client_secret: String = "uf82p68Bgisp8Yg1Uz8Pf6_v1XYa",
    val grant_type: String = "mobile"
)

data class TokenResponse(
    @SerializedName("access_token")
    val accessToken: String = "",
    @SerializedName("token_type")
    val tokenType: String = "",
    @SerializedName("expires_in")
    val expiresIn: Long = 0
)

// ─── Balance & Products ──────────────────────────────────────────────────────

data class BalanceResponse(
    val data: BalanceData? = null
)

data class BalanceData(
    val mainBalance: String = "0",
    val customerInformations: CustomerInfo? = null
)

data class CustomerInfo(
    val subscriptionType: SubscriptionType? = null
)

data class SubscriptionType(
    val name: NameMultiLang? = null
)

data class NameMultiLang(
    val ar: String? = null,
    val fr: String? = null,
    val en: String? = null
)

data class ProductsResponse(
    val data: ProductsData? = null
)

data class ProductsData(
    val products: List<Product> = emptyList()
)

data class Product(
    val commercialName: NameMultiLang? = null,
    val expiryAt: String? = null,
    val balances: List<ProductBalance> = emptyList()
)

data class ProductBalance(
    val remaining: Double = 0.0,
    val usageUnit: String = "MB"
)

// ─── Offers ──────────────────────────────────────────────────────────────────

data class Offer(
    val label: String,
    val code: String,
    val type: String,    // "shake" | "activate-product"
    val name: String,
    val amount: String,
    val price: String,
    val emoji: String = "📦"
)

val PAID_OFFERS = listOf(
    Offer("عرض 70دج [4 جيقا] 24h",         "BTLINTSPEEDDAY2Go",          "shake",            "عرض 70دج 4Go",       "4GB",   "70",   "🔖"),
    Offer("عرض 100دج [2 جيقا] 24h",         "DOVINTSPEEDDAY1GoPRE",       "activate-product", "عرض 100دج 2Go",      "2GB",   "100",  "🎁"),
    Offer("عرض 300Mo بـ 30دج مدة 24h",      "DOVINTSPEEDDAY100MoPRE",     "activate-product", "عرض 30دج 300Mo",     "300MB", "30",   "📦"),
    Offer("عرض 600Mo بـ 50دج مدة 24h",      "DOVINTSPEEDDAY250MoPRE",     "activate-product", "عرض 50دج 600Mo",     "600MB", "50",   "📦"),
    Offer("عرض 4Go بـ 150دج مدة 7 أيام",    "DOVINTSPEEDWEEK2GoPRE",      "activate-product", "عرض 150دج 4Go",      "4GB",   "150",  "📶"),
    Offer("عرض 10Go بـ 300دج مدة 7 أيام",   "DOVINTSPEEDWEEK3GoPRE",      "activate-product", "عرض 300دج 10Go",     "10GB",  "300",  "📶"),
    Offer("عرض 10Go بـ 190دج مدة 72h",      "BTL4GBDAY",                  "shake",            "عرض 190دج 10Go",     "10GB",  "190",  "⚡"),
    Offer("عرض 3Go بـ 70دج مدة 3 أيام FB",  "1GBFB3DAY",                  "shake",            "عرض 70دج 3Go FB",    "3GB",   "70",   "📘"),
    Offer("عرض 12Go بـ 500دج مدة شهر",      "DOVINTSPEEDMONTH6GoPRE",     "activate-product", "عرض 500دج 12Go",     "12GB",  "500",  "🌙"),
    Offer("عرض 30Go بـ 1000دج مدة شهر",     "DOVINTSPEEDMONTH15GoPRE",    "activate-product", "عرض 1000دج 30Go",    "30GB",  "1000", "🌙"),
    Offer("عرض 60Go بـ 1500دج مدة شهر",     "DOVINTSPEEDMONTH30GoPRE",    "activate-product", "عرض 1500دج 60Go",    "60GB",  "1500", "🌙"),
    Offer("عرض 100Go بـ 2000دج مدة 30 يوم", "DOVINTSPEEDMONTH100GoPRE5G", "activate-product", "عرض 2000دج 100Go",   "100GB", "2000", "🔥"),
    Offer("عرض 200Go بـ 4000دج مدة 30 يوم", "DOVINTSPEEDMONTH220GoPRE5G", "activate-product", "عرض 4000دج 200Go",   "200GB", "4000", "👑"),
)

// ─── Activation ───────────────────────────────────────────────────────────────

data class ActivateWalkRequest(
    val packageCode: String = "GIFTWALKWIN2GO"
)

data class ShakeActivateRequest(
    val packageCode: String
)

data class ActivateProductRequest(
    val packageCode: String
)

data class ApiResponse(
    val message: Any? = null,
    val data: Any? = null
)

data class MessageMultiLang(
    val ar: String? = null,
    val fr: String? = null,
    val en: String? = null
)

// ─── MGM ──────────────────────────────────────────────────────────────────────

data class MgmInviteRequest(
    val msisdnReciever: Long
)

data class MgmActivateRequest(
    val packageCode: String = "MGMBONUS1Go"
)

// ─── Migration ────────────────────────────────────────────────────────────────

data class MigrationResponse(
    val data: MigrationData? = null
)

data class MigrationData(
    val migrations: List<MigrationOption> = emptyList()
)

data class MigrationOption(
    val id: Int = 0,
    val name: NameMultiLang? = null,
    val description: NameMultiLang? = null
)

data class MigrationRequest(
    val migrationConfigurationId: Int
)

// ─── Session Info ─────────────────────────────────────────────────────────────

data class UserSession(
    val phone: String,
    val msisdn: String,
    val accessToken: String,
    val savedAt: Long = System.currentTimeMillis()
)

// ─── UI State ─────────────────────────────────────────────────────────────────

sealed class UiState<out T> {
    object Idle : UiState<Nothing>()
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}

data class BalanceInfo(
    val phone: String,
    val balance: String,
    val subscriptionType: String?,
    val products: List<ProductInfo>
)

data class ProductInfo(
    val name: String,
    val remaining: String,
    val expiryAt: String?
)
