package br.com.deltadrive.repository;

import br.com.deltadrive.entity.VoltaCalculada;
import java.util.Optional;
import org.springframework.data.repository.Repository;

public interface VoltaCalculadaRepository extends Repository<VoltaCalculada, Long> {
    Optional<VoltaCalculada> findById(Long id);
}
