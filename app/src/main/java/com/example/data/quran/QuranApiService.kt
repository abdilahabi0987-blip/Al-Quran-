package com.example.data.quran

import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class SurahListResponse(
    val code: Int,
    val message: String,
    val data: List<SurahDto>
)

@JsonClass(generateAdapter = true)
data class SurahDetailResponse(
    val code: Int,
    val message: String,
    val data: SurahDetailDto
)

@JsonClass(generateAdapter = true)
data class SurahDto(
    val nomor: Int,
    val nama: String,
    val namaLatin: String,
    val jumlahAyat: Int,
    val tempatTurun: String,
    val arti: String,
    val deskripsi: String? = null,
    val audioFull: Map<String, String>? = null
)

@JsonClass(generateAdapter = true)
data class SurahDetailDto(
    val nomor: Int,
    val nama: String,
    val namaLatin: String,
    val jumlahAyat: Int,
    val tempatTurun: String,
    val arti: String,
    val deskripsi: String? = null,
    val audioFull: Map<String, String>? = null,
    val ayat: List<AyahDto>
)

@JsonClass(generateAdapter = true)
data class AyahDto(
    val nomorAyat: Int,
    val teksArab: String,
    val teksLatin: String,
    val teksIndonesia: String,
    val audio: Map<String, String>? = null
)

interface QuranApiService {
    @GET("api/v2/surat")
    suspend fun getAllSurahs(): SurahListResponse

    @GET("api/v2/surat/{nomor}")
    suspend fun getSurahDetail(@Path("nomor") nomor: Int): SurahDetailResponse

    companion object {
        private const val BASE_URL = "https://equran.id/"

        fun create(): QuranApiService {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
            val client = OkHttpClient.Builder()
                .addInterceptor(logging)
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create())
                .build()
                .create(QuranApiService::class.java)
        }
    }
}
