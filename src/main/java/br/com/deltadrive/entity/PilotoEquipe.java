package br.com.deltadrive.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "piloto_equipe")
@Getter
@Setter
public class PilotoEquipe {

    @EmbeddedId
    private PilotoEquipeId id;

    @MapsId("pilotoId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "piloto_id")
    private Piloto piloto;

    @MapsId("equipeId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipe_id")
    private Equipe equipe;

    @Column(name = "papel", nullable = false)
    private String papel;
}
