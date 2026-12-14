package pl.takuba.ui;

import javafx.application.Platform;
import pl.takuba.modules.networking.tools.TcpListener;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import pl.takuba.modules.networking.NetworkingTool;


import java.io.IOException;

public class NetworkingToolController {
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
    private NetworkingTool currentTool;

    public void setTool(NetworkingTool tool) {
        currentTool = tool;

        titleLabel.setText(tool.getName());
        descriptionLabel.setText(tool.getDescription());
        inputLabel.setText(tool.getInputLabel());

        if (tool instanceof TcpListener tcpListener) {
            tcpListener.setOutputCallback(message ->
                    Platform.runLater(() ->
                            resultArea.appendText(message + "\n")
                    )
            );
        }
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
                getClass().getResource("/networking-view.fxml")
        );

        StackPane contentArea = (StackPane) titleLabel.getScene()
                .getRoot()
                .lookup("#contentArea");

        contentArea.getChildren().setAll(view);
    }
}