package com.apitester.controller;

import com.apitester.dto.ApiResponse;
import com.apitester.dto.AuthResponse;
import com.apitester.dto.LoginRequest;
import com.apitester.service.AuthService;
import com.apitester.session.SessionManager;
import com.apitester.util.NavigationManager;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private Button loginButton;
    @FXML private Hyperlink registerLink;

    private final AuthService authService = new AuthService();

    @FXML
    public void initialize() {
        // Enter key triggers login
        passwordField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                handleLogin();
            }
        });
        usernameField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                passwordField.requestFocus();
            }
        });
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both username and password.");
            return;
        }

        loginButton.setDisable(true);
        loginButton.setText("Signing in...");
        hideError();

        LoginRequest request = new LoginRequest();
        request.setUsername(username);
        request.setPassword(password);

        authService.login(request).thenAccept(response -> {
            Platform.runLater(() -> {
                if (response != null && response.isSuccess() && response.getData() != null) {
                    AuthResponse auth = response.getData();
                    SessionManager.getInstance().setSession(auth);
                    Stage stage = (Stage) loginButton.getScene().getWindow();
                    NavigationManager.navigateTo("/fxml/main.fxml", stage, 1400, 900);
                } else {
                    String msg = response != null ? response.getMessage() : "Login failed";
                    showError(msg);
                    loginButton.setDisable(false);
                    loginButton.setText("Sign In");
                }
            });
        }).exceptionally(throwable -> {
            Platform.runLater(() -> {
                showError("Connection error: " + throwable.getMessage());
                loginButton.setDisable(false);
                loginButton.setText("Sign In");
            });
            return null;
        });
    }

    @FXML
    private void handleRegisterLink() {
        Stage stage = (Stage) loginButton.getScene().getWindow();
        NavigationManager.navigateTo("/fxml/register.fxml", stage);
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void hideError() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }
}
