package com.example.motorsur.dao;

import com.example.motorsur.bbdd.ConexionBD;
import com.example.motorsur.bbdd.PersistenciaException;
import com.example.motorsur.model.Auto;
import com.example.motorsur.model.Camion;
import com.example.motorsur.model.Moto;
import com.example.motorsur.model.Propietario;
import com.example.motorsur.model.Vehiculo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

public class VehiculoDAOImpl implements VehiculoDAO {

    @Override
    public void insertar(Vehiculo vehiculo) throws PersistenciaException {
        if (vehiculo == null) {
            throw new IllegalArgumentException("El vehículo no puede ser nulo.");
        }

        String sqlPropietario = """
                INSERT INTO propietario (rut, nombre_completo, telefono)
                VALUES (?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    nombre_completo = VALUES(nombre_completo),
                    telefono = VALUES(telefono)
                """;

        String sqlVehiculo = """
                INSERT INTO vehiculo (patente, id_tipo, marca, modelo, anio_fabricacion, kilometraje, estado, propietario_rut)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionBD.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Propietario prop = vehiculo.getPropietario();
                try (PreparedStatement psProp = conn.prepareStatement(sqlPropietario)) {
                    psProp.setString(1, prop.getRut());
                    psProp.setString(2, prop.getNombreCompleto());
                    psProp.setString(3, prop.getTelefono());
                    psProp.executeUpdate();
                }

                int idTipo = obtenerIdTipo(conn, vehiculo);
                try (PreparedStatement psVeh = conn.prepareStatement(sqlVehiculo)) {
                    psVeh.setString(1, vehiculo.getPatente());
                    psVeh.setInt(2, idTipo);
                    psVeh.setString(3, vehiculo.getMarca());
                    psVeh.setString(4, vehiculo.getModelo());
                    psVeh.setInt(5, vehiculo.getAnioFabricacion());
                    psVeh.setInt(6, vehiculo.getKilometraje());
                    psVeh.setString(7, vehiculo.getEstado());
                    psVeh.setString(8, prop.getRut());
                    psVeh.executeUpdate();
                }

                insertarSubtipo(conn, vehiculo);
                conn.commit();
            } catch (SQLIntegrityConstraintViolationException e) {
                conn.rollback();
                throw new PersistenciaException("Ya existe un vehículo registrado con la patente " + vehiculo.getPatente() + ".", e);
            } catch (SQLException | PersistenciaException e) {
                conn.rollback();
                throw new PersistenciaException("No se pudo insertar el vehículo: " + e.getMessage(), e);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error de conexión al insertar vehículo: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Vehiculo vehiculo) throws PersistenciaException {
        if (vehiculo == null) {
            throw new IllegalArgumentException("El vehículo no puede ser nulo.");
        }

        String sqlPropietario = """
                INSERT INTO propietario (rut, nombre_completo, telefono)
                VALUES (?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    nombre_completo = VALUES(nombre_completo),
                    telefono = VALUES(telefono)
                """;

        String sqlVehiculo = """
                UPDATE vehiculo
                SET marca = ?, modelo = ?, anio_fabricacion = ?, kilometraje = ?, estado = ?, propietario_rut = ?
                WHERE patente = ?
                """;

        try (Connection conn = ConexionBD.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Propietario prop = vehiculo.getPropietario();
                try (PreparedStatement psProp = conn.prepareStatement(sqlPropietario)) {
                    psProp.setString(1, prop.getRut());
                    psProp.setString(2, prop.getNombreCompleto());
                    psProp.setString(3, prop.getTelefono());
                    psProp.executeUpdate();
                }

                try (PreparedStatement psVeh = conn.prepareStatement(sqlVehiculo)) {
                    psVeh.setString(1, vehiculo.getMarca());
                    psVeh.setString(2, vehiculo.getModelo());
                    psVeh.setInt(3, vehiculo.getAnioFabricacion());
                    psVeh.setInt(4, vehiculo.getKilometraje());
                    psVeh.setString(5, vehiculo.getEstado());
                    psVeh.setString(6, prop.getRut());
                    psVeh.setString(7, vehiculo.getPatente());
                    int filas = psVeh.executeUpdate();
                    if (filas == 0) {
                        throw new PersistenciaException("No existe un vehículo con patente " + vehiculo.getPatente() + ".");
                    }
                }

                actualizarSubtipo(conn, vehiculo);
                conn.commit();
            } catch (SQLException | PersistenciaException e) {
                conn.rollback();
                throw new PersistenciaException("No se pudo actualizar el vehículo: " + e.getMessage(), e);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error de conexión al actualizar vehículo: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminarPorPatente(String patente) throws PersistenciaException {
        if (patente == null || patente.isBlank()) {
            throw new IllegalArgumentException("La patente no puede estar vacía.");
        }
        String sql = "DELETE FROM vehiculo WHERE patente = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, patente.trim().toUpperCase());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró ningún vehículo con la patente " + patente + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el vehículo: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Vehiculo> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT v.patente, v.id_tipo, tv.nombre AS tipo_nombre,
                       v.marca, v.modelo, v.anio_fabricacion, v.kilometraje, v.estado,
                       v.propietario_rut, p.nombre_completo, p.telefono,
                       a.cantidad_puertas, a.combustible,
                       m.cilindrada, m.tipo_uso,
                       c.capacidad_carga, c.cantidad_ejes
                FROM vehiculo v
                INNER JOIN tipo_vehiculo tv ON v.id_tipo = tv.id_tipo
                INNER JOIN propietario p ON v.propietario_rut = p.rut
                LEFT JOIN auto a ON v.patente = a.patente
                LEFT JOIN moto m ON v.patente = m.patente
                LEFT JOIN camion c ON v.patente = c.patente
                ORDER BY v.patente
                """;

        List<Vehiculo> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Propietario prop = new Propietario(
                        rs.getString("propietario_rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")
                );

                String patente = rs.getString("patente");
                String marca = rs.getString("marca");
                String modelo = rs.getString("modelo");
                int anio = rs.getInt("anio_fabricacion");
                int km = rs.getInt("kilometraje");
                String estado = rs.getString("estado");
                String tipoNombre = rs.getString("tipo_nombre");

                if ("Auto".equalsIgnoreCase(tipoNombre)) {
                    lista.add(new Auto(patente, marca, modelo, anio, km, estado, prop,
                            rs.getInt("cantidad_puertas"), rs.getString("combustible")));
                } else if ("Moto".equalsIgnoreCase(tipoNombre)) {
                    lista.add(new Moto(patente, marca, modelo, anio, km, estado, prop,
                            rs.getInt("cilindrada"), rs.getString("tipo_uso")));
                } else if ("Camión".equalsIgnoreCase(tipoNombre) || "Camion".equalsIgnoreCase(tipoNombre)) {
                    lista.add(new Camion(patente, marca, modelo, anio, km, estado, prop,
                            rs.getDouble("capacidad_carga"), rs.getInt("cantidad_ejes")));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible leer los vehículos desde la base de datos: " + e.getMessage(), e);
        }
    }

    private int obtenerIdTipo(Connection conn, Vehiculo vehiculo) throws SQLException, PersistenciaException {
        String nombreTipo;
        if (vehiculo instanceof Auto) {
            nombreTipo = "Auto";
        } else if (vehiculo instanceof Moto) {
            nombreTipo = "Moto";
        } else if (vehiculo instanceof Camion) {
            nombreTipo = "Camión";
        } else {
            throw new PersistenciaException("Tipo de vehículo no soportado.");
        }

        String sql = "SELECT id_tipo FROM tipo_vehiculo WHERE nombre = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombreTipo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_tipo");
                }
            }
        }
        throw new PersistenciaException("No existe el tipo '" + nombreTipo + "' en la tabla tipo_vehiculo.");
    }

    private void insertarSubtipo(Connection conn, Vehiculo vehiculo) throws SQLException {
        if (vehiculo instanceof Auto auto) {
            String sql = "INSERT INTO auto (patente, cantidad_puertas, combustible) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, auto.getPatente());
                ps.setInt(2, auto.getCantidadPuertas());
                ps.setString(3, auto.getCombustible());
                ps.executeUpdate();
            }
        } else if (vehiculo instanceof Moto moto) {
            String sql = "INSERT INTO moto (patente, cilindrada, tipo_uso) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, moto.getPatente());
                ps.setInt(2, moto.getCilindrada());
                ps.setString(3, moto.getTipoUso());
                ps.executeUpdate();
            }
        } else if (vehiculo instanceof Camion camion) {
            String sql = "INSERT INTO camion (patente, capacidad_carga, cantidad_ejes) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, camion.getPatente());
                ps.setDouble(2, camion.getCapacidadCarga());
                ps.setInt(3, camion.getCantidadEjes());
                ps.executeUpdate();
            }
        }
    }

    private void actualizarSubtipo(Connection conn, Vehiculo vehiculo) throws SQLException {
        if (vehiculo instanceof Auto auto) {
            String sql = "UPDATE auto SET cantidad_puertas = ?, combustible = ? WHERE patente = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, auto.getCantidadPuertas());
                ps.setString(2, auto.getCombustible());
                ps.setString(3, auto.getPatente());
                ps.executeUpdate();
            }
        } else if (vehiculo instanceof Moto moto) {
            String sql = "UPDATE moto SET cilindrada = ?, tipo_uso = ? WHERE patente = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, moto.getCilindrada());
                ps.setString(2, moto.getTipoUso());
                ps.setString(3, moto.getPatente());
                ps.executeUpdate();
            }
        } else if (vehiculo instanceof Camion camion) {
            String sql = "UPDATE camion SET capacidad_carga = ?, cantidad_ejes = ? WHERE patente = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setDouble(1, camion.getCapacidadCarga());
                ps.setInt(2, camion.getCantidadEjes());
                ps.setString(3, camion.getPatente());
                ps.executeUpdate();
            }
        }
    }
}