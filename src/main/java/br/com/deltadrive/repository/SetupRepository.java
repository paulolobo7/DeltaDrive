package br.com.deltadrive.repository;

import br.com.deltadrive.entity.Setup;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SetupRepository extends JpaRepository<Setup, Long> {
}
