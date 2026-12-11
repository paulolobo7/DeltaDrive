package br.com.deltadrive;

import br.com.deltadrive.entity.AlocacaoPneuId;
import br.com.deltadrive.entity.PilotoEquipeId;
import br.com.deltadrive.repository.AlocacaoPneuRepository;
import br.com.deltadrive.repository.PilotoEquipeRepository;
import br.com.deltadrive.repository.VoltaCalculadaRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

// Requer a carga de demonstração do Compose e DATABASE_PASSWORD configurada.
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EnabledIfEnvironmentVariable(named = "DELTADRIVE_TEST_DB", matches = "true")
class MapeamentoPostgresTest {

    @Test
    @Transactional(readOnly = true)
    void consultaVoltaEVinculosDaPiloto(@Autowired VoltaCalculadaRepository voltas,
                                       @Autowired PilotoEquipeRepository vinculos,
                                       @Autowired AlocacaoPneuRepository alocacoes) {
        var volta = voltas.findById(1L).orElseThrow();
        assertThat(volta.getTempoVoltaMs()).isEqualTo(73300);
        assertThat(volta.getTempoVoltaMs())
                .isEqualTo(volta.getSetor1Ms() + volta.getSetor2Ms() + volta.getSetor3Ms());

        var stint = volta.getStint();
        var piloto = stint.getPiloto();
        var evento = stint.getSessao().getEvento();
        assertThat(piloto.getSigla()).isEqualTo("LIM");
        var vinculo = new PilotoEquipeId(piloto.getId(), stint.getCarro().getEquipe().getId(),
                evento.getTemporada());
        assertThat(vinculos.findById(vinculo).orElseThrow().getPapel()).isEqualTo("TITULAR");
        var chave = new AlocacaoPneuId(evento.getId(), piloto.getId(), stint.getComposto().getId());
        assertThat(alocacoes.findById(chave).orElseThrow().getComposto().getCodigo()).isEqualTo("C3");
    }

    @Test
    void disponibilizaSaudeESwagger(@Autowired TestRestTemplate http) {
        var health = http.getForObject("/actuator/health", JsonNode.class);
        assertThat(health.path("status").asText()).isEqualTo("UP");
        assertThat(http.getForObject("/swagger-ui.html", String.class)).contains("Swagger UI");
        var contrato = http.getForObject("/v3/api-docs", JsonNode.class);
        assertThat(contrato.has("openapi")).isTrue();
        assertThat(contrato.at("/paths/~1api~1v1~1pilotos/post/security/0/bearer").isArray()).isTrue();
    }
}
