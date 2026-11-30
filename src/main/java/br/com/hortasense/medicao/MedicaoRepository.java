package br.com.hortasense.medicao;

import java.time.OffsetDateTime;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MedicaoRepository extends JpaRepository<Medicao, Long> {

    // "DaHorta": só um aparelho e só linhas completas, que o painel atual sabe exibir.
    String COMPLETA = """
             and m.airTemperatureC is not null and m.airHumidityPct is not null
             and m.soilTemperatureC is not null and m.soilMoisturePct is not null
             and m.irrigationStatus is not null
            """;

    @Query("select m from Medicao m where m.device = :device" + COMPLETA + " order by m.id desc")
    Slice<Medicao> buscarUltimasDaHorta(@Param("device") String device, Pageable pageable);

    @Query("select m from Medicao m where m.dispositivoId = :id order by m.id desc")
    Slice<Medicao> buscarUltimasDoDispositivo(@Param("id") Long dispositivoId, Pageable pageable);

    @Query("select m from Medicao m where m.device = :device"
            + " and m.receivedAt >= :inicio and m.receivedAt < :fim" + COMPLETA
            + " order by m.receivedAt, m.id")
    Slice<Medicao> buscarPeriodoDaHorta(@Param("device") String device,
                                        @Param("inicio") OffsetDateTime inicio,
                                        @Param("fim") OffsetDateTime fim,
                                        Pageable pageable);

    @Query("""
            select m from Medicao m
            where m.dispositivoId = :id and m.receivedAt >= :inicio and m.receivedAt < :fim
            order by m.receivedAt, m.id
            """)
    Slice<Medicao> buscarPeriodoDoDispositivo(@Param("id") Long dispositivoId,
                                              @Param("inicio") OffsetDateTime inicio,
                                              @Param("fim") OffsetDateTime fim,
                                              Pageable pageable);
}
