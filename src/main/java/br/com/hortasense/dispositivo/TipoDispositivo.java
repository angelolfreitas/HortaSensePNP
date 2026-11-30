package br.com.hortasense.dispositivo;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tipos_dispositivo")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TipoDispositivo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String nome;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "tipo_id", nullable = false)
    @OrderBy("id")
    private List<Metrica> metricas = new ArrayList<>();

    public TipoDispositivo(String nome, List<Metrica> metricas) {
        this.nome = nome;
        this.metricas.addAll(metricas);
    }
}
