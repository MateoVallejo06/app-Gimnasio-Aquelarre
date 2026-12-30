package com.gimnasio.app.dto;

import com.gimnasio.app.model.enums.EstadoSocio;

import java.time.LocalDate;

public record SocioResponseDTO(
        Long id,
        String nombre,
        String telefono,
        EstadoSocio estado,
        LocalDate ultimoPago,
        LocalDate fechaVencimiento
) {}