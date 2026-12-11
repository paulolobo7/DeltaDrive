package br.com.deltadrive.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
public class PilotoEquipeId implements Serializable {

    @Column(name = "piloto_id")
    private Long pilotoId;

    @Column(name = "equipe_id")
    private Long equipeId;

    @Column(name = "temporada")
    private Short temporada;
}
