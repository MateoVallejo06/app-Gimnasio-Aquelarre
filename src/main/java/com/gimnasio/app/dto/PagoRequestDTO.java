package com.gimnasio.app.dto;

import com.gimnasio.app.model.enums.MetodoPago;
import com.gimnasio.app.model.enums.TipoPase;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PagoRequestDTO(
        @NotNull(message = "El tipo de pase es obligatorio")
        TipoPase tipoPase,

        @NotNull(message = "El método de pago es obligatorio")
        MetodoPago metodoPago,

        @PositiveOrZero(message = "El monto no puede ser negativo")
        BigDecimal monto,

        LocalDate fechaPago // Opcional: si viene null, el Service usa hoy

) {//record es una clase con todos los metodos pero son inmutables
}
