/* Johannes */
package exam.year.one;

import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;

public class LoginController {

    LoginSingletonModel logger;

    @FXML
    private ComboBox<String> userCb;

    @FXML
    private PasswordField passwordPf;

    @FXML
    private Button loginBtn;

    @FXML
    private Label feedback;

    @FXML
    public void initialize() {
        userCb.getItems().addAll("Admin", "User");
        userCb.setPromptText("Pick a user");
        logger = LoginSingletonModel.getInstance();
    }

    /* LOADING AF GUI */
    public void loadGui() {
        if (!userCb.getSelectionModel().isEmpty() && !passwordPf.getText().isEmpty()) {
            boolean accessGranted = PasswordUtils.checkPassword(userCb.getSelectionModel().getSelectedItem(), passwordPf.getText());

            if (!accessGranted) {
                passwordPf.clear();
                feedback.setText("Access denied!");
                return;
            }

            feedback.setText("Access granted!");
            logger.setLoggedin(true);
            logger.setAdmin((userCb.getSelectionModel().getSelectedItem().equals("Admin")));

            PauseTransition pause = new PauseTransition(Duration.seconds(0.5));
            pause.setOnFinished(event -> {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("gui-view.fxml"));
                    Parent root = loader.load();
                    Stage stage = (Stage) loginBtn.getScene().getWindow();
                    Scene scene = new Scene(root, 1200, 700);
                    stage.setScene(scene);
                    stage.setMaximized(true);
                    stage.show();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
            pause.play();
        } else if (userCb.getSelectionModel().isEmpty()) {
            feedback.setText("No user chosen!");
            clearTextAfterALittleWhile(feedback,2);

        } else if (passwordPf.getText().isEmpty()) {
            feedback.setText("Enter password!");
            clearTextAfterALittleWhile(feedback,2);
        }
    }

    private void clearTextAfterALittleWhile(Label label, int seconds) {
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(seconds), e -> {
            label.setText("");
        }));
        timeline.setCycleCount(1);
        timeline.play();
    }
}
