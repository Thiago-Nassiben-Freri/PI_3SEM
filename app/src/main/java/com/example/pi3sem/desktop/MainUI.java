package com.example.pi3sem.desktop;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.stage.Stage;

/**
 * Inicializa e inicia a interface gráfica desktop do PetVax.
 */
public class MainUI extends Application{
    
    @Override 
    public void start(Stage stage) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("/fxml/login.fxml"));
        stage.setTitle("PetVax");
        stage.setScene(Tema.criarCena(root, 1200, 700));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }

}
