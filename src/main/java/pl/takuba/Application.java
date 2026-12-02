package pl.takuba;

import javafx.stage.Stage;

import java.util.Scanner;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;

public class Application extends javafx.application.Application{
    private final Scanner scanner= new Scanner(System.in);


    @Override
    public void start(Stage stage) throws Exception {

        Parent root = FXMLLoader.load(getClass().getResource("/main-view.fxml"));
        Scene scene = new Scene(root, 1200, 750);
        stage.setScene(scene);
        stage.show();

        stage.setMinWidth(1000);
        stage.setMinHeight(650);
        stage.setResizable(true);
        stage.centerOnScreen();
    }
}