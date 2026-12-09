package pl.takuba.ui;


import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import pl.takuba.modules.local.tools.SystemInformation;
import pl.takuba.modules.utilities.tools.*;


public class LocalController {
    @FXML
    private VBox localRoot;




    @FXML
    private void openSystemInformation()throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/local-tool-view.fxml"));

        Parent root = loader.load();

        LocalToolController controller = loader.getController();
        controller.setTool(new SystemInformation());

        StackPane contentArea = (StackPane) localRoot.getParent();
        contentArea.getChildren().setAll(root);
    }

}