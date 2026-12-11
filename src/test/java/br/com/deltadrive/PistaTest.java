package br.com.deltadrive;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
@WithMockUser(roles = "ENGENHEIRO")
@EnabledIfEnvironmentVariable(named = "DELTADRIVE_TEST_DB", matches = "true")
class PistaTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    @Test
    @WithMockUser(roles = "ANALISTA")
    void comparaTemposSemVoltasDeBoxes() throws Exception {
        mvc.perform(get("/api/v1/analises/degradacao?sessaoId=1&piloto=LIM"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].degradacaoMsPorVolta").value(60.0))
                .andExpect(jsonPath("$[1].degradacaoMsPorVolta").value(nullValue()))
                .andExpect(jsonPath("$[1].voltasValidas").value(0));
        mvc.perform(get("/api/v1/analises/stints/1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.voltasValidas").value(3))
                .andExpect(jsonPath("$.tempoMedioMs").value(73360.0))
                .andExpect(jsonPath("$.melhorVoltaMs").value(73300))
                .andExpect(jsonPath("$.desvioPadraoMs").value(closeTo(Math.sqrt(2400), 0.001)));
        mvc.perform(get("/api/v1/analises/delta?sessaoId=1&a=LIM&b=MEL"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.deltaSetor1Ms").value(-100))
                .andExpect(jsonPath("$.deltaSetor2Ms").value(-10))
                .andExpect(jsonPath("$.deltaSetor3Ms").value(20))
                .andExpect(jsonPath("$.deltaTotalMs").value(-90));
    }

    @Test
    void filtraVoltasEConsultaAlocacoes() throws Exception {
        mvc.perform(get("/api/v1/sessoes/1/voltas?piloto=LIM&composto=C3&valida=true&size=2&page=1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(4))
                .andExpect(jsonPath("$.conteudo[0].numeroVolta").value(3));
        mvc.perform(get("/api/v1/sessoes/1/stints")).andExpect(jsonPath("$.total").value(3));
        mvc.perform(get("/api/v1/eventos/1/alocacoes?piloto=LIM")).andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2)).andExpect(jsonPath("$.conteudo[1].jogosDisponiveis").value(0));
    }

    @Test
    void abreStintERegistraVolta() throws Exception {
        var criado = mvc.perform(post("/api/v1/stints").contentType(APPLICATION_JSON).content("""
                {"sessaoId":1,"pilotoId":2,"carroId":2,"compostoId":2,"numeroStint":2}
                """)).andExpect(status().isCreated()).andReturn().getResponse();
        long id = json.readTree(criado.getContentAsByteArray()).get("id").asLong();
        mvc.perform(post("/api/v1/stints/{id}/voltas", id).contentType(APPLICATION_JSON).content("""
                {"numeroVolta":4,"setor1Ms":21000,"setor2Ms":36000,"setor3Ms":17000,"valida":false}
                """)).andExpect(status().isCreated()).andExpect(jsonPath("$.tempoVoltaMs").value(74000));
        mvc.perform(get("/api/v1/analises/stints/{id}", id)).andExpect(jsonPath("$.voltasValidas").value(0));
    }

    @Test
    void validaEquipeESetores() throws Exception {
        mvc.perform(post("/api/v1/stints").contentType(APPLICATION_JSON).content("""
                {"sessaoId":1,"pilotoId":1,"carroId":3,"compostoId":1,"numeroStint":3}
                """)).andExpect(status().isUnprocessableEntity()).andExpect(jsonPath("$.erro").value("REGRA_VIOLADA"));
        mvc.perform(post("/api/v1/stints/1/voltas").contentType(APPLICATION_JSON).content("""
                {"numeroVolta":5,"setor1Ms":-1,"setor2Ms":36000,"setor3Ms":17000}
                """)).andExpect(status().isBadRequest()).andExpect(jsonPath("$.campos[0].campo").value("setor1Ms"));
    }

    @Test
    void gravaSetup() throws Exception {
        String rota = "/api/v1/sessoes/1/setups/1";
        mvc.perform(put(rota).contentType(APPLICATION_JSON).content("""
                {"asaDianteiraGraus":13.5,"pressaoPneusPsi":24}
                """)).andExpect(status().isOk());
        mvc.perform(get(rota)).andExpect(jsonPath("$.asaDianteiraGraus").value(13.5));
    }

    @Test
    @WithMockUser(roles = "ANALISTA")
    void protegeDadosDePista() throws Exception {
        mvc.perform(put("/api/v1/sessoes/1/setups/1").contentType(APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
    }
}
