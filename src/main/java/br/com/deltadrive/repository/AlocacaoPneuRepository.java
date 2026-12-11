package br.com.deltadrive.repository;

import br.com.deltadrive.entity.AlocacaoPneu;
import br.com.deltadrive.entity.AlocacaoPneuId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlocacaoPneuRepository extends JpaRepository<AlocacaoPneu, AlocacaoPneuId> {
}
