package br.com.deltadrive.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "pit_stop")
@Getter
@Setter
public class PitStop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "volta_id")
    private Volta volta;

    @Column(name = "duracao_parado_ms", nullable = false)
    private Integer duracaoParadoMs;

    @Column(name = "duracao_pitlane_ms", nullable = false)
    private Integer duracaoPitlaneMs;
}
