package com.apitester.controller;

import com.apitester.dto.*;
import com.apitester.model.KeyValuePair;
import com.apitester.service.AiService;
import com.apitester.service.RequestService;
import com.apitester.session.SessionManager;
import com.apitester.util.AlertUtils;
import com.apitester.util.JsonUtils;
import com.apitester.util.NavigationManager;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.*;
import java.util.stream.Collectors;

public class MainController {

    // Top bar
    @FXML private Label usernameLabel;
    @FXML private BorderPane mainBorderPane;

    // Request bar
    @FXML private ComboBox<String> methodSelector;
    @FXML private TextField urlField;
    @FXML private Button sendButton;

    // Request tabs
    @FXML private TableView<KeyValuePair> paramsTable;
    @FXML private TableColumn<KeyValuePair, String> paramKeyCol;
    @FXML private TableColumn<KeyValuePair, String> paramValueCol;

    @FXML private TableView<KeyValuePair> headersTable;
    @FXML private TableColumn<KeyValuePair, String> headerKeyCol;
    @FXML private TableColumn<KeyValuePair, String> headerValueCol;

    @FXML private TextArea requestBodyArea;
    @FXML private ComboBox<String> authTypeCombo;
    @FXML private TextField tokenField;

    // Response
    @FXML private TextArea responseBodyArea;
    @FXML private Label statusCodeLabel;
    @FXML private Label responseTimeLabel;
    @FXML private Label responseSizeLabel;

    @FXML private TableView<KeyValuePair> responseHeadersTable;
    @FXML private TableColumn<KeyValuePair, String> resHeaderKeyCol;
    @FXML private TableColumn<KeyValuePair, String> resHeaderValueCol;

    // AI Panel
    @FXML private VBox aiPanel;
    @FXML private Label aiSummaryLabel;
    @FXML private Label aiSeverityLabel;
    @FXML private ListView<String> aiCausesListView;
    @FXML private ListView<String> aiFixesListView;
    @FXML private Label aiExplanationLabel;

    // Sidebar
    @FXML private TreeView<String> collectionsTree;
    @FXML private ListView<String> historyList;
    @FXML private TabPane sidebarTabPane;

    // Loading
    @FXML private VBox loadingOverlay;
    @FXML private SplitPane mainSplitPane;

    // Data
    private final ObservableList<KeyValuePair> paramsList = FXCollections.observableArrayList();
    private final ObservableList<KeyValuePair> headersList = FXCollections.observableArrayList();
    private final ObservableList<KeyValuePair> responseHeadersList = FXCollections.observableArrayList();

    private final RequestService requestService = new RequestService();
    private final AiService aiService = new AiService();

    // Store last response for AI analysis
    private RequestExecutionResponse lastResponse;
    private SendRequestDto lastRequest;

    // History and collection data
    private List<HistoryResponse> historyData = new ArrayList<>();
    private List<CollectionResponse> collectionData = new ArrayList<>();
    private Map<Long, List<SavedRequestResponse>> collectionRequestsMap = new HashMap<>();

    @FXML
    public void initialize() {
        // Method selector
        methodSelector.setItems(FXCollections.observableArrayList("GET", "POST", "PUT", "DELETE"));
        methodSelector.setValue("GET");

        // Auth type combo
        authTypeCombo.setItems(FXCollections.observableArrayList("None", "Bearer Token", "Custom"));
        authTypeCombo.setValue("Bearer Token");

        // Set username
        SessionManager session = SessionManager.getInstance();
        if (session.getUsername() != null) {
            usernameLabel.setText(session.getUsername());
        }
        // Pre-fill token from session
        if (session.getToken() != null) {
            tokenField.setText(session.getToken());
        }

        // Setup tables
        setupTable(paramsTable, paramKeyCol, paramValueCol, paramsList);
        setupTable(headersTable, headerKeyCol, headerValueCol, headersList);
        setupResponseHeadersTable();

        // Add default Content-Type header
        headersList.add(new KeyValuePair("Content-Type", "application/json"));

        // Setup keyboard shortcuts
        Platform.runLater(() -> {
            if (mainBorderPane.getScene() != null) {
                mainBorderPane.getScene().getAccelerators().put(
                        new KeyCodeCombination(KeyCode.ENTER, KeyCombination.CONTROL_DOWN),
                        this::handleSend
                );
                mainBorderPane.getScene().getAccelerators().put(
                        new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN),
                        this::handleSave
                );
            }
        });

