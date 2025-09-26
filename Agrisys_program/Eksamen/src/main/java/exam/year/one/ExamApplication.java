/* Johannes */
package exam.year.one;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;

public class ExamApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        Image icon = new Image(getClass().getResourceAsStream("/kermit.png"));
        FXMLLoader fxmlLoader = new FXMLLoader(ExamApplication.class.getResource("login-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 430, 250);
        stage.setTitle("Pig Monitoring System");
        stage.setScene(scene);
        stage.getIcons().add(icon);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}