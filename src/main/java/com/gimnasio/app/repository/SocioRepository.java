package com.gimnasio.app.repository;


import com.gimnasio.app.model.Socio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
public interface SocioRepository extends JpaRepository<Socio, Long>{//recibe tipo de entidad y tipo de pk

List<Socio> findByActivoTrueOrderByNombreAsc();

List<Socio> findByActivoTrueAndNombreContainingIgnoreCaseOrderByNombreAsc(String nombre);

Optional<Socio> findByIdAndActivoTrue(Long id);
}
