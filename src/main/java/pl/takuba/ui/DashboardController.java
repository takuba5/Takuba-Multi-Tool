package pl.takuba.ui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import pl.takuba.modules.osint.tools.DnsLookup;
import pl.takuba.modules.osint.tools.IPLookup;

public class DashboardController {


    @FXML
    private VBox dashboardRoot;



    @FXML
    private void openDNSLokup() throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/osint-tool-view.fxml"));

        Parent root = loader.load();

        OsintToolController controller = loader.getController();
        controller.setTool(new DnsLookup());

        StackPane contentArea = (StackPane) dashboardRoot.getParent();
        contentArea.getChildren().setAll(root);
    }

    @FXML
    private void openIPLookup() throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/osint-tool-view.fxml"));

        Parent root = loader.load();

        OsintToolController controller = loader.getController();
        controller.setTool(new IPLookup());

        StackPane contentArea = (StackPane) dashboardRoot.getParent();
        contentArea.getChildren().setAll(root);
    }
}