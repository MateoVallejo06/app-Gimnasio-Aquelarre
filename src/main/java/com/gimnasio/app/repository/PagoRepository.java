package com.gimnasio.app.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import com.gimnasio.app.model.Pago;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PagoRepository extends JpaRepository<Pago, Long> {
    // Historial completo de pagos de un socio (del más reciente al más antiguo)
    List<Pago> findBySocioIdOrderByFechaPagoDescIdDesc(Long socioId);

    // Trae el pago con el vencimiento más lejano del socio (para calcular su estado actual)
    Optional<Pago> findTopBySocioIdOrderByFechaVencimientoDescIdDesc(Long socioId);


}
