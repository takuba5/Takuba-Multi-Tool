package pl.takuba.ui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import pl.takuba.modules.osint.tools.*;

public class OsintController {
    @FXML
    private VBox osintRoot;

    @FXML
    private void openDnsLookup()throws  Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/osint-tool-view.fxml"));

        Parent root = loader.load();

        OsintToolController controller = loader.getController();
        controller.setTool(new DnsLookup());

        StackPane contentArea = (StackPane) osintRoot.getParent();
        contentArea.getChildren().setAll(root);

    }

    @FXML
    private void openIpLookup() throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/osint-tool-view.fxml"));

        Parent root = loader.load();

        OsintToolController controller = loader.getController();
        controller.setTool(new IPLookup());

        StackPane contentArea = (StackPane) osintRoot.getParent();
        contentArea.getChildren().setAll(root);
    }
    @FXML
    private void openHttpHeaderChecker() throws  Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/osint-tool-view.fxml"));

        Parent root = loader.load();
        OsintToolController controller = loader.getController();
        controller.setTool(new HTTPHeaderChecker());
        StackPane stackPane = (StackPane) osintRoot.getParent();
        stackPane.getChildren().setAll(root);
     }
     @FXML
    private void openPeopleUsernameLookup() throws Exception{
         FXMLLoader loader = new FXMLLoader(getClass().getResource("/osint-tool-view.fxml"));

         Parent root = loader.load();
         OsintToolController controller = loader.getController();
         controller.setTool(new PeopleUsernameLookup());
         StackPane stackPane = (StackPane) osintRoot.getParent();
         stackPane.getChildren().setAll(root);

     }
    @FXML
    private void openRDAPLookup() throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/osint-tool-view.fxml"));

        Parent root = loader.load();
        OsintToolController controller = loader.getController();
        controller.setTool(new RdapLookup());
        StackPane stackPane = (StackPane) osintRoot.getParent();
        stackPane.getChildren().setAll(root);
    }
    @FXML
    private void openRobotsTxtChecker() throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/osint-tool-view.fxml"));

        Parent root = loader.load();
        OsintToolController controller = loader.getController();
        controller.setTool(new RobotsTxtChecker());
        StackPane stackPane = (StackPane) osintRoot.getParent();
        stackPane.getChildren().setAll(root);
    }
}