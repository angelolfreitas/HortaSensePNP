package br.com.hortasense.alerta;

import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlertaRepository extends JpaRepository<Alerta, Long> {

    List<Alerta> findByRegraIdAndAtivoTrue(Long regraId);

    List<Alerta> findAllByOrderByInicioDescIdDesc(Pageable pageable);

    List<Alerta> findByAtivoOrderByInicioDescIdDesc(boolean ativo, Pageable pageable);

    List<Alerta> findByDispositivoCodigoOrderByInicioDescIdDesc(String codigo, Pageable pageable);

    List<Alerta> findByDispositivoCodigoAndAtivoOrderByInicioDescIdDesc(String codigo, boolean ativo,
                                                                         Pageable pageable);
}
