package application;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.stage.Stage;

public class RegisterController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    public void handleRegister(ActionEvent event) {

        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        String confirm = confirmPasswordField.getText();

        if(username.isEmpty() || password.isEmpty()) {

            showMessage("Username and Password cannot be empty.");

            return;
        }

        if(!password.equals(confirm)) {

            showMessage("Passwords do not match.");

            return;
        }

        boolean success = Database.registerUser(username,password);

        if(success) {

            showMessage("Registration Successful!");

            usernameField.clear();
            passwordField.clear();
            confirmPasswordField.clear();

        }

        else {

            showMessage("Username already exists.");

        }

    }

    @FXML
    public void goToLogin(ActionEvent event) {

        try {

            FXMLLoader loader =
                    new FXMLLoader(getClass().getResource("login.fxml"));

            Scene scene = new Scene(loader.load());

            Stage stage =
                    (Stage)((Node)event.getSource()).getScene().getWindow();

            stage.setScene(scene);

        }

        catch(IOException e) {

            e.printStackTrace();

        }

    }

    private void showMessage(String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setHeaderText(null);

        alert.setContentText(message);

        alert.showAndWait();

    }

}