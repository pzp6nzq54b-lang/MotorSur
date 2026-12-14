package com.example.motorsur.model;

public class Camion extends Vehiculo {

    private final double capacidadCarga;
    private final int cantidadEjes;

    public Camion(String patente, String marca, String modelo,
                  int anioFabricacion, int kilometraje, String estado,
                  Propietario propietario, double capacidadCarga, int cantidadEjes) {
        super(patente, marca, modelo, anioFabricacion, kilometraje, estado, propietario);
        if (capacidadCarga <= 0 || capacidadCarga > 45) {
            throw new IllegalArgumentException("La capacidad de carga debe ser mayor a 0 y hasta 45 toneladas.");
        }
        if (cantidadEjes < 2 || cantidadEjes > 9) {
            throw new IllegalArgumentException("La cantidad de ejes del camión debe estar entre 2 y 9.");
        }
        this.capacidadCarga = capacidadCarga;
        this.cantidadEjes = cantidadEjes;
    }

    public double getCapacidadCarga() {
        return capacidadCarga;
    }

    public int getCantidadEjes() {
        return cantidadEjes;
    }

    @Override
    public double calcularCostoMantencion() {
        double base = 180000;
        double recargoEjes = cantidadEjes * 25000.0;
        double recargoCarga = capacidadCarga * 4000.0;
        return base + recargoEjes + recargoCarga;
    }
}