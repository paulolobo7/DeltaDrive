package br.com.deltadrive.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "volta")
@Getter
@Setter
public class Volta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stint_id")
    private Stint stint;

    @Column(name = "numero_volta", nullable = false)
    private Short numeroVolta;

    @Column(name = "setor1_ms", nullable = false)
    private Integer setor1Ms;

    @Column(name = "setor2_ms", nullable = false)
    private Integer setor2Ms;

    @Column(name = "setor3_ms", nullable = false)
    private Integer setor3Ms;

    @Column(name = "vel_max_kmh", precision = 5, scale = 1)
    private BigDecimal velMaxKmh;

    @Column(name = "pit_in", nullable = false)
    private boolean pitIn;

    @Column(name = "pit_out", nullable = false)
    private boolean pitOut;

    @Column(name = "valida", nullable = false)
    private boolean valida = true;
}
