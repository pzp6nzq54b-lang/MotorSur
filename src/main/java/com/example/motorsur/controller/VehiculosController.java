package com.example.motorsur.controller;

import com.example.motorsur.bbdd.PersistenciaException;
import com.example.motorsur.dao.VehiculoDAO;
import com.example.motorsur.model.Auto;
import com.example.motorsur.model.Camion;
import com.example.motorsur.model.Moto;
import com.example.motorsur.model.Propietario;
import com.example.motorsur.model.Vehiculo;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.text.NumberFormat;
import java.util.Locale;

public class VehiculosController {

    @FXML private ComboBox<String> cmbTipo;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private ComboBox<String> cmbCombustible;
    @FXML private ComboBox<String> cmbTipoUso;

    @FXML private TextField txtPatente;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtAnio;
    @FXML private TextField txtKilometraje;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombrePropietario;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtPuertas;
    @FXML private TextField txtCilindrada;
    @FXML private TextField txtEjes;
    @FXML private TextField txtCarga;

    @FXML private Button btnCrear;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnLimpiar;

    @FXML private Label lblMensaje;

    @FXML private TableView<Vehiculo> tblVehiculos;
    @FXML private TableColumn<Vehiculo, String> colPatente;
    @FXML private TableColumn<Vehiculo, String> colTipo;
    @FXML private TableColumn<Vehiculo, String> colMarca;
    @FXML private TableColumn<Vehiculo, String> colModelo;
    @FXML private TableColumn<Vehiculo, Integer> colAnio;
    @FXML private TableColumn<Vehiculo, Integer> colKilometraje;
    @FXML private TableColumn<Vehiculo, String> colEstado;
    @FXML private TableColumn<Vehiculo, String> colPropietario;
    @FXML private TableColumn<Vehiculo, Double> colMantencion;

    private VehiculoDAO dao;

