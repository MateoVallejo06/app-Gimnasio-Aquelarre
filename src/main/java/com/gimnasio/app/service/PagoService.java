package com.gimnasio.app.service;
import com.gimnasio.app.exceptions.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.gimnasio.app.dto.PagoRequestDTO;
import com.gimnasio.app.dto.PagoResponseDTO;
import com.gimnasio.app.exceptions.ResourceNotFoundException;
import com.gimnasio.app.model.Pago;
import com.gimnasio.app.model.Socio;
import com.gimnasio.app.model.enums.TipoPase;
import com.gimnasio.app.repository.PagoRepository;
import com.gimnasio.app.repository.SocioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
@Service
@RequiredArgsConstructor
public class PagoService {

    private final PagoRepository pagoRepository;
    private final SocioRepository socioRepository;

    @Transactional
    public PagoResponseDTO registrarPago(Long socioId, PagoRequestDTO request) {
        Socio socio = socioRepository.findByIdAndActivoTrue(socioId)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró un socio activo con ID: " + socioId));

        LocalDate fechaPago = request.fechaPago() != null ? request.fechaPago() : LocalDate.now();
        LocalDate fechaVencimiento = (request.tipoPase() == TipoPase.MENSUAL)
                ? fechaPago.plusDays(30)
                : fechaPago;

        Pago pago = Pago.builder()
                .socio(socio)
                .fechaPago(fechaPago)
                .fechaVencimiento(fechaVencimiento)
                .tipoPase(request.tipoPase())
                .metodoPago(request.metodoPago())
                .monto(request.monto())
                .build();

        Pago guardado = pagoRepository.save(pago);
        return mapearAResponse(guardado);
    }

    @Transactional(readOnly = true)
    public List<PagoResponseDTO> obtenerHistorial(Long socioId) {
        // Verificamos que el socio exista antes de devolver una lista vacía
        if (!socioRepository.existsById(socioId)) {
            throw new ResourceNotFoundException("No se encontró un socio con ID: " + socioId);
        }

        return pagoRepository.findBySocioIdOrderByFechaPagoDescIdDesc(socioId).stream()
                .map(this::mapearAResponse)
                .toList();
    }

    private PagoResponseDTO mapearAResponse(Pago pago) {
        return new PagoResponseDTO(
                pago.getId(),
                pago.getSocio().getId(),
                pago.getFechaPago(),
                pago.getFechaVencimiento(),
                pago.getTipoPase(),
                pago.getMetodoPago(),
                pago.getMonto()
        );
    }
}
