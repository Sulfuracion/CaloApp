package com.controlcal.app.data.off

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException

interface OffClient {
    suspend fun getProductByBarcode(barcode: String): OffSearchResult
    suspend fun searchProductsByName(query: String): OffSearchByNameResult
}

@Singleton
class OffClientImpl(
    private val okHttpClient: OkHttpClient,
    private val mapper: OffMapper,
    private val rateLimiter: OffRateLimiter = OffRateLimiter(),
    private val baseUrl: String = DEFAULT_BASE_URL,
    private val searchBaseUrl: String = DEFAULT_SEARCH_BASE_URL,
    private val userAgent: String = DEFAULT_USER_AGENT,
) : OffClient {

    @Inject
    constructor(
        okHttpClient: OkHttpClient,
        mapper: OffMapper,
        rateLimiter: OffRateLimiter,
    ) : this(okHttpClient, mapper, rateLimiter, DEFAULT_BASE_URL, DEFAULT_SEARCH_BASE_URL, DEFAULT_USER_AGENT)

    companion object {
        const val DEFAULT_BASE_URL = "https://world.openfoodfacts.org/api/v2/product"
        const val DEFAULT_SEARCH_BASE_URL = "https://world.openfoodfacts.org/cgi/search.pl"
        const val DEFAULT_USER_AGENT = "ControlCal/1.0 (cambiar@gmail.com)"
        private const val FIELDS = "product_name,brands,quantity,serving_size,nutriments"
        private const val SEARCH_FIELDS = "code,product_name,brands,nutriments,quantity,serving_size"
        private val BARCODE_REGEX = Regex("^[0-9]{8,14}$")
        private const val MAX_BODY_BYTES = 1_000_000L
    }

    init {
        require(baseUrl.startsWith("https://") && searchBaseUrl.startsWith("https://")) {
            "Open Food Facts client only permits secure HTTPS connections."
        }
    }

    override suspend fun getProductByBarcode(barcode: String): OffSearchResult = withContext(Dispatchers.IO) {
        val trimmedBarcode = barcode.trim()
        if (!BARCODE_REGEX.matches(trimmedBarcode)) {
            return@withContext OffSearchResult.NotFound
        }

        val url = baseUrl.toHttpUrl().newBuilder()
            .addPathSegment("$trimmedBarcode.json")
            .addQueryParameter("fields", FIELDS)
            .build()
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", userAgent)
            .get()
            .build()

        try {
            okHttpClient.newCall(request).execute().use { response ->
                when (response.code) {
                    200 -> {
                        val bytes = response.peekBody(MAX_BODY_BYTES + 1).bytes()
                        when {
                            bytes.isEmpty() -> OffSearchResult.NotFound
                            bytes.size > MAX_BODY_BYTES -> OffSearchResult.Error("Respuesta demasiado grande")
                            else -> mapper.parseResponse(trimmedBarcode, bytes.toString(Charsets.UTF_8))
                        }
                    }
                    404 -> OffSearchResult.NotFound
                    else -> OffSearchResult.Error("Error HTTP ${response.code}")
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: UnknownHostException) {
            OffSearchResult.Offline
        } catch (e: ConnectException) {
            OffSearchResult.Offline
        } catch (e: NoRouteToHostException) {
            OffSearchResult.Offline
        } catch (e: SocketTimeoutException) {
            OffSearchResult.Error("Tiempo de espera agotado (5 s)", e)
        } catch (e: IOException) {
            OffSearchResult.Error("Error de comunicación con Open Food Facts", e)
        } catch (e: Exception) {
            OffSearchResult.Error("Error inesperado", e)
        }
    }

    override suspend fun searchProductsByName(query: String): OffSearchByNameResult = withContext(Dispatchers.IO) {
        val trimmedQuery = query.trim()
        if (trimmedQuery.isEmpty()) {
            return@withContext OffSearchByNameResult.Empty
        }

        when (val limitResult = rateLimiter.tryAcquire()) {
            is RateLimitResult.Allowed -> Unit
            is RateLimitResult.Limited -> {
                return@withContext OffSearchByNameResult.RateLimited(limitResult.secondsRemaining)
            }
        }

        val url = searchBaseUrl.toHttpUrl().newBuilder()
            .addQueryParameter("search_terms", trimmedQuery)
            .addQueryParameter("search_simple", "1")
            .addQueryParameter("action", "process")
            .addQueryParameter("json", "1")
            .addQueryParameter("page_size", "20")
            .addQueryParameter("page", "1")
            .addQueryParameter("fields", SEARCH_FIELDS)
            .addQueryParameter("tagtype_0", "countries")
            .addQueryParameter("tag_contains_0", "contains")
            .addQueryParameter("tag_0", "spain")
            .build()
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", userAgent)
            .get()
            .build()

        try {
            okHttpClient.newCall(request).execute().use { response ->
                when (response.code) {
                    200 -> {
                        val bytes = response.peekBody(MAX_BODY_BYTES + 1).bytes()
                        when {
                            bytes.isEmpty() -> OffSearchByNameResult.Empty
                            bytes.size > MAX_BODY_BYTES -> OffSearchByNameResult.Error("Respuesta demasiado grande")
                            else -> mapper.parseSearchResponse(bytes.toString(Charsets.UTF_8))
                        }
                    }
                    404 -> OffSearchByNameResult.Empty
                    else -> OffSearchByNameResult.Error("Error HTTP ${response.code}")
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: UnknownHostException) {
            OffSearchByNameResult.Offline
        } catch (e: ConnectException) {
            OffSearchByNameResult.Offline
        } catch (e: NoRouteToHostException) {
            OffSearchByNameResult.Offline
        } catch (e: SocketTimeoutException) {
            OffSearchByNameResult.Error("Tiempo de espera agotado (5 s)", e)
        } catch (e: IOException) {
            OffSearchByNameResult.Error("Error de comunicación con Open Food Facts", e)
        } catch (e: Exception) {
            OffSearchByNameResult.Error("Error inesperado", e)
        }
    }
}
