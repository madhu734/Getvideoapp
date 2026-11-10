package com.example.network

import com.example.model.AnalyzeRequest
import com.example.model.AnalyzeResponse
import com.example.model.JobStatusResponse
import com.example.model.PrepareRequest
import com.example.model.PrepareResponse
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import org.json.JSONObject
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApunApiService {
  @POST("api/analyze")
  suspend fun analyze(@Body request: AnalyzeRequest): Response<AnalyzeResponse>

  @POST("api/prepare")
  suspend fun prepare(@Body request: PrepareRequest): Response<PrepareResponse>

  @GET("api/status/{jobId}")
  suspend fun getStatus(@Path("jobId") jobId: String): Response<JobStatusResponse>
}

class ApiHttpException(
  val code: Int,
  override val message: String,
) : Exception(message)

object ApiClient {
  const val BASE_URL = "https://download.tmadhu.me"

  val moshi: Moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()

  // Minimum 90-second timeout as strictly required for /api/analyze
  private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
    .connectTimeout(30, TimeUnit.SECONDS)
    .readTimeout(95, TimeUnit.SECONDS)
    .writeTimeout(95, TimeUnit.SECONDS)
    .callTimeout(100, TimeUnit.SECONDS)
    .retryOnConnectionFailure(true)
    .build()

  val service: ApunApiService by lazy {
    Retrofit.Builder()
      .baseUrl("$BASE_URL/")
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(ApunApiService::class.java)
  }

  fun buildFileDownloadUrl(jobId: String): String {
    return "$BASE_URL/api/file/${ jobId.trim() }"
  }

  /**
   * Parses non-200 HTTP responses (e.g., 400, 403, 404, 422, 504) and extracts
   * the human-readable `detail` field from the JSON body.
   */
  fun extractErrorMessage(response: Response<*>): String {
    val rawError = try {
      response.errorBody()?.string()
    } catch (_: Exception) {
      null
    }
    if (!rawError.isNullOrBlank()) {
      try {
        val json = JSONObject(rawError)
        if (json.has("detail")) {
          val detail = json.opt("detail")
          if (detail is String && detail.isNotBlank()) {
            return detail
          }
          val detailArray = json.optJSONArray("detail")
          if (detailArray != null && detailArray.length() > 0) {
            val firstObj = detailArray.optJSONObject(0)
            val msg = firstObj?.optString("msg")
            if (!msg.isNullOrBlank()) return msg
          }
        }
      } catch (_: Exception) {
        // Fallback if body is not valid JSON
      }
    }
    return "Something went wrong (HTTP ${response.code()}). Please try again."
  }

  fun mapThrowableToUserMessage(throwable: Throwable): String {
    return when (throwable) {
      is ApiHttpException -> throwable.message
      is IOException -> "Cannot reach the server. Check your connection and try again."
      else -> throwable.message?.takeIf { it.isNotBlank() } ?: "Something went wrong. Please try again."
    }
  }
}
