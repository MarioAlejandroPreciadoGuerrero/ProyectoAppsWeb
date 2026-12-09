package com.example.spa_AdminPanel.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "sucursales")
public class Sucursal {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_sucursal;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String direccion;

    @Column(nullable = false)
    private String colonia;

    @Column(nullable = false)
    private String codigo_postal;

    @Column
    private String telefono;

    @Column(nullable = false)
    private String hora_apertura;

    @Column(nullable = false)
    private String hora_cierre;

    @OneToMany(mappedBy = "sucursal", cascade = CascadeType.ALL)
    private List<Terapeuta> terapeutas;
}
