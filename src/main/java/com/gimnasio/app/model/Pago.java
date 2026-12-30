
package com.gimnasio.app.model;

import com.gimnasio.app.model.enums.MetodoPago;
import com.gimnasio.app.model.enums.TipoPase;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.*;

@Entity
@Table(
        name="pagos",
        indexes = @Index(name = "idx_pagos_socio_fecha", columnList = "socio_id, fecha_pago")//columnnlist definne las columnas que som parte del indice
)
@Getter
@Setter
@NoArgsConstructor//constructor sin parametros lo genera
@Builder
@AllArgsConstructor
public class Pago {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Relación Muchos-a-Uno: muchos pagos pertenecen a un mismo socio
    @ManyToOne(fetch = FetchType.LAZY)
//en las asociacions la estrategia vienne de fetch y puede ser lazy bajo demanda (aparece en uno a muchos y muchos a muchos) o eager que carga con la entidad principal (muchos a unno o uno a unno)
    @JoinColumn(name = "socio_id", nullable = false)
    private Socio socio;

    @Column(name = "fecha_pago", nullable = false)
    private LocalDate fechaPago;

    @Column(name = "fecha_vencimiento", nullable = false)
    private LocalDate fechaVencimiento;


    @Enumerated(EnumType.STRING)
//en enums por defeecto es ordinal donde guarda el indice numerico al crear el enum o string guarda el nombre de la constante
    @Column(name = "tipo_pase", nullable = false, length = 20)
    private TipoPase tipoPase;

    @Enumerated(EnumType.STRING)
    @Column(name = "metodo_pago", nullable = false, length = 20)
    private MetodoPago metodoPago;

    @Column(precision = 10, scale = 2)//scale son los numeros despues del punto
    private BigDecimal monto;


}
