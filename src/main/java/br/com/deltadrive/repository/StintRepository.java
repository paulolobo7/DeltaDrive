package br.com.deltadrive.repository;

import br.com.deltadrive.entity.Stint;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StintRepository extends JpaRepository<Stint, Long> {
    Page<Stint> findBySessaoId(Long sessaoId, Pageable pagina);
}
