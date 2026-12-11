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
@Table(name = "setup")
@Getter
@Setter
public class Setup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "carro_id")
    private Carro carro;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sessao_id")
    private Sessao sessao;

    @Column(name = "asa_dianteira_graus", precision = 5, scale = 2)
    private BigDecimal asaDianteiraGraus;

    @Column(name = "asa_traseira_graus", precision = 5, scale = 2)
    private BigDecimal asaTraseiraGraus;

    @Column(name = "altura_dianteira_mm", precision = 5, scale = 2)
    private BigDecimal alturaDianteiraMm;

    @Column(name = "altura_traseira_mm", precision = 5, scale = 2)
    private BigDecimal alturaTraseiraMm;

    @Column(name = "pressao_pneus_psi", precision = 5, scale = 2)
    private BigDecimal pressaoPneusPsi;

    @Column(name = "combustivel_kg", precision = 5, scale = 2)
    private BigDecimal combustivelKg;
}
