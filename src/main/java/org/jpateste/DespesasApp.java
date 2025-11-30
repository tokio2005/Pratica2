package org.jpateste;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.VBox; // Usaremos VBox, conforme o FXML sugerido
import javafx.stage.Stage;

import java.io.IOException;

public class DespesasApp extends Application {

    @Override
    public void start(Stage primaryStage) throws IOException {
        // 1. CARREGA O FXML CORRETO
        // Assume que DespesasView.fxml está na pasta 'resources' (classpath)
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/jpateste/DespesasView.fxml"));

        // Se o FXML estiver na mesma pasta (org.jpateste) que esta classe:
        // FXMLLoader loader = new FXMLLoader(DespesasApp.class.getResource("DespesasView.fxml"));

        VBox root = loader.load();

        Scene scene = new Scene(root, 800, 650); // Tamanho ajustado para a tabela
        primaryStage.setTitle("Controle de Despesas Pessoais (CSV)");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}