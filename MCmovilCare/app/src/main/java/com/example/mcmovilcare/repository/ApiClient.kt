package com.example.mcmovilcare.repository

import android.content.Context
import com.example.mcmovilcare.BuildConfig
import com.example.mcmovilcare.model.AtencionDto
import com.example.mcmovilcare.model.AuthResponse
import com.example.mcmovilcare.model.DecisionDto
import com.example.mcmovilcare.model.DecisionRespuestaDto
import com.example.mcmovilcare.model.EquipoDto
import com.example.mcmovilcare.model.LoginRequest
import com.example.mcmovilcare.model.MensajeApiResponse
import com.example.mcmovilcare.model.PerfilUpdateRequest
import com.example.mcmovilcare.model.ProductoDto
import com.example.mcmovilcare.model.RecuperarPasswordRequest
import com.example.mcmovilcare.model.RegistroRequest
import com.example.mcmovilcare.model.RestablecerPasswordRequest
import com.example.mcmovilcare.model.SolicitudDto
import com.example.mcmovilcare.model.UsuarioDto
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

private val BASE_URL = BuildConfig.BACKEND_URL
private const val DUMMY_JSON_URL = "https://dummyjson.com/"

interface McmovilApi {

    @GET("equipos")
    suspend fun listarEquipos(): List<EquipoDto>

    @GET("equipos/{id}")
    suspend fun obtenerEquipo(@Path("id") id: Int): EquipoDto

    @POST("equipos")
    suspend fun crearEquipo(@Body equipo: EquipoDto): EquipoDto

    @PUT("equipos/{id}")
    suspend fun actualizarEquipo(@Path("id") id: Int, @Body equipo: EquipoDto): EquipoDto

    @retrofit2.http.DELETE("equipos/{id}")
    suspend fun eliminarEquipo(@Path("id") id: Int): retrofit2.Response<Unit>

    @GET("atenciones")
    suspend fun listarAtenciones(): List<AtencionDto>

    @GET("atenciones/{id}")
    suspend fun obtenerAtencion(@Path("id") id: Int): AtencionDto

    @POST("atenciones")
    suspend fun crearAtencion(@Body atencion: AtencionDto): AtencionDto

    @PUT("atenciones/{id}")
    suspend fun actualizarAtencion(@Path("id") id: Int, @Body atencion: AtencionDto): AtencionDto

    @retrofit2.http.DELETE("atenciones/{id}")
    suspend fun eliminarAtencion(@Path("id") id: Int): retrofit2.Response<Unit>

    @GET("solicitudes")
    suspend fun listarSolicitudes(): List<SolicitudDto>

    @GET("solicitudes/equipo/{equipoId}")
    suspend fun listarSolicitudesPorEquipo(@Path("equipoId") equipoId: Int): List<SolicitudDto>

    @POST("solicitudes")
    suspend fun crearSolicitud(@Body solicitud: SolicitudDto): SolicitudDto

    @PUT("solicitudes/{id}")
    suspend fun actualizarSolicitud(@Path("id") id: Int, @Body solicitud: SolicitudDto): SolicitudDto

    @retrofit2.http.DELETE("solicitudes/{id}")
    suspend fun eliminarSolicitud(@Path("id") id: Int): retrofit2.Response<Unit>

    @GET("atenciones/{id}/decision")
    suspend fun obtenerDecision(@Path("id") atencionId: Int): DecisionRespuestaDto

    @PUT("atenciones/{id}/decision")
    suspend fun guardarDecision(
        @Path("id") atencionId: Int,
        @Body decision: DecisionDto
    ): DecisionRespuestaDto
}

interface AuthApi {
    @POST("auth/register")
    suspend fun register(@Body request: RegistroRequest): AuthResponse

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("auth/logout")
    suspend fun logout(): MensajeApiResponse

    @POST("auth/recuperar")
    suspend fun recuperar(@Body request: RecuperarPasswordRequest): MensajeApiResponse

    @POST("auth/restablecer")
    suspend fun restablecer(@Body request: RestablecerPasswordRequest): MensajeApiResponse

    @GET("auth/perfil")
    suspend fun perfil(): UsuarioDto

    @PUT("auth/perfil")
    suspend fun actualizarPerfil(@Body request: PerfilUpdateRequest): UsuarioDto

    @GET("usuarios")
    suspend fun listarUsuarios(): List<UsuarioDto>

    @PUT("usuarios/{id}/rol")
    suspend fun cambiarRol(@Path("id") id: Long, @Body request: com.example.mcmovilcare.model.CambioRolRequest): UsuarioDto
}

interface DummyJsonApi {

    @GET("products/{id}")
    suspend fun obtenerProducto(@Path("id") id: Int): ProductoDto
}

object ApiClient {

    @Volatile
    var tokenProveedor: (() -> String?)? = null

    private val clienteBackend = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val requestBuilder = chain.request().newBuilder()
                .header("Ngrok-Skip-Browser-Warning", "1")
            val token = tokenProveedor?.invoke()
            if (!token.isNullOrBlank()) {
                requestBuilder.header("Authorization", "Bearer $token")
            }
            val response = chain.proceed(requestBuilder.build())
            if (response.code == 401 && !token.isNullOrBlank()) {
                SesionManager.notificarSesionExpirada()
            }
            response
        }
        .build()

    private val clientePublico = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private fun retrofits(baseUrl: String, client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val mcmovilApi: McmovilApi by lazy { retrofits(BASE_URL, clienteBackend).create(McmovilApi::class.java) }
    val authApi: AuthApi by lazy { retrofits(BASE_URL, clienteBackend).create(AuthApi::class.java) }
    val dummyJsonApi: DummyJsonApi by lazy { retrofits(DUMMY_JSON_URL, clientePublico).create(DummyJsonApi::class.java) }
}
