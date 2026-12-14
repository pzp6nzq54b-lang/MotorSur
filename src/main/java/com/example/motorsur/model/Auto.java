package com.example.motorsur.model;

import java.util.Set;

public class Auto extends Vehiculo {

    private static final Set<String> COMBUSTIBLES_VALIDOS = Set.of("Bencina", "Diésel", "Eléctrico");

    private final int cantidadPuertas;
    private final String combustible;

    public Auto(String patente, String marca, String modelo,
                int anioFabricacion, int kilometraje, String estado,
                Propietario propietario, int cantidadPuertas, String combustible) {
        super(patente, marca, modelo, anioFabricacion, kilometraje, estado, propietario);
        if (cantidadPuertas < 2 || cantidadPuertas > 5) {
            throw new IllegalArgumentException("La cantidad de puertas de un auto debe estar entre 2 y 5.");
        }
        if (combustible == null || !COMBUSTIBLES_VALIDOS.contains(combustible.trim())) {
            throw new IllegalArgumentException("El combustible debe ser Bencina, Diésel o Eléctrico.");
        }
        this.cantidadPuertas = cantidadPuertas;
        this.combustible = combustible.trim();
    }

    public int getCantidadPuertas() {
        return cantidadPuertas;
    }

    public String getCombustible() {
        return combustible;
    }

    @Override
    public double calcularCostoMantencion() {
        double base = 90000;
        double recargoKm = (getKilometraje() / 10000.0) * 5000;
        double recargoCombustible = switch (combustible) {
            case "Diésel" -> 20000;
            case "Eléctrico" -> -15000;
            default -> 0;
        };
        return Math.max(40000, base + recargoKm + recargoCombustible);
    }
}