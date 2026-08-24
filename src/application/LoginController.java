package application;

import java.io.IOException;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.scene.Node;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    public void handleLogin(ActionEvent event) {

        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if(username.isEmpty() || password.isEmpty()) {

            showMessage("Please enter username and password.");

            return;

        }

        boolean success = Database.loginUser(username, password);

        if(success) {

            try {

                FXMLLoader loader =
                        new FXMLLoader(getClass().getResource("chat.fxml"));

                Scene scene = new Scene(loader.load());

                ChatController controller = loader.getController();

                controller.setUsername(username);

                Stage stage =
                        (Stage)((Node)event.getSource()).getScene().getWindow();

                stage.setScene(scene);

                stage.setTitle("Chat - " + username);

            }

            catch(IOException e) {

                e.printStackTrace();

            }

        }

        else {

            showMessage("Invalid Username or Password.");

        }

    }

    @FXML
    public void goToRegister(ActionEvent event) {

        try {

            FXMLLoader loader =
                    new FXMLLoader(getClass().getResource("register.fxml"));

            Scene scene = new Scene(loader.load());

            Stage stage =
                    (Stage)((Node)event.getSource()).getScene().getWindow();

            stage.setScene(scene);

        }

        catch(IOException e) {

            e.printStackTrace();

        }

    }

    private void showMessage(String text) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setHeaderText(null);

        alert.setContentText(text);

        alert.showAndWait();

    }

}