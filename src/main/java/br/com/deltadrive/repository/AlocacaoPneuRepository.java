package br.com.deltadrive.repository;

import br.com.deltadrive.dto.response.AlocacaoResponse;
import br.com.deltadrive.entity.AlocacaoPneu;
import br.com.deltadrive.entity.AlocacaoPneuId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AlocacaoPneuRepository extends JpaRepository<AlocacaoPneu, AlocacaoPneuId> {
    @Query("""
            select new br.com.deltadrive.dto.response.AlocacaoResponse(
                a.piloto.sigla, a.composto.codigo, a.jogosDisponiveis)
            from AlocacaoPneu a where a.evento.id = :eventoId
              and (:piloto is null or a.piloto.sigla = :piloto)
            order by a.piloto.sigla, a.composto.codigo
            """)
    Page<AlocacaoResponse> filtrar(Long eventoId, String piloto, Pageable pagina);
}
