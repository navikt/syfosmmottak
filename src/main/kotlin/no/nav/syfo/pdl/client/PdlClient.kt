package no.nav.syfo.pdl.client

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import no.nav.syfo.application.sikkerlogg
import no.nav.syfo.pdl.client.model.GetPersonRequest
import no.nav.syfo.pdl.client.model.GetPersonResponse
import no.nav.syfo.pdl.client.model.GetPersonVariables

class PdlClient(
    private val httpClient: HttpClient,
    private val basePath: String,
    private val graphQlQuery: String,
) {
    private val temaHeader = "TEMA"
    private val tema = "SYM"

    suspend fun getIdenter(fnrs: List<String>, stsToken: String): GetPersonResponse {
        val getPersonRequest =
            GetPersonRequest(query = graphQlQuery, variables = GetPersonVariables(identer = fnrs))
        return getGraphQLResponse(getPersonRequest, stsToken)
    }

    private suspend inline fun <reified R> getGraphQLResponse(
        graphQlBody: Any,
        stsToken: String,
    ): R {
        val response = httpClient
            .post(basePath) {
                setBody(graphQlBody)
                header(HttpHeaders.Authorization, "Bearer $stsToken")
                header(temaHeader, tema)
                header(HttpHeaders.ContentType, "application/json")
            }
        sikkerlogg.info("PDL raw response: {}", response.bodyAsText())
        return response.body()
    }
}
