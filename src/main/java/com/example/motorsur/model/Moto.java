package com.example.motorsur.model;

import java.util.Set;

public class Moto extends Vehiculo {

    private static final Set<String> USOS_VALIDOS = Set.of("Urbana", "Deportiva", "Todoterreno");

    private final int cilindrada;
    private final String tipoUso;

    public Moto(String patente, String marca, String modelo,
                int anioFabricacion, int kilometraje, String estado,
                Propietario propietario, int cilindrada, String tipoUso) {
        super(patente, marca, modelo, anioFabricacion, kilometraje, estado, propietario);
        if (cilindrada < 50 || cilindrada > 2000) {
            throw new IllegalArgumentException("La cilindrada de la moto debe estar entre 50 y 2000 cc.");
        }
        if (tipoUso == null || !USOS_VALIDOS.contains(tipoUso.trim())) {
            throw new IllegalArgumentException("El tipo de uso debe ser Urbana, Deportiva o Todoterreno.");
        }
        this.cilindrada = cilindrada;
        this.tipoUso = tipoUso.trim();
    }

    public int getCilindrada() {
        return cilindrada;
    }

    public String getTipoUso() {
        return tipoUso;
    }

    @Override
    public double calcularCostoMantencion() {
        double base = 50000;
        double recargoCilindrada = cilindrada * 40.0;
        double recargoKm = (getKilometraje() / 5000.0) * 3000;
        return base + recargoCilindrada + recargoKm;
    }
}