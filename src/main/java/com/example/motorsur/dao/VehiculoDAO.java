package com.example.motorsur.dao;

import com.example.motorsur.bbdd.PersistenciaException;
import com.example.motorsur.model.Vehiculo;

import java.util.List;

public interface VehiculoDAO {

    List<Vehiculo> obtenerTodos() throws PersistenciaException;

    void insertar(Vehiculo vehiculo) throws PersistenciaException;

    void actualizar(Vehiculo vehiculo) throws PersistenciaException;

    void eliminarPorPatente(String patente) throws PersistenciaException;
}