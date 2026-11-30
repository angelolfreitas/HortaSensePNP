package br.com.hortasense.alerta;

import br.com.hortasense.dispositivo.Dispositivo;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "regras_alerta")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RegraAlerta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dispositivo_id", nullable = false)
    private Dispositivo dispositivo;

    @Column(nullable = false, length = 50)
    private String metrica;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private Operador operador;

    @Column(nullable = false)
    private double limite;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private NivelAlerta nivel;

    @Column(nullable = false)
    private boolean ativa;

    @Column(name = "criada_em", nullable = false)
    private OffsetDateTime criadaEm;

    public RegraAlerta(Dispositivo dispositivo, String metrica, Operador operador, double limite,
                       NivelAlerta nivel, boolean ativa) {
        this.dispositivo = dispositivo;
        this.metrica = metrica;
        this.operador = operador;
        this.limite = limite;
        this.nivel = nivel;
        this.ativa = ativa;
        this.criadaEm = OffsetDateTime.now(ZoneOffset.UTC);
    }

    public void definirAtiva(boolean ativa) {
        this.ativa = ativa;
    }
}
