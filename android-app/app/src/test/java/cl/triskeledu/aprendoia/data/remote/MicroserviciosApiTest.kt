package cl.triskeledu.aprendoia.data.remote

import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.HttpException
import retrofit2.converter.gson.GsonConverterFactory

class MicroserviciosApiTest {
    private val auth = "Bearer " + "a".repeat(64)
    private fun client(server: MockWebServer) = Retrofit.Builder().baseUrl(server.url("/"))
        .addConverterFactory(GsonConverterFactory.create()).build()

    @Test fun multipartAndConfirmation() = runTest {
        MockWebServer().use { server ->
            server.enqueue(MockResponse().setHeader("Content-Type", "application/json").setBody("""{"id":"test-id","pointId":1,"mime":"image/jpeg","createdAt":"2026-01-01","awarded":true,"deleted":false}"""))
            val api = client(server).create(SelfiesApi::class.java)
            val result = api.subir(auth, "1".toRequestBody("text/plain".toMediaType()), MultipartBody.Part.createFormData("photo", "selfie.jpg", byteArrayOf(1,2,3).toRequestBody("image/jpeg".toMediaType())))
            assertTrue(result.awarded)
            val request = server.takeRequest()
            assertEquals("/api/selfies", request.path)
            assertEquals(auth, request.getHeader("Authorization"))
            assertTrue(request.body.readUtf8().contains("name=\"photo\""))
        }
    }
    @Test fun errorsAreNotSuccess() = runTest {
        MockWebServer().use { server ->
            server.enqueue(MockResponse().setResponseCode(503))
            val api = client(server).create(ProgresoApi::class.java)
            try { api.progreso(auth); fail("Esperaba HTTP 503") }
            catch (e: HttpException) { assertEquals(503, e.code()) }
        }
    }
    @Test fun progressQrAccepts204() = runTest {
        MockWebServer().use { server ->
            server.enqueue(MockResponse().setResponseCode(204))
            client(server).create(ProgresoApi::class.java).qr(auth, EventoSolicitud(1,"demo-santiago-ia-01"))
            val req = server.takeRequest()
            assertEquals("/api/progreso/qr",req.path)
            assertTrue(req.body.readUtf8().contains("demo-santiago-ia-01"))
        }
    }
}
