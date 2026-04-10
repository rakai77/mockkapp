package com.example.mockapp.data.api

object NetworkConfig {
    /**
     * Ganti BASE_URL dengan URL mock server Postman Anda jika ingin menggunakan
     * mock server eksternal. Untuk saat ini menggunakan MockInterceptor lokal.
     *
     * Contoh Postman Mock URL:
     * const val BASE_URL = "https://xxxxxx.mock.pstmn.io/"
     */
    const val BASE_URL = "http://localhost:8080/"

    // Aktifkan mock lokal (true) atau gunakan server nyata (false)
    const val USE_MOCK = true
}
