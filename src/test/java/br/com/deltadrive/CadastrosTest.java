package br.com.deltadrive;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
@EnabledIfEnvironmentVariable(named = "DELTADRIVE_TEST_DB", matches = "true")
class CadastrosTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired JdbcTemplate banco;
    @Autowired jakarta.persistence.EntityManager entidades;

    @ParameterizedTest
    @WithMockUser(roles = "ADMIN")
    @CsvSource(delimiter = '|', textBlock = """
            equipes | {"nome":"Nova","paisSede":"Brasil","cidadeSede":"Curitiba"}
            pilotos | {"nome":"Ana","sigla":"AAA","numero":91,"nacionalidade":"Brasil","dataNascimento":"1999-04-01"}
            circuitos | {"nome":"Novo","pais":"Brasil","cidade":"Recife","extensaoM":4100,"numeroCurvas":15}
            eventos | {"nome":"GP","temporada":2030,"circuitoId":1,"dataCorrida":"2030-09-10"}
            sessoes | {"eventoId":1,"tipo":"TL1","inicio":"2026-12-04T14:00:00-03:00"}
            carros | {"codigoChassi":"T-09","equipeId":1,"temporada":2030}
            compostos | {"codigo":"WET","categoria":"CHUVA"}
            """)
    void executaCrud(String recurso, String dados) throws Exception {
        String rota = "/api/v1/" + recurso;
        var criado = mvc.perform(post(rota).contentType(APPLICATION_JSON).content(dados))
                .andExpect(status().isCreated()).andReturn().getResponse();
        long id = json.readTree(criado.getContentAsByteArray()).get("id").asLong();
        String item = rota + "/" + id;
        org.assertj.core.api.Assertions.assertThat(criado.getHeader("Location")).endsWith(item);
        mvc.perform(get(item)).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id));
        mvc.perform(get(rota)).andExpect(status().isOk()).andExpect(jsonPath("$.conteudo").isArray());
        mvc.perform(put(item).contentType(APPLICATION_JSON).content(dados))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id));
        mvc.perform(delete(item)).andExpect(status().isNoContent());
        mvc.perform(get(item)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("NAO_ENCONTRADO"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void confirmaAlteracaoAposRecarregarDoBanco() throws Exception {
        String rota = "/api/v1/equipes/1";
        mvc.perform(put(rota).contentType(APPLICATION_JSON).content("""
                {"nome":"Delta Racing","paisSede":"Brasil","cidadeSede":"Recife"}
                """)).andExpect(status().isOk());
        entidades.clear();
        mvc.perform(get(rota)).andExpect(jsonPath("$.cidadeSede").value("Recife"));
    }

    @Test
    void autenticaEAplicaPerfilAtual() throws Exception {
        String dados = """
                {"email":"teste@exemplo.invalid","senha":"senha-temporaria","perfil":"ADMIN"}
                """;
        String rota = "/api/v1/equipes";
        mvc.perform(get(rota)).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.erro").value("NAO_AUTENTICADO"));
        mvc.perform(get(rota).header("Authorization", "Bearer invalido")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/auth/registro").contentType(APPLICATION_JSON).content(dados))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.perfil").value("ANALISTA"))
                .andExpect(jsonPath("$.senhaHash").doesNotExist());
        var login = mvc.perform(post("/api/v1/auth/login").contentType(APPLICATION_JSON).content(dados))
                .andExpect(status().isOk()).andReturn().getResponse();
        String token = "Bearer " + json.readTree(login.getContentAsByteArray()).get("token").asText();
        mvc.perform(get(rota).header("Authorization", token)).andExpect(status().isOk());
        String equipe = """
                {"nome":"Equipe JWT","paisSede":"Brasil","cidadeSede":"Recife"}
                """;
        mvc.perform(post(rota).header("Authorization", token).contentType(APPLICATION_JSON).content(equipe))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.erro").value("ACESSO_NEGADO"));
        mvc.perform(patch("/api/v1/usuarios/1/perfil").header("Authorization", token)
                .contentType(APPLICATION_JSON).content("{\"perfil\":\"ADMIN\"}"))
                .andExpect(status().isForbidden());
        banco.update("update usuario set perfil='ADMIN' where email='teste@exemplo.invalid'");
        entidades.clear();
        mvc.perform(post(rota).header("Authorization", token).contentType(APPLICATION_JSON).content(equipe))
                .andExpect(status().isCreated());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void validaParametrosEFiltros() throws Exception {
        mvc.perform(post("/api/v1/pilotos").contentType(APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.campos[0].campo").exists());
        mvc.perform(get("/api/v1/pilotos?equipeId=1&temporada=2026&size=1&page=1&sort=nome,asc"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.conteudo[0].sigla").value("MEL"));
        mvc.perform(get("/api/v1/eventos?circuitoId=1&temporada=2026&size=200"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.tamanho").value(100))
                .andExpect(jsonPath("$.total").value(1));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void impedeExclusaoComDependentes() throws Exception {
        mvc.perform(delete("/api/v1/pilotos/1")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro").value("CONFLITO"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void impedeDuplicidade() throws Exception {
        mvc.perform(post("/api/v1/equipes").contentType(APPLICATION_JSON)
                        .content("""
                                {"nome":"Delta Racing","paisSede":"Brasil","cidadeSede":"São Paulo"}
                                """))
                .andExpect(status().isConflict());
    }
}
