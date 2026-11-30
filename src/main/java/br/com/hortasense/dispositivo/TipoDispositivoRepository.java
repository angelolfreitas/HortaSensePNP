package br.com.hortasense.dispositivo;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TipoDispositivoRepository extends JpaRepository<TipoDispositivo, Long> {
    boolean existsByNome(String nome);
}
