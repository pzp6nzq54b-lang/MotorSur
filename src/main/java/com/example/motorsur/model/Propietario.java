package com.example.motorsur.model;

public class Propietario {

    private final String rut;
    private final String nombreCompleto;
    private final String telefono;

    public Propietario(String rut, String nombreCompleto, String telefono) {
        if (rut == null || rut.trim().length() < 8 || rut.trim().length() > 15) {
            throw new IllegalArgumentException("El RUT del propietario debe tener entre 8 y 15 caracteres (ej: 12345678-9).");
        }
        if (nombreCompleto == null || nombreCompleto.trim().length() < 3) {
            throw new IllegalArgumentException("El nombre completo del propietario debe tener al menos 3 caracteres.");
        }
        if (telefono == null || telefono.trim().length() < 8 || telefono.trim().length() > 20) {
            throw new IllegalArgumentException("El teléfono debe tener entre 8 y 20 caracteres.");
        }
        this.rut = rut.trim().toUpperCase();
        this.nombreCompleto = nombreCompleto.trim();
        this.telefono = telefono.trim();
    }

    public String getRut() {
        return rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getTelefono() {
        return telefono;
    }
}