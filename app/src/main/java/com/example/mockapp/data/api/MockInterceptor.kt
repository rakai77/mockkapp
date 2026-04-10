package com.example.mockapp.data.api

import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

/**
 * MockInterceptor — meniru Postman Mock Server.
 *
 * Setiap entry di [mockRoutes] adalah pasangan (method + path) → response JSON.
 * Tambahkan/ubah entry di sini untuk konfigurasi request & response sesuai kebutuhan.
 *
 * Format key: "METHOD /path"
 * Contoh    : "POST /auth/login"
 */
class MockInterceptor : Interceptor {

    private val json = "application/json; charset=utf-8".toMediaType()

    // ─── 📌 MOCK ROUTES — tambahkan / ubah di sini ───────────────────────────
    private val mockRoutes: Map<String, MockResponse> = mapOf(

        /* ── Login ── */
        "POST /auth/login" to MockResponse(
            statusCode = 200,
            body = """
            {
              "success": true,
              "message": "Login berhasil",
              "token": "eyJhbGciOiJIUzI1NiJ9.mock_token_12345",
              "userId": "user_001"
            }
            """.trimIndent()
        ),

        /* ── Login gagal (contoh validasi 401) ── */
        "POST /auth/login/invalid" to MockResponse(
            statusCode = 401,
            body = """
            {
              "success": false,
              "message": "Email atau password salah"
            }
            """.trimIndent()
        ),

        /* ── Kirim OTP ── */
        "POST /auth/otp/send" to MockResponse(
            statusCode = 200,
            body = """
            {
              "success": true,
              "message": "OTP telah dikirim ke email Anda",
              "expiresInSeconds": 300
            }
            """.trimIndent()
        ),

        /* ── Verifikasi OTP ── */
        "POST /auth/otp/verify" to MockResponse(
            statusCode = 200,
            body = """
            {
              "success": true,
              "message": "OTP berhasil diverifikasi",
              "verified": true
            }
            """.trimIndent()
        ),

        /* ── OTP salah ── */
        "POST /auth/otp/verify/wrong" to MockResponse(
            statusCode = 400,
            body = """
            {
              "success": false,
              "message": "OTP tidak valid atau sudah kadaluarsa",
              "verified": false
            }
            """.trimIndent()
        )
    )
    // ─────────────────────────────────────────────────────────────────────────

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path    = "/${request.url.pathSegments.joinToString("/")}"
        val key     = "${request.method} $path"

        // Cari route yang cocok, fallback ke 404
        val mock = mockRoutes[key] ?: MockResponse(
            statusCode = 404,
            body = """{"success": false, "message": "Endpoint tidak ditemukan: $key"}"""
        )

        // Simulasi network delay
        Thread.sleep(600)

        return Response.Builder()
            .code(mock.statusCode)
            .message(if (mock.statusCode == 200) "OK" else "Error")
            .protocol(Protocol.HTTP_1_1)
            .request(request)
            .body(mock.body.toResponseBody(json))
            .addHeader("Content-Type", "application/json")
            .build()
    }

    data class MockResponse(
        val statusCode: Int,
        val body: String
    )
}
