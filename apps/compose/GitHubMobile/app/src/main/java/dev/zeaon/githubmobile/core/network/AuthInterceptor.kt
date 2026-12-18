package dev.zeaon.githubmobile.core.network

import okhttp3.Interceptor
import okhttp3.Response

/**
 * Adds the GitHub API headers to every request:
 *
 * - `Accept: application/vnd.github+json` (unless the request already carries
 *   a more specific media type, e.g. code search's text-match type)
 * - `Authorization: Bearer <token>` when a token is configured
 */
class AuthInterceptor(private val token: String) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val builder = chain.request().newBuilder()
        if (chain.request().header(HEADER_ACCEPT) == null) {
            builder.header(HEADER_ACCEPT, GITHUB_JSON)
        }
        if (token.isNotEmpty()) {
            builder.header(HEADER_AUTHORIZATION, "Bearer $token")
        }
        return chain.proceed(builder.build())
    }

    companion object {
        const val HEADER_ACCEPT = "Accept"
        const val HEADER_AUTHORIZATION = "Authorization"
        const val GITHUB_JSON = "application/vnd.github+json"
    }
}