    public void setDao(VehiculoDAO dao) {
        this.dao = dao;
        refrescarTabla();
    }

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("Auto", "Moto", "Camión"));
        cmbEstado.setItems(FXCollections.observableArrayList("Disponible", "En mantención", "Arrendado"));
        cmbCombustible.setItems(FXCollections.observableArrayList("Bencina", "Diésel", "Eléctrico"));
        cmbTipoUso.setItems(FXCollections.observableArrayList("Urbana", "Deportiva", "Todoterreno"));

        configurarColumnas();
        actualizarCamposPorTipo(null);

        cmbTipo.valueProperty().addListener((obs, oldVal, newVal) -> actualizarCamposPorTipo(newVal));

        btnCrear.setOnAction(event -> agregarVehiculo());
        btnEditar.setOnAction(event -> editarVehiculo());
        btnEliminar.setOnAction(event -> eliminarVehiculo());
        btnLimpiar.setOnAction(event -> {
            tblVehiculos.getSelectionModel().clearSelection();
            limpiarCampos();
            limpiarMensaje();
        });

        tblVehiculos.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                cargarEnFormulario(newSel);
            }
        });
    }

    private void actualizarCamposPorTipo(String tipo) {
        String normalizado = tipo == null ? "" : tipo.trim();
        boolean esAuto = "Auto".equalsIgnoreCase(normalizado);
        boolean esMoto = "Moto".equalsIgnoreCase(normalizado);
        boolean esCamion = "Camión".equalsIgnoreCase(normalizado) || "Camion".equalsIgnoreCase(normalizado);

        txtPuertas.setDisable(!esAuto);
        cmbCombustible.setDisable(!esAuto);
        if (!esAuto) {
            txtPuertas.clear();
            cmbCombustible.setValue(null);
        }

        txtCilindrada.setDisable(!esMoto);
        cmbTipoUso.setDisable(!esMoto);
        if (!esMoto) {
            txtCilindrada.clear();
            cmbTipoUso.setValue(null);
        }

        txtEjes.setDisable(!esCamion);
        txtCarga.setDisable(!esCamion);
        if (!esCamion) {
            txtEjes.clear();
            txtCarga.clear();
        }
    }

    private void configurarColumnas() {
        colPatente.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPatente()));
        colTipo.setCellValueFactory(data -> new SimpleStringProperty(obtenerNombreTipo(data.getValue())));
        colMarca.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getMarca()));
        colModelo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getModelo()));
        colAnio.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getAnioFabricacion()).asObject());
        colKilometraje.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getKilometraje()).asObject());
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado()));
        colPropietario.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getPropietario() != null ? data.getValue().getPropietario().getNombreCompleto() : ""
        ));
        colMantencion.setCellValueFactory(data ->
                new SimpleDoubleProperty(data.getValue().calcularCostoMantencion()).asObject()
        );
    }

    private void agregarVehiculo() {
        if (!hayDao()) {
            return;
        }
        if (tblVehiculos.getSelectionModel().getSelectedItem() != null) {
            mostrarError("Hay un vehículo seleccionado: presione LIMPIAR para registrar uno nuevo o EDITAR para guardar cambios.");
            return;
        }

        try {
            String tipo = cmbTipo.getValue();
            if (tipo == null || tipo.isBlank()) {
                mostrarError("Debe seleccionar un tipo de vehículo.");
                return;
            }

            String patente = textoLimpio(txtPatente).toUpperCase();
            String marca = textoLimpio(txtMarca);
            String modelo = textoLimpio(txtModelo);
            String estado = cmbEstado.getValue() == null ? "" : cmbEstado.getValue().trim();
            String rut = textoLimpio(txtRut);
            String nombrePropietario = textoLimpio(txtNombrePropietario);
            String telefono = textoLimpio(txtTelefono);

            if (patente.isEmpty() || marca.isEmpty() || modelo.isEmpty() || estado.isEmpty()
                    || rut.isEmpty() || nombrePropietario.isEmpty() || telefono.isEmpty()) {
                mostrarError("Complete todos los campos obligatorios del vehículo y del propietario.");
                return;
            }

            int anio;
            int kilometraje;
            try {
                anio = Integer.parseInt(textoLimpio(txtAnio).replace(".", ""));
            } catch (Exception e) {
                mostrarError("Año debe ser un número entero válido.");
                return;
            }
            try {
                kilometraje = Integer.parseInt(textoLimpio(txtKilometraje).replace(".", ""));
            } catch (Exception e) {
                mostrarError("Kilometraje debe ser un número entero válido (sin letras ni símbolos).");
                return;
            }

            Propietario propietario = new Propietario(rut, nombrePropietario, telefono);
            Vehiculo vehiculo;

            switch (tipo) {
                case "Auto" -> {
                    String combustible = cmbCombustible.getValue() == null ? "" : cmbCombustible.getValue().trim();
                    if (combustible.isEmpty()) {
                        mostrarError("Debe seleccionar un tipo de combustible.");
                        return;
                    }
                    int puertas;
                    try {
                        puertas = Integer.parseInt(textoLimpio(txtPuertas).replace(".", ""));
                    } catch (Exception e) {
                        mostrarError("Cantidad de puertas debe ser un número entero válido.");
                        return;
                    }
                    vehiculo = new Auto(patente, marca, modelo, anio, kilometraje, estado, propietario, puertas, combustible);
                }
                case "Moto" -> {
                    String tipoUso = cmbTipoUso.getValue() == null ? "" : cmbTipoUso.getValue().trim();
                    if (tipoUso.isEmpty()) {
                        mostrarError("Debe seleccionar el tipo de uso de la moto.");
                        return;
                    }
                    int cilindrada;
                    try {
                        cilindrada = Integer.parseInt(textoLimpio(txtCilindrada).replace(".", ""));
                    } catch (Exception e) {
                        mostrarError("Cilindrada debe ser un número entero válido.");
                        return;
                    }
                    vehiculo = new Moto(patente, marca, modelo, anio, kilometraje, estado, propietario, cilindrada, tipoUso);
                }
                case "Camión", "Camion" -> {
                    int ejes;
                    double carga;
                    try {
                        ejes = Integer.parseInt(textoLimpio(txtEjes).replace(".", ""));
                    } catch (Exception e) {
                        mostrarError("Cantidad de ejes debe ser un número entero válido.");
                        return;
                    }
                    try {
                        carga = Double.parseDouble(textoLimpio(txtCarga).replace(",", "."));
                    } catch (Exception e) {
                        mostrarError("Capacidad de carga debe ser un número válido.");
                        return;
                    }
                    vehiculo = new Camion(patente, marca, modelo, anio, kilometraje, estado, propietario, carga, ejes);
                }
                default -> {
                    mostrarError("Tipo de vehículo no reconocido: " + tipo);
                    return;
                }
            }

            dao.insertar(vehiculo);
            ObservableList<Vehiculo> datos = FXCollections.observableArrayList(dao.obtenerTodos());
            tblVehiculos.setItems(datos);

            Vehiculo insertado = datos.stream()
                    .filter(v -> v.getPatente().equalsIgnoreCase(vehiculo.getPatente()))
                    .findFirst()
                    .orElse(vehiculo);
            tblVehiculos.scrollTo(insertado);
            tblVehiculos.getSelectionModel().clearSelection();

            limpiarCampos();
            mostrarExito(describir(vehiculo) + " agregado correctamente. Costo mantención: "
                    + formatearPesos(vehiculo.calcularCostoMantencion()) + ".");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void editarVehiculo() {
        if (!hayDao()) {
            return;
        }
        Vehiculo seleccionado = tblVehiculos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un vehículo de la tabla para editar.");
            return;
        }
        try {
            String patente = seleccionado.getPatente();
            String marca = textoLimpio(txtMarca);
            String modelo = textoLimpio(txtModelo);
            String estado = cmbEstado.getValue() == null ? "" : cmbEstado.getValue().trim();
            String rut = textoLimpio(txtRut);
            String nombrePropietario = textoLimpio(txtNombrePropietario);
            String telefono = textoLimpio(txtTelefono);
            int anio = Integer.parseInt(textoLimpio(txtAnio).replace(".", ""));
            int kilometraje = Integer.parseInt(textoLimpio(txtKilometraje).replace(".", ""));

            Propietario propietario = new Propietario(rut, nombrePropietario, telefono);
            Vehiculo actualizado;

            if (seleccionado instanceof Auto) {
                int puertas = Integer.parseInt(textoLimpio(txtPuertas).replace(".", ""));
                String combustible = cmbCombustible.getValue() == null ? "" : cmbCombustible.getValue().trim();
                actualizado = new Auto(patente, marca, modelo, anio, kilometraje, estado, propietario, puertas, combustible);
            } else if (seleccionado instanceof Moto) {
                int cilindrada = Integer.parseInt(textoLimpio(txtCilindrada).replace(".", ""));
                String tipoUso = cmbTipoUso.getValue() == null ? "" : cmbTipoUso.getValue().trim();
                actualizado = new Moto(patente, marca, modelo, anio, kilometraje, estado, propietario, cilindrada, tipoUso);
            } else if (seleccionado instanceof Camion) {
                int ejes = Integer.parseInt(textoLimpio(txtEjes).replace(".", ""));
                double carga = Double.parseDouble(textoLimpio(txtCarga).replace(",", "."));
                actualizado = new Camion(patente, marca, modelo, anio, kilometraje, estado, propietario, carga, ejes);
            } else {
                mostrarError("Tipo de vehículo no soportado para edición.");
                return;
            }

            dao.actualizar(actualizado);
            refrescarTabla();
            tblVehiculos.getSelectionModel().clearSelection();
            limpiarCampos();
            mostrarExito(describir(actualizado) + " actualizado correctamente.");
        } catch (NumberFormatException e) {
            mostrarError("Verifique que los campos numéricos tengan valores válidos.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void eliminarVehiculo() {
        if (!hayDao()) {
            return;
        }
        Vehiculo seleccionado = tblVehiculos.getSelectionModel().getSelectedItem();
        String patenteObjetivo = seleccionado != null
                ? seleccionado.getPatente()
                : textoLimpio(txtPatente).toUpperCase();

        if (patenteObjetivo.isEmpty()) {
            mostrarError("Seleccione un vehículo de la tabla o ingrese una patente para eliminar.");
            return;
        }

        try {
            dao.eliminarPorPatente(patenteObjetivo);
            refrescarTabla();
            tblVehiculos.getSelectionModel().clearSelection();
            limpiarCampos();
            mostrarExito("Vehículo con patente " + patenteObjetivo + " eliminado correctamente.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void refrescarTabla() {
        if (!hayDao()) {
            tblVehiculos.getItems().clear();
            return;
        }
        try {
            tblVehiculos.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
        } catch (PersistenciaException e) {
            tblVehiculos.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private void cargarEnFormulario(Vehiculo v) {
        txtPatente.setText(v.getPatente());
        txtPatente.setDisable(true);

        txtMarca.setText(v.getMarca());
        txtModelo.setText(v.getModelo());
        txtAnio.setText(String.valueOf(v.getAnioFabricacion()));
        txtKilometraje.setText(String.valueOf(v.getKilometraje()));
        cmbEstado.setValue(v.getEstado());

        if (v.getPropietario() != null) {
            txtRut.setText(v.getPropietario().getRut());
            txtNombrePropietario.setText(v.getPropietario().getNombreCompleto());
            txtTelefono.setText(v.getPropietario().getTelefono());
        }

        String tipoNombre = obtenerNombreTipo(v);
        cmbTipo.setValue(tipoNombre);
        cmbTipo.setDisable(true);
        actualizarCamposPorTipo(tipoNombre);

        if (v instanceof Auto auto) {
            txtPuertas.setText(String.valueOf(auto.getCantidadPuertas()));
            cmbCombustible.setValue(auto.getCombustible());
        } else if (v instanceof Moto moto) {
            txtCilindrada.setText(String.valueOf(moto.getCilindrada()));
            cmbTipoUso.setValue(moto.getTipoUso());
        } else if (v instanceof Camion camion) {
            txtEjes.setText(String.valueOf(camion.getCantidadEjes()));
            txtCarga.setText(String.valueOf(camion.getCapacidadCarga()));
        }
    }

    private void limpiarCampos() {
        txtPatente.setDisable(false);
        cmbTipo.setDisable(false);
        cmbTipo.setValue(null);
        cmbEstado.setValue(null);
        txtPatente.clear();
        txtMarca.clear();
        txtModelo.clear();
        txtAnio.clear();
        txtKilometraje.clear();
        txtRut.clear();
        txtNombrePropietario.clear();
        txtTelefono.clear();
        actualizarCamposPorTipo(null);
    }

    private String textoLimpio(TextField campo) {
        return campo == null || campo.getText() == null ? "" : campo.getText().trim();
    }

    private String obtenerNombreTipo(Vehiculo v) {
        if (v instanceof Auto) return "Auto";
        if (v instanceof Moto) return "Moto";
        if (v instanceof Camion) return "Camión";
        return "Vehículo";
    }

    private String describir(Vehiculo v) {
        return obtenerNombreTipo(v) + " [" + v.getPatente() + "] " + v.getMarca() + " " + v.getModelo();
    }

    private String formatearPesos(double monto) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));
        nf.setMaximumFractionDigits(0);
        return nf.format(monto);
    }

    private boolean hayDao() {
        if (dao == null) {
            mostrarError("No se ha configurado el acceso a datos (DAO).");
            return false;
        }
        return true;
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #b91c1c; -fx-background-color: #fee2e2; -fx-padding: 8 12;");
        lblMensaje.setText(mensaje);
    }

    private void mostrarExito(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #166534; -fx-background-color: #dcfce7; -fx-padding: 8 12;");
        lblMensaje.setText(mensaje);
    }

    private void limpiarMensaje() {
        lblMensaje.setStyle("");
        lblMensaje.setText("");
    }
}