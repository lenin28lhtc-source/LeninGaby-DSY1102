package cl.cafeteria.cafeterias;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.IOException;


public class HelloApplication extends Application {

    public void start(Stage stage) throws Exception {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/vista/pedido_vista.fxml"));
        Parent root = fxmlLoader.load(); // Cargar el nodo raíz

        Scene scene = new Scene(root, 1180, 720);

        scene.getStylesheets().add(getClass().getResource("/vista/estilos.css").toExternalForm());

        stage.setTitle("Café Express - Punto de Venta");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setMaximized(true);
        stage.setScene(scene);
        stage.show();
    }

}