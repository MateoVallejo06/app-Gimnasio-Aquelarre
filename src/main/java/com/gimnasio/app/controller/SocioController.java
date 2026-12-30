package com.gimnasio.app.controller;
import com.gimnasio.app.dto.ResumenDashboardDTO;
import com.gimnasio.app.dto.SocioRequestDTO;
import com.gimnasio.app.dto.SocioResponseDTO;
import com.gimnasio.app.model.enums.EstadoSocio;
import com.gimnasio.app.service.SocioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("api/socios")//define una ruta base compartida por todos los metodos del controlador
@RequiredArgsConstructor
public class SocioController {
    private final SocioService socioService;
    // GET /api/socios?nombre=juan&estado=PENDIENTE
    @GetMapping
    public ResponseEntity<List<SocioResponseDTO>> listar(
            @RequestParam(required = false) String nombre,//request param extrae paraemtros de la consulta a la url o datos de un form http y los vincula a argumentos de un controller
            @RequestParam(required = false) EstadoSocio estado
    ) {
        return ResponseEntity.ok(socioService.listarSocios(nombre, estado));
    }

    // GET /api/socios/resumen
    @GetMapping("/resumen")
    public ResponseEntity<ResumenDashboardDTO> resumen() {
        return ResponseEntity.ok(socioService.obtenerResumen());
    }

    // POST /api/socios
    @PostMapping
    public ResponseEntity<SocioResponseDTO> crear(@Valid @RequestBody SocioRequestDTO request) {//lee el cuerpo de una peticion http y lo onvierte a un objeto java, o sea pasa los datos a un sociorequest, valid pide que verifique que las restricciones del objeto se cumplan
        SocioResponseDTO creado = socioService.crearSocio(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    // PUT /api/socios/{id}
    @PutMapping("/{id}")
    public ResponseEntity<SocioResponseDTO> actualizar(
            @PathVariable Long id,//extrae valores diretamente de los segmentos de la url, por ejemplo toma el id que hay en la url y id vale eso, es diferente de reqeust param porque va despues de un ? como clave valor y se usa para filtrar
            @Valid @RequestBody SocioRequestDTO request
    ) {
        return ResponseEntity.ok(socioService.actualizarSocio(id, request));
    }

    // DELETE /api/socios/{id} (baja lógica) la profesora de apis dijo que si no es un delete hard no usar delete par no confundir
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> archivar(@PathVariable Long id) {
        socioService.archivarSocio(id);
        return ResponseEntity.noContent().build();
    }
}
