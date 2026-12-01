/*
 * Ejemplo de integración del componente ut01login en una aplicación JavaFX.
 *
 * Al arrancar muestra el login. Cuando el usuario se valida se cierra el login
 * y se abre la ventana de la aplicación.
 *
 * Compilar (Linux, desde la raíz del repositorio):
 *   javac --module-path $FX --add-modules javafx.controls,javafx.fxml -cp ut01login.jar EjemploLauncher.java
 *
 * Ejecutar:
 *   java --module-path $FX --add-modules javafx.controls,javafx.fxml -cp ut01login.jar:. EjemploLauncher
 *
 * ($FX es la carpeta lib del SDK de JavaFX. En Windows el separador de -cp es ; en vez de :)
 */

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import ut01login.UT01Login;

public class EjemploLauncher extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // 1. Se crea el componente y se muestra el login
        UT01Login login = new UT01Login();
        login.login();

        // 2. Se escucha la propiedad isValidated: cuando pasa a true el usuario es correcto
        UT01Login.isValidated.addListener((obs, antes, ahora) -> {
            if (ahora) {
                UT01Login.login_stage.close();
                abrirMiAplicacion(stage);
            }
        });
    }

    // Aquí iría la ventana principal de tu aplicación
    private void abrirMiAplicacion(Stage stage) {
        Label mensaje = new Label("Hola, " + UT01Login.usuario + ". Has entrado en la aplicación.");
        StackPane raiz = new StackPane(mensaje);
        raiz.setPadding(new Insets(40));
        stage.setTitle("Mi aplicación");
        stage.setScene(new Scene(raiz));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
