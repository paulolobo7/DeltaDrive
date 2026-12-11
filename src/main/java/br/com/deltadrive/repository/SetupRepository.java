package br.com.deltadrive.repository;

import br.com.deltadrive.entity.Setup;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SetupRepository extends JpaRepository<Setup, Long> {
    Optional<Setup> findBySessaoIdAndCarroId(Long sessaoId, Long carroId);
}
