package com.example.inventariomovilti.remote

import com.google.gson.annotations.SerializedName
import com.example.inventariomovilti.BuildConfig
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

data class LoginRequest(val email: String, val password: String)
data class SessionResponse(@SerializedName("access_token") val accessToken: String?, val user: AuthUser?)
data class AuthUser(val id: String)
data class Perfil(val id: String, val nombre: String, val rol: String)
data class ProductoApi(
    val id: Long = 0,
    val nombre: String,
    val categoria: String,
    val stock: Int,
    @SerializedName(
        value = "stockMinimo",
        alternate = ["stock_minimo"]
    )
    val stockMinimo: Int
)
data class MovimientoApi(
    val id: Long = 0,
    val producto_id: Long,
    val usuario_id: String,
    val tipo: String,
    val cantidad: Int,
    val created_at: String? = null
)
data class MovimientoRequest(val producto_id: Long, val tipo: String, val cantidad: Int)
data class PostExterno(val id: Int, val title: String, val body: String)

interface SupabaseApi {
    @Headers("Content-Type: application/json")
    @POST("auth/v1/token?grant_type=password")
    suspend fun login(@Header("apikey") key: String, @Body body: LoginRequest): SessionResponse

    @GET("rest/v1/perfiles")
    suspend fun perfil(
        @Header("apikey") key: String, @Header("Authorization") bearer: String,
        @Query("select") select: String = "id,nombre,rol",
        @Query("limit") limit: Int = 1
    ): List<Perfil>
}

interface BackendApi {
    @GET("api/productos") suspend fun productos(@Header("Authorization") bearer: String): List<ProductoApi>
    @POST("api/productos") suspend fun crear(@Header("Authorization") bearer: String, @Body producto: ProductoApi): ProductoApi
    @PATCH("api/productos/{id}") suspend fun editar(@Header("Authorization") bearer: String, @Path("id") id: Long, @Body producto: ProductoApi): ProductoApi
    @DELETE("api/productos/{id}") suspend fun eliminar(@Header("Authorization") bearer: String, @Path("id") id: Long): Response<Unit>
    @GET("api/movimientos") suspend fun movimientos(@Header("Authorization") bearer: String): List<MovimientoApi>
    @POST("api/movimientos") suspend fun movimiento(@Header("Authorization") bearer: String, @Body movimiento: MovimientoRequest): Response<Unit>
}

interface ExternaApi {
    @GET("posts") suspend fun posts(@Query("_limit") limit: Int = 5): List<PostExterno>
}

object ApiFactory {
    private fun retrofit(url: String) = Retrofit.Builder()
        .baseUrl(url.trimEnd('/') + "/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    fun auth(): SupabaseApi = retrofit(BuildConfig.SUPABASE_URL.ifBlank { "https://example.supabase.co/" }).create(SupabaseApi::class.java)
    fun backend(): BackendApi = retrofit(BuildConfig.BACKEND_URL).create(BackendApi::class.java)
    fun externa(): ExternaApi = retrofit("https://jsonplaceholder.typicode.com/").create(ExternaApi::class.java)
}
