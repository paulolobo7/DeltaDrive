package br.com.deltadrive;

import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
// Este cenário confirma transações reais e exige um banco descartável com a carga inicial.
@EnabledIfEnvironmentVariable(named = "DELTADRIVE_TEST_ISOLATED", matches = "true")
class PitStopConcorrenciaTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcClient banco;

    private long prepararStint(String tipo) {
        long sessao = banco.sql("insert into sessao(evento_id, tipo, inicio) values (1, ?, now()) returning id")
                .param(tipo).query(Long.class).single();
        long stint = banco.sql("""
                insert into stint(sessao_id, piloto_id, carro_id, composto_id, numero_stint)
                values (?, 2, 2, 1, 1) returning id
                """).param(sessao).query(Long.class).single();
        banco.sql("""
                insert into volta(stint_id, numero_volta, setor1_ms, setor2_ms, setor3_ms)
                values (?, 1, 20100, 36100, 17100)
                """).param(stint).update();
        return stint;
    }

    private int parar(long stint, CyclicBarrier barreira) throws Exception {
        barreira.await(10, TimeUnit.SECONDS);
        return mvc.perform(post("/api/v1/pit-stops").with(user("engenheiro").roles("ENGENHEIRO"))
                .contentType(APPLICATION_JSON).content("""
                        {"stintAtualId":%d,"numeroVolta":1,"novoCompostoId":2,
                         "duracaoParadoMs":2400,"duracaoPitlaneMs":21000}
                        """.formatted(stint))).andReturn().getResponse().getStatus();
    }

    @Test
    void apenasUmaSessaoConsomeOUltimoJogoDoEvento() throws Exception {
        long primeiro = prepararStint("TL2");
        long segundo = prepararStint("TL3");
        var barreira = new CyclicBarrier(2);
        try (var tarefas = Executors.newFixedThreadPool(2)) {
            var a = tarefas.submit(() -> parar(primeiro, barreira));
            var b = tarefas.submit(() -> parar(segundo, barreira));
            assertThat(new int[]{a.get(20, TimeUnit.SECONDS), b.get(20, TimeUnit.SECONDS)})
                    .containsExactlyInAnyOrder(201, 409);
        }

        assertThat(banco.sql("""
                select jogos_disponiveis from alocacao_pneu
                where evento_id = 1 and piloto_id = 2 and composto_id = 2
                """).query(Integer.class).single()).isZero();
        assertThat(banco.sql("""
                select count(*) from volta v join pit_stop p on p.volta_id = v.id
                join stint s on s.id = v.stint_id
                join stint novo on novo.sessao_id = s.sessao_id and novo.piloto_id = s.piloto_id
                    and novo.numero_stint = 2 and novo.composto_id = 2
                where v.stint_id in (?, ?) and v.pit_in
                """).params(primeiro, segundo).query(Integer.class).single()).isOne();
        assertThat(banco.sql("""
                select count(*) from stint s join volta v on v.stint_id = s.id
                left join pit_stop p on p.volta_id = v.id
                left join stint novo on novo.sessao_id = s.sessao_id and novo.numero_stint = 2
                where s.id in (?, ?) and not v.pit_in and p.id is null and novo.id is null
                """).params(primeiro, segundo).query(Integer.class).single()).isOne();
    }
}
