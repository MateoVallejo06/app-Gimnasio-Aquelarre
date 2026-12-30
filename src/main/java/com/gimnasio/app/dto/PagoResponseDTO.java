package com.gimnasio.app.dto;

import com.gimnasio.app.model.enums.MetodoPago;
import com.gimnasio.app.model.enums.TipoPase;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PagoResponseDTO(
        Long id,
        Long socioId,
        LocalDate fechaPago,
        LocalDate fechaVencimiento,
        TipoPase tipoPase,
        MetodoPago metodoPago,
        BigDecimal monto
) {}