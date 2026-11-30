package br.com.hortasense.dispositivo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "metricas")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Metrica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String chave;

    @Column(nullable = false, length = 100)
    private String rotulo;

    @Column(length = 20)
    private String unidade;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "tipo_dado", nullable = false, length = 20)
    private TipoDado tipoDado;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private Exibicao exibicao;

    private Double minimo;

    private Double maximo;

    public Metrica(String chave, String rotulo, String unidade, TipoDado tipoDado, Exibicao exibicao,
                   Double minimo, Double maximo) {
        this.chave = chave;
        this.rotulo = rotulo;
        this.unidade = unidade;
        this.tipoDado = tipoDado;
        this.exibicao = exibicao;
        this.minimo = minimo;
        this.maximo = maximo;
    }
}
