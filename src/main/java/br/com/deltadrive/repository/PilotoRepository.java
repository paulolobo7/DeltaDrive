package br.com.deltadrive.repository;

import br.com.deltadrive.entity.Piloto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PilotoRepository extends JpaRepository<Piloto, Long> {
}
