package br.com.deltadrive.repository;

import br.com.deltadrive.entity.PilotoEquipe;
import br.com.deltadrive.entity.PilotoEquipeId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PilotoEquipeRepository extends JpaRepository<PilotoEquipe, PilotoEquipeId> {
}
