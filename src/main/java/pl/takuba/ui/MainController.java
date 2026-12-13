package pl.takuba.ui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import java.io.IOException;


public class MainController {

    @FXML
    private StackPane contentArea;
    @FXML
    private Button dashboardButton;
    @FXML
    private Button osintButton;
    @FXML
    private Button networkingButton;
    @FXML
    private Button localButton;
    @FXML
    private Button settingsButton;
    @FXML
    private Button utilitiesButton;

    @FXML
    private void initialize(){
        showView("Dashboard");
        setActiveButton(dashboardButton);
    }
    @FXML
    private void showDashboard(ActionEvent event){
        showView("Dashboard");
        setActiveButton(dashboardButton);
    }
    @FXML
    private void showOsint(ActionEvent event){
        showView("OSINT");
        setActiveButton(osintButton);

    }
    @FXML
    private void showNetworking(ActionEvent event){
        showView("Networking");
        setActiveButton(networkingButton);

    }
    @FXML
    private void showLocal(ActionEvent event){
        showView("Local");
        setActiveButton(localButton);
    }
    @FXML
    private void showSettings(ActionEvent event){
        showView("Settings");
        setActiveButton(settingsButton);
    }
    @FXML
    private void showUtilites(ActionEvent event){
        showView("Utilities");
        setActiveButton(utilitiesButton);

    }
    private void showView(String viewName) {
        try {
            String path = switch (viewName) {
                case "Dashboard" -> "/dashboard.fxml";
                case "OSINT" -> "/osint-view.fxml";
                case "Utilities" -> "/utilities-view.fxml";
                case "Networking" -> "/networking-view.fxml";
                case "Local" -> "/local-view.fxml";
                case "Settings" -> "/settings-view.fxml";

                default -> null;
            };
            if (path == null) {
                contentArea.getChildren().setAll(new Label(viewName));
                return;
            }
            Parent view = FXMLLoader.load(
                    getClass().getResource(path)
            );
            contentArea.getChildren().setAll(view);
        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
        }
    }


    private void setActiveButton(Button activeButton){
        Button[] buttons = {dashboardButton, osintButton, networkingButton,utilitiesButton, localButton, settingsButton};

        for(Button button: buttons){
             button.getStyleClass().remove("nav-button-active");
        }
        activeButton.getStyleClass().add("nav-button-active");



    }




}