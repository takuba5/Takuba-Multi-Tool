package pl.takuba.ui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;

import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import pl.takuba.modules.osint.tools.DnsLookup;
import pl.takuba.modules.utilities.tools.*;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
import java.io.IOException;


public class UtilitiesController {
    @FXML
    private VBox utilitiesRoot;
    private StackPane contentArea;

    @FXML
    private void openPasswordStrengthChecker() throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/utilities-tool-view.fxml"));

        Parent root = loader.load();

        UtilitesToolController controller = loader.getController();
        controller.setTool(new PasswordStrengthChecker());

        StackPane contentArea = (StackPane) utilitiesRoot.getParent();
        contentArea.getChildren().setAll(root);
    }


    public void setContentArea(StackPane contentArea) {
        this.contentArea = contentArea;
    }

    @FXML
    private void openBase64Encoder()throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/utilities-tool-view.fxml"));

        Parent root = loader.load();

        UtilitesToolController controller = loader.getController();
        controller.setTool(new Base64Encoder());

        StackPane contentArea = (StackPane) utilitiesRoot.getParent();
        contentArea.getChildren().setAll(root);
    }
    @FXML
    private void openBase64Decoder() throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/utilities-tool-view.fxml"));

        Parent root = loader.load();

        UtilitesToolController controller = loader.getController();
        controller.setTool(new Base64Decoder());

        StackPane contentArea = (StackPane) utilitiesRoot.getParent();
        contentArea.getChildren().setAll(root);

    }
    @FXML
    private void openSHA256HashGenerator() throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/utilities-tool-view.fxml"));

        Parent root = loader.load();

        UtilitesToolController controller = loader.getController();
        controller.setTool(new SHA256HashGenerator());

        StackPane contentArea = (StackPane) utilitiesRoot.getParent();
        contentArea.getChildren().setAll(root);
    }
    @FXML
    private void openHexEncoder() throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/utilities-tool-view.fxml"));

        Parent root = loader.load();

        UtilitesToolController controller = loader.getController();
        controller.setTool(new HexEncoder());

        StackPane contentArea = (StackPane) utilitiesRoot.getParent();
        contentArea.getChildren().setAll(root);
    }
    @FXML
    private void openHexDecoder() throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/utilities-tool-view.fxml"));

        Parent root = loader.load();

        UtilitesToolController controller = loader.getController();
        controller.setTool(new HexDecoder());

        StackPane contentArea = (StackPane) utilitiesRoot.getParent();
        contentArea.getChildren().setAll(root);
    }
    @FXML
    private void openJsonFormatter() throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/utilities-tool-view.fxml"));

        Parent root = loader.load();

        UtilitesToolController controller = loader.getController();
        controller.setTool(new JsonFormatter());

        StackPane contentArea = (StackPane) utilitiesRoot.getParent();
        contentArea.getChildren().setAll(root);
    }

    @FXML
    private void openCustomIdGenerator() throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/utilities-tool-view.fxml"));

        Parent root = loader.load();

        UtilitesToolController controller = loader.getController();
        controller.setTool(new CustomIdGenerator());

        StackPane contentArea = (StackPane) utilitiesRoot.getParent();
        contentArea.getChildren().setAll(root);
    }
    @FXML
    private void openTextStatisticsTool() throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/utilities-tool-view.fxml"));

        Parent root = loader.load();

        UtilitesToolController controller = loader.getController();
        controller.setTool(new TextStatisticsTool());

        StackPane contentArea = (StackPane) utilitiesRoot.getParent();
        contentArea.getChildren().setAll(root);
    }
    @FXML
    private void openReverseString() throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/utilities-tool-view.fxml"));

        Parent root = loader.load();

        UtilitesToolController controller = loader.getController();
        controller.setTool(new ReverseString());

        StackPane contentArea = (StackPane) utilitiesRoot.getParent();
        contentArea.getChildren().setAll(root);
    }
    @FXML
    private void openBinaryEncoder() throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/utilities-tool-view.fxml"));

        Parent root = loader.load();

        UtilitesToolController controller = loader.getController();
        controller.setTool(new BinaryEncoder());

        StackPane contentArea = (StackPane) utilitiesRoot.getParent();
        contentArea.getChildren().setAll(root);
    }

    @FXML
    private void openBinaryDecoder() throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/utilities-tool-view.fxml"));

        Parent root = loader.load();

        UtilitesToolController controller = loader.getController();
        controller.setTool(new BinaryDecoder());

        StackPane contentArea = (StackPane) utilitiesRoot.getParent();
        contentArea.getChildren().setAll(root);
    }
}