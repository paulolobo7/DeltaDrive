package br.com.deltadrive.repository;

import br.com.deltadrive.entity.VoltaCalculada;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

public interface VoltaCalculadaRepository extends Repository<VoltaCalculada, Long> {
    Optional<VoltaCalculada> findById(Long id);

    @Query("""
            select v from VoltaCalculada v join v.stint s
            where s.sessao.id = :sessaoId
              and (:piloto is null or s.piloto.sigla = :piloto)
              and (:composto is null or s.composto.codigo = :composto)
              and (:valida is null or v.valida = :valida)
            """)
    Page<VoltaCalculada> filtrar(Long sessaoId, String piloto, String composto, Boolean valida, Pageable pagina);
}
