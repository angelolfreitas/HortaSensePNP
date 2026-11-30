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
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "alertas")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Alerta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "regra_id")
    private Long regraId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dispositivo_id", nullable = false)
    private Dispositivo dispositivo;

    @Column(nullable = false, length = 50)
    private String metrica;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private NivelAlerta nivel;

    @Column(nullable = false)
    private String mensagem;

    @Column(nullable = false)
    private OffsetDateTime inicio;

    private OffsetDateTime fim;

    @Column(nullable = false)
    private boolean ativo;

    public Alerta(Long regraId, Dispositivo dispositivo, String metrica, NivelAlerta nivel,
                  String mensagem, OffsetDateTime inicio) {
        this.regraId = regraId;
        this.dispositivo = dispositivo;
        this.metrica = metrica;
        this.nivel = nivel;
        this.mensagem = mensagem;
        this.inicio = inicio;
        this.ativo = true;
    }

    public void encerrar(OffsetDateTime quando) {
        this.ativo = false;
        this.fim = quando;
    }
}
