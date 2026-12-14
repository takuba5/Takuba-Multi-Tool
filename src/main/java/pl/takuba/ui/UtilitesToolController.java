package pl.takuba.ui;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;

import javafx.scene.control.*;
import pl.takuba.modules.osint.OsintTool;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
import pl.takuba.modules.utilities.UtilitiesTool;

import java.io.IOException;


public class UtilitesToolController {
    @FXML
    private Label titleLabel;

    @FXML
    private Label descriptionLabel;

    @FXML
    private Label inputLabel;

    @FXML
    private TextField inputField;

    @FXML
    private Button runButton;

    @FXML
    private TextArea resultArea;
    private UtilitiesTool currentTool;


    public void setTool(UtilitiesTool tool){
        currentTool =tool;
        titleLabel.setText(tool.getName());
        descriptionLabel.setText(tool.getDescription());
        inputLabel.setText(tool.getInputLabel());


    }
    @FXML
    private void runTool(ActionEvent event) {
        String text = inputField.getText();
        runButton.setDisable(true);
        resultArea.setText("Loading...");

        new Thread(() -> {
            String result;
            try {
                result = currentTool.execute(text);
            } catch (Exception e) {
                result = "Error: " + e.getMessage();
            }

            String finalResult = result;
            Platform.runLater(() -> {
                resultArea.setText(finalResult);
                runButton.setDisable(false);
            });
        }).start();
    }

    @FXML
    private void goBack(ActionEvent event) throws IOException {
        Parent view = FXMLLoader.load(
                getClass().getResource("/utilities-view.fxml")
        );

        StackPane contentArea = (StackPane) titleLabel.getScene()
                .getRoot()
                .lookup("#contentArea");

        contentArea.getChildren().setAll(view);
    }

}