package br.com.deltadrive.service;

import br.com.deltadrive.dto.request.SetupRequest;
import br.com.deltadrive.dto.request.StintRequest;
import br.com.deltadrive.dto.request.VoltaRequest;
import br.com.deltadrive.dto.response.*;
import br.com.deltadrive.entity.*;
import br.com.deltadrive.exception.RecursoNaoEncontradoException;
import br.com.deltadrive.exception.RegraNegocioException;
import br.com.deltadrive.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PistaService {
    private final SessaoRepository sessoes;
    private final EventoRepository eventos;
    private final CarroRepository carros;
    private final PilotoRepository pilotos;
    private final PilotoEquipeRepository vinculos;
    private final CompostoPneuRepository compostos;
    private final StintRepository stints;
    private final VoltaRepository voltas;
    private final VoltaCalculadaRepository tempos;
    private final SetupRepository setups;
    private final AlocacaoPneuRepository alocacoes;

    private Sessao sessao(Long id) {
        return sessoes.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Sessão", id));
    }

    private Carro carroDaTemporada(Long id, Sessao sessao) {
        var carro = carros.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Carro", id));
        if (!carro.getTemporada().equals(sessao.getEvento().getTemporada())) {
            throw new RegraNegocioException("Carro de outra temporada");
        }
        return carro;
    }

    public PaginaResponse<StintResponse> listarStints(Long id, Pageable pagina) {
        sessao(id);
        return PaginaResponse.de(stints.findBySessaoId(id, pagina).map(StintResponse::de));
    }

    @Transactional
    public StintResponse abrir(StintRequest dados) {
        var sessao = sessao(dados.sessaoId());
        var carro = carroDaTemporada(dados.carroId(), sessao);
        var piloto = pilotos.findById(dados.pilotoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Piloto", dados.pilotoId()));
        var vinculo = new PilotoEquipeId(piloto.getId(), carro.getEquipe().getId(), carro.getTemporada());
        if (!vinculos.existsById(vinculo)) {
            throw new RegraNegocioException("Piloto fora da equipe do carro nesta temporada");
        }
        var stint = new Stint();
        stint.setSessao(sessao);
        stint.setCarro(carro);
        stint.setPiloto(piloto);
        stint.setComposto(compostos.findById(dados.compostoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Composto", dados.compostoId())));
        stint.setNumeroStint(dados.numeroStint());
        stint.setIdadePneuSaida(dados.idadePneuSaida());
        return StintResponse.de(stints.saveAndFlush(stint));
    }

    public PaginaResponse<VoltaResponse> listarVoltas(Long id, String piloto, String composto,
                                                      Boolean valida, Pageable pagina) {
        sessao(id);
        return PaginaResponse.de(tempos.filtrar(id, piloto, composto, valida, pagina).map(VoltaResponse::de));
    }

    @Transactional
    public VoltaResponse registrar(Long id, VoltaRequest dados) {
        var volta = new Volta();
        volta.setStint(stints.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Stint", id)));
        volta.setNumeroVolta(dados.numeroVolta());
        volta.setSetor1Ms(dados.setor1Ms());
        volta.setSetor2Ms(dados.setor2Ms());
        volta.setSetor3Ms(dados.setor3Ms());
        volta.setVelMaxKmh(dados.velMaxKmh());
        volta.setPitOut(dados.pitOut());
        volta.setValida(!Boolean.FALSE.equals(dados.valida()));
        voltas.saveAndFlush(volta);
        return VoltaResponse.de(tempos.findById(volta.getId()).orElseThrow());
    }

    public SetupResponse consultarSetup(Long sessaoId, Long carroId) {
        return setups.findBySessaoIdAndCarroId(sessaoId, carroId).map(SetupResponse::de)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Setup para o carro", carroId));
    }

    @Transactional
    public SetupResponse salvarSetup(Long sessaoId, Long carroId, SetupRequest dados) {
        var sessao = sessao(sessaoId);
        var carro = carroDaTemporada(carroId, sessao);
        var setup = setups.findBySessaoIdAndCarroId(sessaoId, carroId).orElseGet(Setup::new);
        setup.setSessao(sessao);
        setup.setCarro(carro);
        setup.setAsaDianteiraGraus(dados.asaDianteiraGraus());
        setup.setAsaTraseiraGraus(dados.asaTraseiraGraus());
        setup.setAlturaDianteiraMm(dados.alturaDianteiraMm());
        setup.setAlturaTraseiraMm(dados.alturaTraseiraMm());
        setup.setPressaoPneusPsi(dados.pressaoPneusPsi());
        setup.setCombustivelKg(dados.combustivelKg());
        return SetupResponse.de(setups.saveAndFlush(setup));
    }

    public PaginaResponse<AlocacaoResponse> listarAlocacoes(Long id, String piloto, Pageable pagina) {
        if (!eventos.existsById(id)) {
            throw new RecursoNaoEncontradoException("Evento", id);
        }
        return PaginaResponse.de(alocacoes.filtrar(id, piloto, pagina));
    }
}
