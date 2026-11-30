package br.com.hortasense.alerta;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegraAlertaRepository extends JpaRepository<RegraAlerta, Long> {

    List<RegraAlerta> findByDispositivoIdAndAtivaTrue(Long dispositivoId);

    List<RegraAlerta> findAllByOrderByIdAsc();

    List<RegraAlerta> findByDispositivoCodigoOrderByIdAsc(String codigo);
}
