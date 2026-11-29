package pl.takuba.ui;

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
import pl.takuba.modules.utilities.UtilitiesTool;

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

    public void setTool(NetworkingTool tool){
        currentTool =tool;
        titleLabel.setText(tool.getName());
        descriptionLabel.setText(tool.getDescription());
        inputLabel.setText(tool.getInputLabel());


    }
    @FXML
    private void runTool(ActionEvent event){
        String text =  inputField.getText();

        resultArea.setText(currentTool.execute(text));
        inputField.clear();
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