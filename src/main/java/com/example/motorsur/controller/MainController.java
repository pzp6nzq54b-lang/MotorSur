package com.example.motorsur.controller;

import com.example.motorsur.dao.VehiculoDAOImpl;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.BorderPane;

import java.io.IOException;

public class MainController {

    @FXML private BorderPane rootPane;
    @FXML private MenuItem menuVehiculos;
    @FXML private MenuItem menuSalir;

    @FXML
    public void initialize() {
        menuVehiculos.setOnAction(event -> abrirVehiculos());
        menuSalir.setOnAction(event -> Platform.exit());
        abrirVehiculos();
    }

    @FXML
    private void abrirVehiculos() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/motorsur/view/vehiculos-view.fxml")
            );
            Parent vista = loader.load();
            VehiculosController controller = loader.getController();
            controller.setDao(new VehiculoDAOImpl());
            rootPane.setCenter(vista);
        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error de carga");
            alert.setHeaderText("No se pudo abrir la vista de vehículos");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }
}