        // Setup collections tree
        TreeItem<String> root = new TreeItem<>("Collections");
        root.setExpanded(true);
        collectionsTree.setRoot(root);
        collectionsTree.setShowRoot(false);

        // Double-click on history/collection to load request
        historyList.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                loadSelectedHistoryItem();
            }
        });
        collectionsTree.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                loadSelectedCollectionItem();
            }
        });

        // Load data
        loadCollections();
        loadHistory();
    }

    private void setupTable(TableView<KeyValuePair> table,
                            TableColumn<KeyValuePair, String> keyCol,
                            TableColumn<KeyValuePair, String> valueCol,
                            ObservableList<KeyValuePair> data) {
        keyCol.setCellValueFactory(cell -> cell.getValue().keyProperty());
        keyCol.setCellFactory(TextFieldTableCell.forTableColumn());
        keyCol.setOnEditCommit(e -> e.getRowValue().setKey(e.getNewValue()));

        valueCol.setCellValueFactory(cell -> cell.getValue().valueProperty());
        valueCol.setCellFactory(TextFieldTableCell.forTableColumn());
        valueCol.setOnEditCommit(e -> e.getRowValue().setValue(e.getNewValue()));

        table.setItems(data);
    }

    private void setupResponseHeadersTable() {
        resHeaderKeyCol.setCellValueFactory(cell -> cell.getValue().keyProperty());
        resHeaderValueCol.setCellValueFactory(cell -> cell.getValue().valueProperty());
        responseHeadersTable.setItems(responseHeadersList);
    }

    // === Request Actions ===

    @FXML
    private void handleSend() {
        String url = urlField.getText().trim();
        if (url.isEmpty()) {
            AlertUtils.showError("Validation Error", "Please enter a URL.");
            return;
        }

        clearResponseDisplay();
        showLoading(true);

        SendRequestDto request = buildRequest();
        lastRequest = request;

        requestService.sendRequest(request).thenAccept(response -> {
            Platform.runLater(() -> {
                showLoading(false);
                if (response != null && response.isSuccess() && response.getData() != null) {
                    lastResponse = response.getData();
                    displayResponse(lastResponse);
                    loadHistory(); // Refresh history

                    // Auto-analyze if error
                    if (lastResponse.getStatusCode() != null && lastResponse.getStatusCode() >= 400) {
                        handleAnalyze();
                    }
                } else {
                    lastResponse = null;
                    String msg = response != null ? response.getMessage() : "Request failed";
                    AlertUtils.showError("Request Error", msg);
                }
            });
        }).exceptionally(throwable -> {
            Platform.runLater(() -> {
                showLoading(false);
                lastResponse = null;
                AlertUtils.showError("Connection Error", throwable.getMessage());
            });
            return null;
        });
    }

    private SendRequestDto buildRequest() {
        SendRequestDto dto = new SendRequestDto();
        dto.setMethod(methodSelector.getValue());
        dto.setUrl(urlField.getText().trim());

        // Headers
        Map<String, String> headers = new LinkedHashMap<>();
        for (KeyValuePair kvp : headersList) {
            if (kvp.getKey() != null && !kvp.getKey().isBlank()) {
                headers.put(kvp.getKey(), kvp.getValue());
            }
        }
        // Add auth header
        String authType = authTypeCombo.getValue();
        if ("Bearer Token".equals(authType) && tokenField.getText() != null && !tokenField.getText().isBlank()) {
            headers.put("Authorization", "Bearer " + tokenField.getText().trim());
        }
        dto.setHeaders(headers);

        // Params
        Map<String, String> params = new LinkedHashMap<>();
        for (KeyValuePair kvp : paramsList) {
            if (kvp.getKey() != null && !kvp.getKey().isBlank()) {
                params.put(kvp.getKey(), kvp.getValue());
            }
        }
        dto.setParams(params);

        // Body
        dto.setBody(requestBodyArea.getText());

        return dto;
    }

    private void displayResponse(RequestExecutionResponse response) {
        // Status code with color
        int status = response.getStatusCode() != null ? response.getStatusCode() : 0;
        statusCodeLabel.setText("Status: " + status);
        statusCodeLabel.getStyleClass().removeAll("status-success", "status-error", "status-warning", "status-redirect");
        if (status >= 200 && status < 300) {
            statusCodeLabel.getStyleClass().add("status-success");
        } else if (status >= 300 && status < 400) {
            statusCodeLabel.getStyleClass().add("status-redirect");
        } else if (status >= 400 && status < 500) {
            statusCodeLabel.getStyleClass().add("status-warning");
        } else {
            statusCodeLabel.getStyleClass().add("status-error");
        }

        // Duration
        responseTimeLabel.setText(response.getDurationMs() + " ms");

        // Body
        String body = response.getResponseBody() != null ? response.getResponseBody() : "";
        String prettyBody = JsonUtils.prettyPrint(body);
        responseBodyArea.setText(prettyBody);
        responseSizeLabel.setText(body.length() + " bytes");

        // Response headers
        responseHeadersList.clear();
        if (response.getResponseHeaders() != null) {
            response.getResponseHeaders().forEach((k, v) ->
                    responseHeadersList.add(new KeyValuePair(k, v)));
        }
    }

    // === AI Analysis ===

    @FXML
    private void handleAnalyze() {
        if (lastResponse == null) {
            AlertUtils.showInfo("No Response", "Send a request first before analyzing.");
            return;
        }

        // Set placeholder state to show we are actively analyzing
        aiSummaryLabel.setText("🤖 AI is diagnosing the error... Please wait.");
        aiSeverityLabel.setText("ANALYZING");
        aiSeverityLabel.getStyleClass().removeAll("ai-severity-info", "ai-severity-warning",
                "ai-severity-error", "ai-severity-critical");
        aiSeverityLabel.getStyleClass().add("ai-severity-info");
        aiCausesListView.setItems(FXCollections.observableArrayList("Running diagnostics...", "Connecting to local Qwen3:8b model..."));
        aiFixesListView.setItems(FXCollections.observableArrayList());
        aiExplanationLabel.setText("Analyzing HTTP " + lastResponse.getStatusCode() + " response in the background...");

        AiAnalyzeRequest analyzeReq = new AiAnalyzeRequest();
        analyzeReq.setResponse(lastResponse);
        analyzeReq.setRequest(lastRequest);

        aiService.analyze(analyzeReq).thenAccept(response -> {
            Platform.runLater(() -> {
                if (response != null && response.isSuccess() && response.getData() != null) {
                    displayAiAnalysis(response.getData());
                } else {
                    aiSummaryLabel.setText("Analysis failed.");
                    aiCausesListView.setItems(FXCollections.observableArrayList());
                    aiExplanationLabel.setText("");
                }
            });
        }).exceptionally(throwable -> {
            Platform.runLater(() -> {
                aiSummaryLabel.setText("Analysis error: " + throwable.getMessage());
                aiCausesListView.setItems(FXCollections.observableArrayList());
                aiExplanationLabel.setText("");
            });
            return null;
        });
    }

    private void displayAiAnalysis(AiAnalysisResponse analysis) {
        aiSummaryLabel.setText(analysis.getErrorSummary() != null ? analysis.getErrorSummary() : "N/A");

        // Severity styling
        String severity = analysis.getSeverity() != null ? analysis.getSeverity() : "INFO";
        aiSeverityLabel.setText(severity);
        aiSeverityLabel.getStyleClass().removeAll("ai-severity-info", "ai-severity-warning",
                "ai-severity-error", "ai-severity-critical");
        switch (severity) {
            case "INFO" -> aiSeverityLabel.getStyleClass().add("ai-severity-info");
            case "WARNING" -> aiSeverityLabel.getStyleClass().add("ai-severity-warning");
            case "ERROR" -> aiSeverityLabel.getStyleClass().add("ai-severity-error");
            case "CRITICAL" -> aiSeverityLabel.getStyleClass().add("ai-severity-critical");
        }

        aiCausesListView.setItems(FXCollections.observableArrayList(
                analysis.getPossibleCauses() != null ? analysis.getPossibleCauses() : List.of()));
        aiFixesListView.setItems(FXCollections.observableArrayList(
                analysis.getSuggestedFixes() != null ? analysis.getSuggestedFixes() : List.of()));
        aiExplanationLabel.setText(analysis.getDetailedExplanation() != null ?
                analysis.getDetailedExplanation() : "");
    }

    // === Save Request ===

    @FXML
    private void handleSave() {
        if (collectionData.isEmpty()) {
            AlertUtils.showInfo("No Collections", "Create a collection first to save requests.");
            return;
        }

        // Pick collection
        List<String> collectionNames = collectionData.stream()
                .map(c -> c.getName() + " (id:" + c.getId() + ")")
                .collect(Collectors.toList());

        ChoiceDialog<String> dialog = new ChoiceDialog<>(collectionNames.get(0), collectionNames);
        dialog.setTitle("Save Request");
        dialog.setHeaderText("Save request to collection");
        dialog.setContentText("Collection:");
        dialog.getDialogPane().getStylesheets().add(
                getClass().getResource("/css/dark-theme.css").toExternalForm());

        dialog.showAndWait().ifPresent(selected -> {
            // Parse collection id
            int idStart = selected.lastIndexOf("(id:") + 4;
            int idEnd = selected.lastIndexOf(")");
            Long collectionId = Long.parseLong(selected.substring(idStart, idEnd));

            TextInputDialog nameDialog = new TextInputDialog("My Request");
            nameDialog.setTitle("Request Name");
            nameDialog.setHeaderText("Enter a name for this request");
            nameDialog.setContentText("Name:");
            nameDialog.getDialogPane().getStylesheets().add(
                    getClass().getResource("/css/dark-theme.css").toExternalForm());

            nameDialog.showAndWait().ifPresent(name -> {
                SaveRequestDto saveDto = new SaveRequestDto();
                saveDto.setName(name);
                saveDto.setMethod(methodSelector.getValue());
                saveDto.setUrl(urlField.getText().trim());
                Map<String, String> hdrs = new LinkedHashMap<>();
                headersList.forEach(kvp -> {
                    if (kvp.getKey() != null && !kvp.getKey().isBlank())
                        hdrs.put(kvp.getKey(), kvp.getValue());
                });
                saveDto.setHeaders(hdrs);
                saveDto.setBody(requestBodyArea.getText());

                requestService.saveRequest(collectionId, saveDto).thenAccept(resp -> {
                    Platform.runLater(() -> {
                        if (resp != null && resp.isSuccess()) {
                            AlertUtils.showInfo("Saved", "Request saved to collection.");
                            loadCollections();
                        } else {
                            String msg = resp != null ? resp.getMessage() : "Failed to save request.";
                            AlertUtils.showError("Save Error", msg);
                        }
                    });
                });
            });
        });
    }

    // === Params & Headers ===

    @FXML private void handleAddParam() { paramsList.add(new KeyValuePair("", "")); }
    @FXML private void handleRemoveParam() {
        KeyValuePair selected = paramsTable.getSelectionModel().getSelectedItem();
        if (selected != null) paramsList.remove(selected);
    }
    @FXML private void handleAddHeader() { headersList.add(new KeyValuePair("", "")); }
    @FXML private void handleRemoveHeader() {
        KeyValuePair selected = headersTable.getSelectionModel().getSelectedItem();
        if (selected != null) headersList.remove(selected);
    }

    // === Collections ===

    @FXML
    private void handleNewCollection() {
        TextInputDialog dialog = new TextInputDialog("New Collection");
        dialog.setTitle("New Collection");
        dialog.setHeaderText("Create a new collection");
        dialog.setContentText("Name:");
        dialog.getDialogPane().getStylesheets().add(
                getClass().getResource("/css/dark-theme.css").toExternalForm());

        dialog.showAndWait().ifPresent(name -> {
            CreateCollectionRequest req = new CreateCollectionRequest();
            req.setName(name);
            req.setDescription("");
            requestService.createCollection(req).thenAccept(resp -> {
                Platform.runLater(() -> {
                    if (resp != null && resp.isSuccess()) {
                        loadCollections();
                    } else {
                        String msg = resp != null ? resp.getMessage() : "Failed to create collection.";
                        AlertUtils.showError("Error", msg);
                    }
                });
            });
        });
    }

    private void loadCollections() {
        requestService.getCollections().thenAccept(response -> {
            Platform.runLater(() -> {
                if (response != null && response.isSuccess() && response.getData() != null) {
                    collectionData = response.getData();
                    updateCollectionsTree();
                }
            });
        });
    }

    private void updateCollectionsTree() {
        TreeItem<String> root = collectionsTree.getRoot();
        root.getChildren().clear();

        for (CollectionResponse col : collectionData) {
            TreeItem<String> colItem = new TreeItem<>("📁 " + col.getName()
                    + " (" + col.getRequestCount() + ")");
            colItem.setExpanded(false);

            // Load requests for this collection
            requestService.getCollectionRequests(col.getId()).thenAccept(resp -> {
                Platform.runLater(() -> {
                    if (resp != null && resp.isSuccess() && resp.getData() != null) {
                        collectionRequestsMap.put(col.getId(), resp.getData());
                        for (SavedRequestResponse req : resp.getData()) {
                            String methodIcon = getMethodIcon(req.getMethod());
                            colItem.getChildren().add(new TreeItem<>(
                                    methodIcon + " " + req.getName() + " — " + req.getUrl()));
                        }
                    }
                });
            });

            root.getChildren().add(colItem);
        }
    }

    private void loadSelectedCollectionItem() {
        TreeItem<String> selected = collectionsTree.getSelectionModel().getSelectedItem();
        if (selected == null || selected.getParent() == collectionsTree.getRoot()) return;

        // Find parent collection
        TreeItem<String> parent = selected.getParent();
        int colIndex = collectionsTree.getRoot().getChildren().indexOf(parent);
        if (colIndex < 0 || colIndex >= collectionData.size()) return;

        CollectionResponse col = collectionData.get(colIndex);
        List<SavedRequestResponse> requests = collectionRequestsMap.get(col.getId());
        if (requests == null) return;

        int reqIndex = parent.getChildren().indexOf(selected);
        if (reqIndex < 0 || reqIndex >= requests.size()) return;

        SavedRequestResponse req = requests.get(reqIndex);
        populateRequestForm(req.getMethod(), req.getUrl(), req.getHeaders(), req.getBody());
    }

    // === History ===

    private void loadHistory() {
        requestService.getHistory().thenAccept(response -> {
            Platform.runLater(() -> {
                if (response != null && response.isSuccess() && response.getData() != null) {
                    historyData = response.getData();
                    ObservableList<String> items = FXCollections.observableArrayList();
                    for (HistoryResponse h : historyData) {
                        String methodIcon = getMethodIcon(h.getMethod());
                        items.add(String.format("%s %s  [%d]  %dms",
                                methodIcon, truncate(h.getUrl(), 35),
                                h.getStatusCode() != null ? h.getStatusCode() : 0,
                                h.getDurationMs() != null ? h.getDurationMs() : 0));
                    }
                    historyList.setItems(items);
                }
            });
        });
    }

    private void loadSelectedHistoryItem() {
        int index = historyList.getSelectionModel().getSelectedIndex();
        if (index < 0 || index >= historyData.size()) return;

        HistoryResponse h = historyData.get(index);
        populateRequestForm(h.getMethod(), h.getUrl(), null, h.getRequestBody());
    }

    private void populateRequestForm(String method, String url, Map<String, String> headers, String body) {
        if (method != null) methodSelector.setValue(method.toUpperCase());
        if (url != null) urlField.setText(url);
        if (body != null) requestBodyArea.setText(body);
        if (headers != null) {
            headersList.clear();
            headers.forEach((k, v) -> headersList.add(new KeyValuePair(k, v)));
        }
    }

    // === Navigation ===

    @FXML
    private void handleSettings() {
        Stage stage = (Stage) mainBorderPane.getScene().getWindow();
        NavigationManager.navigateTo("/fxml/settings.fxml", stage);
    }

    @FXML
    private void handleLogout() {
        SessionManager.getInstance().clearSession();
        Stage stage = (Stage) mainBorderPane.getScene().getWindow();
        NavigationManager.navigateTo("/fxml/login.fxml", stage, 500, 650);
    }

    // === Helpers ===

    private void clearResponseDisplay() {
        statusCodeLabel.setText("");
        statusCodeLabel.getStyleClass().removeAll("status-success", "status-error", "status-warning", "status-redirect");
        responseTimeLabel.setText("");
        responseSizeLabel.setText("");
        responseBodyArea.setText("");
        responseHeadersList.clear();
        aiSummaryLabel.setText("");
        aiSeverityLabel.setText("");
        aiSeverityLabel.getStyleClass().removeAll("ai-severity-info", "ai-severity-warning",
                "ai-severity-error", "ai-severity-critical");
        aiCausesListView.setItems(FXCollections.observableArrayList());
        aiFixesListView.setItems(FXCollections.observableArrayList());
        aiExplanationLabel.setText("");
    }

    private void showLoading(boolean show) {
        loadingOverlay.setVisible(show);
        loadingOverlay.setManaged(show);
        sendButton.setDisable(show);
    }

    private String getMethodIcon(String method) {
        if (method == null) return "●";
        return switch (method.toUpperCase()) {
            case "GET" -> "GET";
            case "POST" -> "POST";
            case "PUT" -> "PUT";
            case "DELETE" -> "DEL";
            default -> method;
        };
    }

    private String truncate(String text, int maxLen) {
        if (text == null) return "";
        return text.length() > maxLen ? text.substring(0, maxLen) + "..." : text;
    }
}
