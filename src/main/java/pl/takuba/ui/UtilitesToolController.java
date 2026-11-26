package pl.takuba.ui;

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
    private void runTool(ActionEvent event){
        String text =  inputField.getText();

        resultArea.setText(currentTool.execute(text));
        inputField.clear();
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