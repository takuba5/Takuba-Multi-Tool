package pl.takuba;

import javafx.stage.Stage;
import pl.takuba.modules.osint.OsintMenu;

import java.util.Scanner;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;

public class Application extends javafx.application.Application{
    private final Scanner scanner= new Scanner(System.in);



    public void menu(){
        System.out.println("====================================");
        System.out.println("         TAKUBA MULTI TOOL          ");
        System.out.println("====================================");
        boolean running = true;

        while (running){
            running = choice();
        }

    }

    private boolean choice(){

        System.out.println("[1] OSINT");
        System.out.println("[2] NETWORKING");
        System.out.println("[3] LOCAL");
        System.out.println("[help] Help");
        System.out.println("[exit] Exit");

        String choice;

        System.out.print("Takuba > ");
        choice = scanner.nextLine().trim().toLowerCase();

        switch (choice){
            case "1":
                System.out.println("OSINT selected");
                OsintMenu osintMenu = new OsintMenu();
                osintMenu.menu();

                return true;

            case "2":
                System.out.println("NETWORKING selected");
                return true;

            case "3":
                System.out.println("LOCAL selected");
                return true;

            case "help":
                System.out.println("Help selected");
                return true;

            case "exit":
                System.out.println("Exiting");
                return false;


            default:
                System.out.println("Invalid option");
                return true;


        }

    }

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