package br.com.deltadrive.repository;

import br.com.deltadrive.entity.Stint;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StintRepository extends JpaRepository<Stint, Long> {
}
