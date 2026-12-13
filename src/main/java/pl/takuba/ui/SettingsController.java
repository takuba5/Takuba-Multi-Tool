package pl.takuba.ui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;


import java.awt.*;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import javafx.fxml.Initializable;

public class SettingsController {
    @FXML
    private VBox settingsRoot;

    @FXML
    private Label titleLabel;
    @FXML
    private ChoiceBox<String> themeChoice;
    @FXML
    private void openCredits() throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/credits-view.fxml"));

        Parent root = loader.load();

        StackPane contentArea = (StackPane) settingsRoot.getParent();
        contentArea.getChildren().setAll(root);
    }
    @FXML
    private void openGitHubRepository(){
        try {
            Desktop.getDesktop().browse(
                    new URI("https://github.com/takuba5/Takuba-Multi-Tool")
            );
        } catch (IOException | URISyntaxException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void goBack(ActionEvent event) throws IOException {
        Parent view = FXMLLoader.load(
                getClass().getResource("/settings-view.fxml")
        );

        StackPane contentArea = (StackPane) titleLabel.getScene()
                .getRoot()
                .lookup("#contentArea");

        contentArea.getChildren().setAll(view);
    }

    @FXML
    public void initialize() {
        if (themeChoice == null) return;

        themeChoice.getItems().addAll(ThemeManager.THEMES.keySet());
        themeChoice.setValue(ThemeManager.current());
    }

    @FXML
    private void applyTheme() {
        String selected = themeChoice.getValue();
        Scene scene = settingsRoot.getScene();

        if (selected == null || scene == null) return;
        ThemeManager.apply(scene, selected);
    }
}