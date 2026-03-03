package com.campusconnect.frontend;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import com.campusconnect.frontend.util.SpringContextHolder;
import com.campusconnect.frontend.util.SessionManager;

@SpringBootApplication
public class FrontendApplication extends Application {
    private ConfigurableApplicationContext springContext;
    private Parent rootNode;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void init() throws Exception {
        springContext = SpringApplication.run(FrontendApplication.class);
        SpringContextHolder.setContext(springContext);
        
        // Check if user is already logged in
        if (SessionManager.getCurrentUser() != null) {
            // User is logged in, load Home page
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/fxml/Home.fxml"));
            fxmlLoader.setControllerFactory(springContext::getBean);
            rootNode = fxmlLoader.load();
        } else {
            // User is not logged in, load Login page
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/fxml/Login.fxml"));
            fxmlLoader.setControllerFactory(springContext::getBean);
            rootNode = fxmlLoader.load();
        }
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("CampusConnect");
        Scene scene = new Scene(rootNode);
        scene.getStylesheets().add(getClass().getResource("/styles/styles.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    @Override
    public void stop() {
        springContext.close();
    }
} 