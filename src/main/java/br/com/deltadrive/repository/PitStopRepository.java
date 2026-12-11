package br.com.deltadrive.repository;

import br.com.deltadrive.entity.PitStop;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PitStopRepository extends JpaRepository<PitStop, Long> {
}
