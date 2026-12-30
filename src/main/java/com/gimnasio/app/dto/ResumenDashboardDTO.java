package com.gimnasio.app.dto;

public record ResumenDashboardDTO(
        long total,
        long alDia,
        long pendientes,
        long inactivos
) {}