package com.djezzy.app.data.repository

import com.djezzy.app.data.api.ApiClient
import com.djezzy.app.data.models.*
import kotlinx.coroutines.delay

class DjezzyRepository {

    private val auth = ApiClient.authService
    private val api  = ApiClient.apiService

    // ─── OTP ──────────────────────────────────────────────────────────────────

    suspend fun sendOtp(phone: String): Result<Unit> {
        val msisdn = phoneToMsisdn(phone)
        return retry {
            val r = auth.sendOtp(msisdn = msisdn)
            if (r.isSuccessful || r.code() == 200 || r.code() == 201) Result.success(Unit)
            else Result.failure(Exception("فشل إرسال الرمز (${r.code()})"))
        }
    }

    suspend fun verifyOtp(phone: String, otp: String): Result<TokenResponse> {
        val msisdn = phoneToMsisdn(phone)
        return retry {
            val r = auth.verifyOtp(otp = otp, mobileNumber = msisdn)
            if (r.isSuccessful && r.body() != null) Result.success(r.body()!!)
            else Result.failure(Exception(if (r.code() == 400) "رمز التحقق غير صحيح" else "فشل التحقق (${r.code()})"))
        }
    }

    // ─── Balance ──────────────────────────────────────────────────────────────

    suspend fun getBalanceInfo(msisdn: String, token: String): Result<BalanceInfo> {
        return try {
            val authHeader = "Bearer $token"
            val balanceR = api.getBalance(msisdn, authHeader)
            if (!balanceR.isSuccessful) {
                if (balanceR.code() == 401) return Result.failure(Exception("TOKEN_EXPIRED"))
                return Result.failure(Exception("فشل جلب الرصيد (${balanceR.code()})"))
            }
            val balData = balanceR.body()?.data
            val balance = balData?.mainBalance ?: "0"
            val subType = balData?.customerInformations?.subscriptionType?.name?.let {
                it.ar ?: it.fr ?: it.en
            }

            val productsR = api.getConnectedProducts(msisdn, authHeader)
            val products = if (productsR.isSuccessful) {
                productsR.body()?.data?.products?.map { p ->
                    val name = p.commercialName?.ar ?: p.commercialName?.fr ?: "باقة"
                    val balStr = p.balances.firstOrNull()?.let { b ->
                        if (b.usageUnit == "MB" && b.remaining > 1024)
                            "%.2f GB".format(b.remaining / 1024)
                        else "${b.remaining.toLong()} ${b.usageUnit}"
                    } ?: ""
                    ProductInfo(name = name, remaining = balStr, expiryAt = p.expiryAt)
                } ?: emptyList()
            } else emptyList()

            Result.success(BalanceInfo(
                phone            = msisdnToPhone(msisdn),
                balance          = balance,
                subscriptionType = subType,
                products         = products
            ))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ─── Walk 2Go ─────────────────────────────────────────────────────────────

    suspend fun activateWalk2Go(msisdn: String, token: String): Result<String> {
        return try {
            val r = api.activateWalk2Go(msisdn, "Bearer $token")
            when {
                r.code() == 401 -> Result.failure(Exception("TOKEN_EXPIRED"))
                r.code() in listOf(200, 201, 202) ->
                    Result.success("✅ تم تفعيل 2Go أسبوعية بنجاح! 🎉")
                r.code() == 403 ->
                    Result.success(buildServerMessage(r.errorBody()?.string(), "عرض Walk 2Go غير متاح"))
                else ->
                    Result.success(buildServerMessage(r.errorBody()?.string(), "كود: ${r.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ─── Paid Offers ─────────────────────────────────────────────────────────

    suspend fun activatePaidOffer(msisdn: String, token: String, offer: Offer): Result<String> {
        return try {
            val auth = "Bearer $token"
            val r = if (offer.type == "shake") {
                api.activateShakeOffer(msisdn, auth, ShakeActivateRequest(offer.code))
            } else {
                api.activateProduct(msisdn, auth, ActivateProductRequest(offer.code))
            }
            when {
                r.code() == 401 -> Result.failure(Exception("TOKEN_EXPIRED"))
                r.code() in listOf(200, 201, 202) ->
                    Result.success("✅ تم تفعيل ${offer.name} بنجاح! 🎉\n⏳ الانتظار 12 دقيقة قبل إعادة التفعيل")
                else ->
                    Result.success(buildServerMessage(r.errorBody()?.string(), "فشل التفعيل (${r.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ─── MGM ──────────────────────────────────────────────────────────────────

    suspend fun sendMgmInvitation(senderMsisdn: String, token: String, receiverPhone: String): Result<String> {
        return try {
            val receiverMsisdn = phoneToMsisdn(receiverPhone).toLong()
            val r = api.sendMgmInvitation(
                sender = senderMsisdn,
                auth   = "Bearer $token",
                body   = MgmInviteRequest(receiverMsisdn)
            )
            when {
                r.code() == 401 -> Result.failure(Exception("TOKEN_EXPIRED"))
                r.code() in listOf(200, 201) ->
                    Result.success("✅ تم إرسال الدعوة إلى $receiverPhone بنجاح!")
                r.code() == 400 ->
                    Result.success(buildServerMessage(r.errorBody()?.string(), "وصلت الحد الأقصى للدعوات (5)"))
                else ->
                    Result.success("❌ هذا الرقم تم دعوته من قبل (${r.code()})")
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun activateMgmReward(senderMsisdn: String, token: String): Result<String> {
        return try {
            val r = api.activateMgmReward(senderMsisdn, "Bearer $token")
            when {
                r.code() == 401 -> Result.failure(Exception("TOKEN_EXPIRED"))
                r.code() in listOf(200, 201) ->
                    Result.success("✅ تم تفعيل 1GB مجاناً على حسابك! 🎉")
                else ->
                    Result.success(buildServerMessage(r.errorBody()?.string(), "فشل تفعيل المكافأة (${r.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ─── MGM Receiver OTP (get token for receiver) ────────────────────────────

    suspend fun sendMgmReceiverOtp(receiverPhone: String): Result<Unit> = sendOtp(receiverPhone)

    suspend fun verifyMgmReceiverOtp(receiverPhone: String, otp: String): Result<String> {
        val msisdn = phoneToMsisdn(receiverPhone)
        return retry {
            val r = auth.verifyOtp(otp = otp, mobileNumber = msisdn)
            if (r.isSuccessful && r.body() != null) Result.success(r.body()!!.accessToken)
            else Result.failure(Exception(if (r.code() == 400) "رمز التحقق غير صحيح" else "فشل التحقق (${r.code()})"))
        }
    }

    // ─── Migration ────────────────────────────────────────────────────────────

    suspend fun getMigrationOptions(msisdn: String, token: String): Result<List<MigrationOption>> {
        return try {
            val r = api.getMigrationOptions(msisdn, "Bearer $token")
            when {
                r.code() == 401 -> Result.failure(Exception("TOKEN_EXPIRED"))
                r.isSuccessful  -> Result.success(r.body()?.data?.migrations ?: emptyList())
                else            -> Result.failure(Exception("فشل جلب خيارات التحويل (${r.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun executeMigration(msisdn: String, token: String, migrationId: Int): Result<String> {
        return try {
            val r = api.executeMigration(msisdn, "Bearer $token", MigrationRequest(migrationId))
            when {
                r.code() == 401 -> Result.failure(Exception("TOKEN_EXPIRED"))
                r.code() in listOf(200, 201) ->
                    Result.success("✅ تم تحويل نوع الشريحة بنجاح! 🎉")
                else ->
                    Result.success(buildServerMessage(r.errorBody()?.string(), "فشل التحويل (${r.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    fun phoneToMsisdn(phone: String): String {
        val cleaned = phone.replace(Regex("[^0-9]"), "")
        return if (cleaned.startsWith("0")) "213${cleaned.substring(1)}" else cleaned
    }

    fun msisdnToPhone(msisdn: String): String =
        if (msisdn.startsWith("213")) "0${msisdn.substring(3)}" else msisdn

    private fun buildServerMessage(body: String?, fallback: String): String {
        if (body == null) return "❌ $fallback"
        return try {
            val json = com.google.gson.JsonParser.parseString(body).asJsonObject
            val msg  = json.getAsJsonObject("message")
            val ar   = msg?.get("ar")?.asString
            val fr   = msg?.get("fr")?.asString
            "⚠️ ${ar ?: fr ?: fallback}"
        } catch (_: Exception) {
            "❌ $fallback"
        }
    }

    private suspend fun <T> retry(times: Int = 3, block: suspend () -> Result<T>): Result<T> {
        repeat(times) { attempt ->
            val result = runCatching { block() }.getOrNull()
            if (result?.isSuccess == true) return result
            if (attempt < times - 1) delay(300L)
        }
        return block()
    }
}
