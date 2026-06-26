package com.apitester.controller;

import com.apitester.dto.AuthResponse;
import com.apitester.dto.RegisterRequest;
import com.apitester.service.AuthService;
import com.apitester.session.SessionManager;
import com.apitester.util.NavigationManager;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class RegisterController {

    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label errorLabel;
    @FXML private Button registerButton;

    private final AuthService authService = new AuthService();

    @FXML
    public void initialize() {
        confirmPasswordField.setOnKeyPressed(event -> {
            if (event.getCode() == javafx.scene.input.KeyCode.ENTER) {
                handleRegister();
            }
        });
    }

    @FXML
    private void handleRegister() {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        // Validation
        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            showError("All fields are required.");
            return;
        }
        if (username.length() < 3) {
            showError("Username must be at least 3 characters.");
            return;
        }
        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            showError("Please enter a valid email address.");
            return;
        }
        if (password.length() < 6) {
            showError("Password must be at least 6 characters.");
            return;
        }
        if (!password.equals(confirmPassword)) {
            showError("Passwords do not match.");
            return;
        }

        registerButton.setDisable(true);
        registerButton.setText("Creating account...");
        hideError();

        RegisterRequest request = new RegisterRequest();
        request.setUsername(username);
        request.setEmail(email);
        request.setPassword(password);

        authService.register(request).thenAccept(response -> {
            Platform.runLater(() -> {
                if (response != null && response.isSuccess() && response.getData() != null) {
                    AuthResponse auth = response.getData();
                    SessionManager.getInstance().setSession(auth);
                    Stage stage = (Stage) registerButton.getScene().getWindow();
                    NavigationManager.navigateTo("/fxml/main.fxml", stage, 1400, 900);
                } else {
                    String msg = response != null ? response.getMessage() : "Registration failed";
                    showError(msg);
                    registerButton.setDisable(false);
                    registerButton.setText("Create Account");
                }
            });
        }).exceptionally(throwable -> {
            Platform.runLater(() -> {
                showError("Connection error: " + throwable.getMessage());
                registerButton.setDisable(false);
                registerButton.setText("Create Account");
            });
            return null;
        });
    }

    @FXML
    private void handleBackToLogin() {
        Stage stage = (Stage) registerButton.getScene().getWindow();
        NavigationManager.navigateTo("/fxml/login.fxml", stage);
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
