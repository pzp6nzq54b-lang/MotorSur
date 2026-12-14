package com.example.motorsur.model;

/**
 * Comportamiento de los productos que pueden venderse con envoltorio de regalo.
 */
public interface Cotizable {

    boolean isEnvoltorioRegalo();

    void setEnvoltorioRegalo(boolean envoltorioRegalo);

    double calcularCostoMantencion(double porcentajeDescuento);

    /** @return costo estimado de mantención del vehículo, en pesos. */
    double calcularCostoMantencion();
}
