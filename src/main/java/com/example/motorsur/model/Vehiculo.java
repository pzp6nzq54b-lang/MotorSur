package com.example.motorsur.model;

import java.util.Objects;

public abstract class Vehiculo {

    private final String patente;
    private final String marca;
    private final String modelo;
    private final int anioFabricacion;
    private final int kilometraje;
    private final String estado;
    private final Propietario propietario;

    protected Vehiculo(String patente, String marca, String modelo,
                       int anioFabricacion, int kilometraje, String estado,
                       Propietario propietario) {
        if (patente == null || !patente.trim().matches("^[A-Za-z0-9]{5,10}$")) {
            throw new IllegalArgumentException("La patente debe tener entre 5 y 10 caracteres alfanuméricos sin espacios.");
        }
        if (marca == null || marca.trim().isEmpty()) {
            throw new IllegalArgumentException("La marca es obligatoria.");
        }
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new IllegalArgumentException("El modelo es obligatorio.");
        }
        if (anioFabricacion < 1980 || anioFabricacion > 2026) {
            throw new IllegalArgumentException("El año de fabricación debe estar entre 1980 y 2026.");
        }
        if (kilometraje < 0) {
            throw new IllegalArgumentException("El kilometraje no puede ser negativo.");
        }
        if (estado == null || estado.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe seleccionar un estado válido.");
        }
        if (propietario == null) {
            throw new IllegalArgumentException("El vehículo debe tener un propietario.");
        }

        this.patente = patente.trim().toUpperCase();
        this.marca = marca.trim();
        this.modelo = modelo.trim();
        this.anioFabricacion = anioFabricacion;
        this.kilometraje = kilometraje;
        this.estado = estado.trim();
        this.propietario = propietario;
    }

    public abstract double calcularCostoMantencion();

    public String getPatente() {
        return patente;
    }

    public String getMarca() {
        return marca;
    }

    public String getModelo() {
        return modelo;
    }

    public int getAnioFabricacion() {
        return anioFabricacion;
    }

    public int getKilometraje() {
        return kilometraje;
    }

    public String getEstado() {
        return estado;
    }

    public Propietario getPropietario() {
        return propietario;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vehiculo other)) return false;
        return patente.equalsIgnoreCase(other.patente);
    }

    @Override
    public int hashCode() {
        return Objects.hash(patente.toUpperCase());
    }
}