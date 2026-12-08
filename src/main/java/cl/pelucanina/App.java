package cl.pelucanina;

import cl.pelucanina.controller.PrincipalController;
import cl.pelucanina.dao.DuenioDAOImpl;
import cl.pelucanina.dao.PerroDAOImpl;
import cl.pelucanina.repository.PerroRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    @Override
    public void start(Stage escenario) throws IOException {
        // Aquí se eligen las implementaciones concretas del DAO y se entregan al Repository
        PerroRepository repositorio = new PerroRepository(new PerroDAOImpl(), new DuenioDAOImpl());

        FXMLLoader cargador = new FXMLLoader(App.class.getResource("/cl/pelucanina/view/principal.fxml"));
        Parent raiz = cargador.load();
        PrincipalController controlador = cargador.getController();
        controlador.setRepositorio(repositorio);

        escenario.setTitle("PeluCanina - Peluquería Canina");
        escenario.setScene(new Scene(raiz));
        escenario.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
