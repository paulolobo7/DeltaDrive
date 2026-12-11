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
public class AlocacaoPneuId implements Serializable {

    @Column(name = "evento_id")
    private Long eventoId;

    @Column(name = "piloto_id")
    private Long pilotoId;

    @Column(name = "composto_id")
    private Long compostoId;
}
