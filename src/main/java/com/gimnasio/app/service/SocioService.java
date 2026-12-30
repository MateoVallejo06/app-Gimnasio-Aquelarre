package com.gimnasio.app.service;

import com.gimnasio.app.dto.ResumenDashboardDTO;
import com.gimnasio.app.dto.SocioRequestDTO;
import com.gimnasio.app.dto.SocioResponseDTO;
import com.gimnasio.app.exceptions.ResourceNotFoundException;
import com.gimnasio.app.model.Pago;
import com.gimnasio.app.model.Socio;
import com.gimnasio.app.model.enums.EstadoSocio;
import com.gimnasio.app.repository.PagoRepository;
import com.gimnasio.app.repository.SocioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor //required args constructor genera un constructor con parametros para todos los campos olbigatorios final o @notnull
public class SocioService {

    private static final long DIAS_PARA_INACTIVO = 60;

    private final SocioRepository socioRepository;//ioc con private final para que no se pueda instanciar varias, obliga a recibir todas las dependencias
    private final PagoRepository pagoRepository;

    @Transactional(readOnly = true)//junta las operaciones en una para que se cumpla coimpleto o no
    //readonly true se usa en lecturas para acelerar la busqueda, en escritura se usa false
    public List<SocioResponseDTO> listarSocios(String nombre, EstadoSocio estadoFiltro) {
        List<Socio> socios = (nombre != null && !nombre.isBlank())
                //? : if else, si encuentra el primero lo devuelve sino el segundo
                ? socioRepository.findByActivoTrueAndNombreContainingIgnoreCaseOrderByNombreAsc(nombre.trim())
                : socioRepository.findByActivoTrueOrderByNombreAsc();

        return socios.stream()//el stream se cra desde una lista, filtra o transofrma elementos y los vuelve un stream nuevo, filter deja pasar una operacion, map transforma los elementos,
                .map(this::mapearAResponse)//hace una referencia a metodo, es una lambda que llama al metodo pero no lo ejecuta directamente
                .filter(dto -> estadoFiltro == null || dto.estado() == estadoFiltro)
                .toList();
    }//el .map es n+1

    @Transactional(readOnly = true)
    public ResumenDashboardDTO obtenerResumen() {
        List<SocioResponseDTO> todos = listarSocios(null, null);

        long alDia = todos.stream().filter(s -> s.estado() == EstadoSocio.AL_DIA).count();
        long pendientes = todos.stream().filter(s -> s.estado() == EstadoSocio.PENDIENTE).count();
        long inactivos = todos.stream().filter(s -> s.estado() == EstadoSocio.INACTIVO).count();

        return new ResumenDashboardDTO(todos.size(), alDia, pendientes, inactivos);
    }

    @Transactional
    public SocioResponseDTO crearSocio(SocioRequestDTO request) {
        Socio socio = Socio.builder()
                .nombre(request.nombre().trim())
                .telefono(normalizarTelefono(request.telefono()))
                .build();

        Socio guardado = socioRepository.save(socio);
        return new SocioResponseDTO(
                guardado.getId(),
                guardado.getNombre(),
                guardado.getTelefono(),
                EstadoSocio.PENDIENTE,
                null,
                null
        );
    }

    @Transactional
    public SocioResponseDTO actualizarSocio(Long id, SocioRequestDTO request) {
        Socio socio = buscarSocioActivoOError(id);
        socio.setNombre(request.nombre().trim());
        socio.setTelefono(normalizarTelefono(request.telefono()));

        Socio actualizado = socioRepository.save(socio);
        return mapearAResponse(actualizado);
    }

    @Transactional
    public void archivarSocio(Long id) {
        Socio socio = buscarSocioActivoOError(id);
        socio.setActivo(false);
        socioRepository.save(socio);
    }

    // --- Métodos auxiliares privados ---

    private Socio buscarSocioActivoOError(Long id) {
        return socioRepository.findByIdAndActivoTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró un socio activo con ID: " + id));
    }

    private SocioResponseDTO mapearAResponse(Socio socio) {
        Optional<Pago> ultimoPagoOpt = pagoRepository
                .findTopBySocioIdOrderByFechaVencimientoDescIdDesc(socio.getId());

        LocalDate fechaUltimoPago = ultimoPagoOpt.map(Pago::getFechaPago).orElse(null);
        LocalDate fechaVencimiento = ultimoPagoOpt.map(Pago::getFechaVencimiento).orElse(null);
        EstadoSocio estado = calcularEstado(fechaVencimiento);

        return new SocioResponseDTO(
                socio.getId(),
                socio.getNombre(),
                socio.getTelefono(),
                estado,
                fechaUltimoPago,
                fechaVencimiento
        );
    }

    private EstadoSocio calcularEstado(LocalDate fechaVencimiento) {
        if (fechaVencimiento == null) {
            return EstadoSocio.PENDIENTE;
        }
        LocalDate hoy = LocalDate.now();
        if (!fechaVencimiento.isBefore(hoy)) {
            return EstadoSocio.AL_DIA;
        }
        long diasVencido = ChronoUnit.DAYS.between(fechaVencimiento, hoy);
        return diasVencido > DIAS_PARA_INACTIVO ? EstadoSocio.INACTIVO : EstadoSocio.PENDIENTE;
    }

    private String normalizarTelefono(String telefono) {
        return (telefono == null || telefono.isBlank()) ? null : telefono.trim();
    }


}
