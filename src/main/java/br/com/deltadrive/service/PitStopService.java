package br.com.deltadrive.service;

import br.com.deltadrive.dto.request.PitStopRequest;
import br.com.deltadrive.dto.response.StintResponse;
import br.com.deltadrive.repository.PitStopOperacao;
import br.com.deltadrive.repository.StintRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PitStopService {
    private final PitStopOperacao operacao;
    private final StintRepository stints;

    @Transactional
    public StintResponse registrar(PitStopRequest dados) {
        Long id = operacao.registrar(dados);
        return StintResponse.de(stints.findById(id).orElseThrow());
    }
}
