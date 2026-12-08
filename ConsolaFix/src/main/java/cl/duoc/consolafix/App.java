package cl.duoc.consolafix;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Carga la ventana principal definida en view/main-view.fxml. */
public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("/cl/duoc/consolafix/view/main-view.fxml"));
        Scene scene = new Scene(loader.load());
        stage.setTitle("ConsolaFix — Gestión de reparaciones y mantenimiento");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}