package no.nav.syfo.pdl.service

import net.logstash.logback.argument.StructuredArguments
import no.nav.syfo.client.AccessTokenClientV2
import no.nav.syfo.logger
import no.nav.syfo.pdl.client.PdlClient
import no.nav.syfo.pdl.model.PdlPerson
import no.nav.syfo.util.LoggingMeta

class PdlPersonService(
    private val pdlClient: PdlClient,
    private val accessTokenClientV2: AccessTokenClientV2,
    private val pdlScope: String,
) {

    suspend fun getIdenter(
        identer: List<String>,
        loggingMeta: LoggingMeta,
    ): Map<String, PdlPerson?> {
        val stsToken = accessTokenClientV2.getAccessTokenV2(pdlScope)
        val gyldigeIdenter = identer.filter { it.isNotBlank() }
        if (gyldigeIdenter.isEmpty()) {
            return emptyMap()
        }
        val pdlResponse = pdlClient.getIdenter(gyldigeIdenter, stsToken)

        if (pdlResponse.errors != null) {
            pdlResponse.errors.forEach {
                logger.error(
                    "PDL returnerte error {}, {}",
                    it,
                    StructuredArguments.fields(loggingMeta),
                )
            }
        }
        if (
            pdlResponse.data.hentIdenterBolk == null || pdlResponse.data.hentIdenterBolk.isEmpty()
        ) {
            logger.error("Fant ikke identer i PDL {}", StructuredArguments.fields(loggingMeta))
            throw IllegalStateException("Fant ingen identer i PDL, skal ikke kunne skje!")
        }

        pdlResponse.data.hentIdenterBolk.forEach {
            if (it.code != "ok") {
                logger.warn(
                    "Mottok feilkode ${it.code} fra PDL for en eller flere identer, {}",
                    StructuredArguments.fields(loggingMeta),
                )
            }
        }

        pdlResponse.data.hentIdenterBolk.forEach { identBolk ->
            val identer = identBolk.identer
        }

        return pdlResponse.data.hentIdenterBolk.associate { hentIdenterBolk ->
            hentIdenterBolk.ident to hentIdenterBolk.identer?.let { PdlPerson(it) }
        }
    }
}
