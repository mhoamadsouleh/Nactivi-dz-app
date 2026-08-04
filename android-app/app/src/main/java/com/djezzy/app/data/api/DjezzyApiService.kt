package com.djezzy.app.data.api

import com.djezzy.app.data.models.*
import retrofit2.Response
import retrofit2.http.*

private const val BASE_URL_PATH = "mobile-api"

// ─── Auth Endpoints ───────────────────────────────────────────────────────────

interface DjezzyAuthService {

    @POST("$BASE_URL_PATH/oauth2/registration")
    suspend fun sendOtp(
        @Query("msisdn") msisdn: String,
        @Query("client_id") clientId: String = "87pIExRhxBb3_wGsA5eSEfyATloa",
        @Query("scope") scope: String = "smsotp",
        @Body body: OtpRequest = OtpRequest()
    ): Response<Any>

    @FormUrlEncoded
    @POST("$BASE_URL_PATH/oauth2/token")
    suspend fun verifyOtp(
        @Field("otp") otp: String,
        @Field("mobileNumber") mobileNumber: String,
        @Field("scope") scope: String = "djezzyAppV2",
        @Field("client_id") clientId: String = "87pIExRhxBb3_wGsA5eSEfyATloa",
        @Field("client_secret") clientSecret: String = "uf82p68Bgisp8Yg1Uz8Pf6_v1XYa",
        @Field("grant_type") grantType: String = "mobile"
    ): Response<TokenResponse>
}

// ─── Main API Endpoints ───────────────────────────────────────────────────────

interface DjezzyApiService {

    // Balance
    @GET("$BASE_URL_PATH/api/v1/subscribers/main-balance/{msisdn}")
    suspend fun getBalance(
        @Path("msisdn") msisdn: String,
        @Header("authorization") auth: String
    ): Response<BalanceResponse>

    // Connected products / active packages
    @GET("$BASE_URL_PATH/api/v1/subscribers/connected-products-balances/{msisdn}")
    suspend fun getConnectedProducts(
        @Path("msisdn") msisdn: String,
        @Header("authorization") auth: String
    ): Response<ProductsResponse>

    // Walk 2Go activation
    @POST("$BASE_URL_PATH/api/v1/services/walk/activate-reward/{msisdn}")
    suspend fun activateWalk2Go(
        @Path("msisdn") msisdn: String,
        @Header("authorization") auth: String,
        @Body body: ActivateWalkRequest = ActivateWalkRequest()
    ): Response<Any>

    // Shake offer activation
    @POST("$BASE_URL_PATH/api/v1/services/shake/activate-reward/{msisdn}")
    suspend fun activateShakeOffer(
        @Path("msisdn") msisdn: String,
        @Header("authorization") auth: String,
        @Body body: ShakeActivateRequest
    ): Response<Any>

    // Product offer activation
    @POST("$BASE_URL_PATH/api/v1/services/internet-speed/activate-product/{msisdn}")
    suspend fun activateProduct(
        @Path("msisdn") msisdn: String,
        @Header("authorization") auth: String,
        @Body body: ActivateProductRequest
    ): Response<Any>

    // MGM – send invitation
    @POST("$BASE_URL_PATH/api/v1/services/mgm/send-invitation/{sender}")
    suspend fun sendMgmInvitation(
        @Path("sender") sender: String,
        @Header("authorization") auth: String,
        @Body body: MgmInviteRequest
    ): Response<Any>

    // MGM – activate reward (OTP on receiver's phone, then token via oauth2/token, then this)
    @POST("$BASE_URL_PATH/api/v1/services/mgm/activate-reward/{sender}")
    suspend fun activateMgmReward(
        @Path("sender") sender: String,
        @Header("authorization") auth: String,
        @Body body: MgmActivateRequest = MgmActivateRequest()
    ): Response<Any>

    // Migration – list options
    @GET("$BASE_URL_PATH/api/v1/customer-care/migrations/{msisdn}")
    suspend fun getMigrationOptions(
        @Path("msisdn") msisdn: String,
        @Header("authorization") auth: String,
        @Query("application") application: String = "MOBILEAPP"
    ): Response<MigrationResponse>

    // Migration – execute
    @POST("$BASE_URL_PATH/api/v1/customer-care/migrates/{msisdn}")
    suspend fun executeMigration(
        @Path("msisdn") msisdn: String,
        @Header("authorization") auth: String,
        @Body body: MigrationRequest
    ): Response<Any>
}
