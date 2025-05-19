package org.clientfx;


import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import org.network.jsonrpotocol.ContestServicesJsonProxy;
import org.services.ServiceInterface;
import org.services.ServiceInterface;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.clientfx.gui.LoginGUI;
import org.network.rpcprotocol.ContestServicesRpcProxy;
import org.services.ServiceInterface;

import java.io.File;
import java.io.IOException;
import java.util.Properties;


public class StartRpcClientFX extends Application {
    private Stage primaryStage;

    private static int defaultChatPort = 55555;
    private static String defaultServer = "localhost";

    private static Logger logger = LogManager.getLogger(StartRpcClientFX.class);

    public void start(Stage primaryStage) throws Exception {
        logger.debug("In start");
        Properties clientProps = new Properties();
        try {
            clientProps.load(StartRpcClientFX.class.getResourceAsStream("/contestclient.properties"));
            logger.info("Client properties set {} ", clientProps);
           // clientProps.list(System.out);
        } catch (IOException e) {
            logger.error("Cannot find contestclient.properties " + e);
            logger.debug("Looking into folder {}", (new File(".")).getAbsolutePath());
            return;
        }
        String serverIP = clientProps.getProperty("contest.server.host", defaultServer);
        int serverPort = defaultChatPort;

        try {
            serverPort = Integer.parseInt(clientProps.getProperty("contest.server.port"));
        } catch (NumberFormatException ex) {
            logger.error("Wrong port number " + ex.getMessage());
            logger.debug("Using default port: " + defaultChatPort);
        }
        logger.info("Using server IP " + serverIP);
        logger.info("Using server port " + serverPort);

        //ServiceInterface server = new ContestServicesRpcProxy(serverIP, serverPort);
        ServiceInterface server = new ContestServicesJsonProxy(serverIP,serverPort);
//        FXMLLoader loader = new FXMLLoader(
//                getClass().getClassLoader().getResource("LoginW.fxml"));
//        Parent root=loader.load();
//        LoginController ctrl =
//                loader.<LoginController>getController();
//        ctrl.setServer(server);
//
//        FXMLLoader cloader = new FXMLLoader(
//                getClass().getClassLoader().getResource("ChatW.fxml"));
//        Parent croot=cloader.load();
//        ChatController chatCtrl =
//                cloader.<ChatController>getController();
//        chatCtrl.setServer(server);
//
//        ctrl.setChatController(chatCtrl);
//        ctrl.setParent(croot);
//
//        primaryStage.setTitle("MPP chat");
//        primaryStage.setScene(new Scene(root, 300, 130));
//        primaryStage.show();

        FXMLLoader fxmlLoader = new FXMLLoader(StartRpcClientFX.class.getResource("/org.clientfx/login-view.fxml"));
        fxmlLoader.setController(new LoginGUI(server));
        Scene scene = new Scene(fxmlLoader.load(), 600, 400);
        scene.getStylesheets().add("index.css");
        primaryStage.setTitle("Manager");
        primaryStage.setScene(scene);

        primaryStage.show();
    }
}


