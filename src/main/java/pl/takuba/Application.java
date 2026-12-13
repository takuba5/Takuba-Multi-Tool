package pl.takuba;

import javafx.stage.Stage;

import java.util.Scanner;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import pl.takuba.ui.ThemeManager;

public class Application extends javafx.application.Application{



    @Override
    public void start(Stage stage) throws Exception {

        Parent root = FXMLLoader.load(getClass().getResource("/main-view.fxml"));
        Scene scene = new Scene(root, 1200, 750);

        scene.getStylesheets().add(
                getClass().getResource("/main.css").toExternalForm());
        scene.getRoot().setStyle("-accent: Cyan;");

        ThemeManager.apply(scene, ThemeManager.current());

        stage.setScene(scene);
        stage.show();
    }
}