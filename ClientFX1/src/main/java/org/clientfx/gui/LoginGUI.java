package org.clientfx.gui;

import com.sun.tools.javac.Main;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.services.ContestException;
import org.services.ObserverInterface;
import org.services.ServiceInterface;

import java.io.IOException;

public class LoginGUI {

    @FXML
    private TextField textUsername;
    @FXML
    private PasswordField textPassword;
    @FXML
    private Button btnLogin;

    private ServiceInterface server;

    public LoginGUI(ServiceInterface server) {
        this.server=server;
    }

    @FXML
    public void initialize(){

    }


    public void handleLogin(ActionEvent actionEvent) throws ContestException {
        String username = textUsername.getText();
        String password = textPassword.getText();

        MainGUI mainGui = new MainGUI(server);
        boolean validated = server.validateLogin(username,password,mainGui);

        if(validated){

            try {
                FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/org.clientfx/main-view.fxml"));
                fxmlLoader.setController(mainGui);

                Scene scene = new Scene(fxmlLoader.load(), 800, 400);
                scene.getStylesheets().add("index.css");
                Stage stage = new Stage();
                stage.setTitle(username);
                stage.setScene(scene);
                stage.show();
                ((Node)(actionEvent.getSource())).getScene().getWindow().hide();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }else{
            Alert alert = new Alert(Alert.AlertType.ERROR,"Username or password wrong");
            alert.show();
        }
    }
}
