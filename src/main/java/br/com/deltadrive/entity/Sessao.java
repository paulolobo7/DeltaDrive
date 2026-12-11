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
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "sessao")
@Getter
@Setter
public class Sessao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "evento_id")
    private Evento evento;

    @Column(name = "tipo", nullable = false)
    private String tipo;

    @Column(name = "inicio", nullable = false)
    private OffsetDateTime inicio;

    @Column(name = "temperatura_ar_c", precision = 4, scale = 1)
    private BigDecimal temperaturaArC;

    @Column(name = "temperatura_pista_c", precision = 4, scale = 1)
    private BigDecimal temperaturaPistaC;

    @Column(name = "chuva", nullable = false)
    private boolean chuva;
}
