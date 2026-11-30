package br.com.hortasense.dispositivo;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DispositivoRepository extends JpaRepository<Dispositivo, Long> {
    boolean existsByCodigo(String codigo);
    Optional<Dispositivo> findByCodigo(String codigo);
}
