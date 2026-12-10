package pl.takuba.ui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import pl.takuba.modules.osint.tools.DnsLookup;
import pl.takuba.modules.osint.tools.IPLookup;

import javax.xml.stream.events.EntityReference;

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
    @FXML
    private void openOSINTTools() throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/osint-view.fxml"));

        Parent root = loader.load();

        StackPane contentArea = (StackPane) dashboardRoot.getParent();
        contentArea.getChildren().setAll(root);
    }
    @FXML
    private void openUtilitiesTools() throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/utilities-view.fxml"));

        Parent root = loader.load();

        StackPane contentArea = (StackPane) dashboardRoot.getParent();
        contentArea.getChildren().setAll(root);
    }
    @FXML
    private void openNetworkingTools( ) throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/networking-view.fxml"));

        Parent root = loader.load();

        StackPane contentArea = (StackPane) dashboardRoot.getParent();
        contentArea.getChildren().setAll(root);
    }
    @FXML
    private void openLocalTools( ) throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/local-view.fxml"));

        Parent root = loader.load();

        StackPane contentArea = (StackPane) dashboardRoot.getParent();
        contentArea.getChildren().setAll(root);
    }
}