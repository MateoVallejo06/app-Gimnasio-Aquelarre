package com.gimnasio.app.model;
import jakarta.persistence.*;
import java.time.LocalDate;

import lombok.*;

@Entity
@Table(name = "socios")
@Getter
@Setter
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class Socio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column (length = 30)
    private String telefono;
@Builder.Default
    @Column (name = "fecha_alta",nullable = false)
    private LocalDate fechaAlta = LocalDate.now();
    @Builder.Default
    @Column (nullable = false)
    private Boolean activo = true;


}

