package hellofx;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        loadScene("home.fxml");
        stage.setTitle("Reclaim Hub");
        stage.show();
    }

    public static void loadScene(String fxml) throws Exception {
        boolean wasFullScreen = primaryStage.isFullScreen();
        boolean wasMaximized = primaryStage.isMaximized();
        double previousWidth = primaryStage.getWidth();
        double previousHeight = primaryStage.getHeight();
        double previousX = primaryStage.getX();
        double previousY = primaryStage.getY();

        FXMLLoader loader = new FXMLLoader(App.class.getResource("/hellofx/" + fxml));
        Scene scene = new Scene(loader.load());
        primaryStage.setScene(scene);

        if (wasFullScreen) {
            primaryStage.setFullScreen(true);
        } else if (wasMaximized) {
            primaryStage.setMaximized(true);
        } else {
            primaryStage.setWidth(previousWidth);
            primaryStage.setHeight(previousHeight);
            primaryStage.setX(previousX);
            primaryStage.setY(previousY);
        }
    }

    public static void main(String[] args) {
        launch();
    }
}