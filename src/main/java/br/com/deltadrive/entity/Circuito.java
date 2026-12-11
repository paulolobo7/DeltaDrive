package br.com.deltadrive.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "circuito")
@Getter
@Setter
public class Circuito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome", nullable = false)
    private String nome;

    @Column(name = "pais", nullable = false)
    private String pais;

    @Column(name = "cidade", nullable = false)
    private String cidade;

    @Column(name = "extensao_m", nullable = false)
    private Integer extensaoM;

    @Column(name = "numero_curvas", nullable = false)
    private Short numeroCurvas;
}
