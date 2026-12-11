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
@Table(name = "alocacao_pneu")
@Getter
@Setter
public class AlocacaoPneu {

    @EmbeddedId
    private AlocacaoPneuId id;

    @MapsId("eventoId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "evento_id")
    private Evento evento;

    @MapsId("pilotoId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "piloto_id")
    private Piloto piloto;

    @MapsId("compostoId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "composto_id")
    private CompostoPneu composto;

    @Column(name = "jogos_disponiveis", nullable = false)
    private Short jogosDisponiveis;
}
