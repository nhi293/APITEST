package com.apitester.controller;

import com.apitester.config.AppConfig;
import com.apitester.service.RequestService;
import com.apitester.session.SessionManager;
import com.apitester.util.AlertUtils;
import com.apitester.util.NavigationManager;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class SettingsController {

    @FXML private TextField baseUrlField;
    @FXML private TextField timeoutField;

    private final RequestService requestService = new RequestService();

    @FXML
    public void initialize() {
        AppConfig config = AppConfig.getInstance();
        baseUrlField.setText(config.getBaseUrl());
        timeoutField.setText(String.valueOf(config.getTimeoutSeconds()));
    }

    @FXML
    private void handleSave() {
        String baseUrl = baseUrlField.getText().trim();
        String timeoutStr = timeoutField.getText().trim();

        if (baseUrl.isEmpty()) {
            AlertUtils.showError("Validation Error", "Base URL cannot be empty.");
            return;
        }

        int timeout;
        try {
            timeout = Integer.parseInt(timeoutStr);
            if (timeout < 1 || timeout > 300) {
                AlertUtils.showError("Validation Error", "Timeout must be between 1 and 300 seconds.");
                return;
            }
        } catch (NumberFormatException e) {
            AlertUtils.showError("Validation Error", "Timeout must be a valid number.");
            return;
        }

        AppConfig config = AppConfig.getInstance();
        config.setBaseUrl(baseUrl);
        config.setTimeoutSeconds(timeout);
        AlertUtils.showInfo("Settings Saved", "Your settings have been saved successfully.");
    }

    @FXML
    private void handleClearHistory() {
        AlertUtils.showConfirm("Clear History", "Are you sure you want to clear all request history?")
                .ifPresent(buttonType -> {
                    if (buttonType == javafx.scene.control.ButtonType.OK) {
                        requestService.clearHistory().thenAccept(response -> {
                            Platform.runLater(() ->
                                    AlertUtils.showInfo("History Cleared", "All request history has been cleared."));
                        });
                    }
                });
    }

    @FXML
    private void handleBack() {
        Stage stage = (Stage) baseUrlField.getScene().getWindow();
        NavigationManager.navigateTo("/fxml/main.fxml", stage, 1400, 900);
    }
}
