package pl.takuba.ui;


import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import pl.takuba.modules.networking.tools.*;


public class NetworkingController {
    @FXML
    private VBox networkRoot;


    @FXML
    private void openLocalNetworkInfo() throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/networking-tool-view.fxml"));

        Parent root = loader.load();

        NetworkingToolController controller = loader.getController();
        controller.setTool(new LocalNetworkInfo());

        StackPane contentArea = (StackPane) networkRoot.getParent();
        contentArea.getChildren().setAll(root);
    }
    @FXML
    private void openHTTPReachabilityChecker() throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/networking-tool-view.fxml"));

        Parent root = loader.load();

        NetworkingToolController controller = loader.getController();
        controller.setTool(new HTTPReachabilityChecker());

        StackPane contentArea = (StackPane) networkRoot.getParent();
        contentArea.getChildren().setAll(root);
    }

    @FXML
    private void openTcpConnectionTester() throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/networking-tool-view.fxml"));

        Parent root = loader.load();

        NetworkingToolController controller = loader.getController();
        controller.setTool(new TcpConnectionTester());

        StackPane contentArea = (StackPane) networkRoot.getParent();
        contentArea.getChildren().setAll(root);
    }

    @FXML
    private void openArpTableViewer() throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/networking-tool-view.fxml"));

        Parent root = loader.load();

        NetworkingToolController controller = loader.getController();
        controller.setTool(new ArpTableViewer());

        StackPane contentArea = (StackPane) networkRoot.getParent();
        contentArea.getChildren().setAll(root);
    }

    @FXML
    private void openTraceroute() throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/networking-tool-view.fxml"));


        Parent root = loader.load();

        NetworkingToolController controller = loader.getController();
        controller.setTool(new Traceroute());

        StackPane contentArea = (StackPane) networkRoot.getParent();
        contentArea.getChildren().setAll(root);
    }
    @FXML
    private void openTcpPortScanner()throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/networking-tool-view.fxml"));

        Parent root = loader.load();

        NetworkingToolController controller = loader.getController();
        controller.setTool(new TcpPortScanner());

        StackPane contentArea = (StackPane) networkRoot.getParent();
        contentArea.getChildren().setAll(root);
    }

    @FXML
    private void openTcpListener() throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/networking-tool-view.fxml"));

        Parent root = loader.load();

        NetworkingToolController controller = loader.getController();
        controller.setTool(new TcpListener());

        StackPane contentArea = (StackPane) networkRoot.getParent();
        contentArea.getChildren().setAll(root);
    }
}