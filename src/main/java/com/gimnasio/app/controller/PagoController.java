package com.gimnasio.app.controller;
import com.gimnasio.app.dto.PagoRequestDTO;
import com.gimnasio.app.dto.PagoResponseDTO;
import com.gimnasio.app.service.PagoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/socios/{socioId}/pagos")
@RequiredArgsConstructor
public class PagoController {

    private final PagoService pagoService;

    // POST /api/socios/{socioId}/pagos
    @PostMapping
    public ResponseEntity<PagoResponseDTO> registrarPago(
            @PathVariable Long socioId,
            @Valid @RequestBody PagoRequestDTO request
    ) {
        PagoResponseDTO pago = pagoService.registrarPago(socioId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(pago);
    }

    // GET /api/socios/{socioId}/pagos
    @GetMapping
    public ResponseEntity<List<PagoResponseDTO>> historial(@PathVariable Long socioId) {
        return ResponseEntity.ok(pagoService.obtenerHistorial(socioId));
    }


}
