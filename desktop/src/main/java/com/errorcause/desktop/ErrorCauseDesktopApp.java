package com.errorcause.desktop;

import com.errorcause.desktop.DesktopModels.*;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class ErrorCauseDesktopApp extends Application {

    private final ApiClient api = new ApiClient();
    private Stage primaryStage;

    // Navigation & main panes
    private BorderPane appRoot;
    private StackPane contentHost;
    private Label pageTitleLabel;
    private Label headerCorneliusBadge;
    private Label sidebarModelLabel;
    private Button navAnalyzeBtn;
    private Button navHistoryBtn;
    private Button navKbBtn;
    private Button navSettingsBtn;

    // Analyzer UI controls
    private TextField stackField;
    private TextArea errorInputArea;
    private Button analyzeBtn;
    private VBox waitingPane;
    private VBox resultPane;
    private Label resultEngineLabel;
    private Label resultKbLabel;
    private TextArea diagnosisArea;
    private Label detailTypeVal;
    private Label detailMsgVal;
    private Label detailFileVal;
    private Label detailLineVal;
    private Label detailCodeVal;
    private VBox reasonsBox;
    private Label analyzeStatusLabel;
    private AnalyzeErrorResponse currentAnalysis;

    // History / KB / Settings views
    private VBox historyListBox;
    private VBox kbListBox;
    private TextField ollamaUrlField;
    private TextField ollamaModelField;
    private TextField defaultStackField;
    private Label settingsStatusBanner;
    private VBox sessionsBox;

    private Node analyzeView;
    private Node historyView;
    private Node kbView;
    private Node settingsView;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        stage.setTitle("ErrorCause — Detecção de Erros (Operado por Cornelius AI)");
        stage.setMinWidth(1020);
        stage.setMinHeight(680);

        showAuthScene();
        stage.show();
    }

    private void showAuthScene() {
        VBox root = new VBox(18);
        root.setAlignment(Pos.CENTER);
        root.getStyleClass().add("auth-bg");
        root.setPadding(new Insets(36));

        HBox brandRow = new HBox(12);
        brandRow.setAlignment(Pos.CENTER);
        brandRow.getChildren().addAll(createLogoIcon(36), createBrandText(true));

        Label corneliusNote = new Label("● Operado por Cornelius AI • Motor Ollama Local (Desktop JavaFX)");
        corneliusNote.setStyle("-fx-text-fill: #86efac; -fx-font-size: 13px; -fx-font-weight: bold;");

        VBox card = new VBox(13);
        card.setMaxWidth(420);
        card.getStyleClass().add("auth-card");

        Label title = new Label("Entrar no ErrorCause");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #111827;");

        Label subtitle = new Label("Autenticação segura com Spring Security + JWT & JTI.");
        subtitle.getStyleClass().add("muted-text");

        ToggleGroup modeGroup = new ToggleGroup();
        ToggleButton loginTab = new ToggleButton("Entrar");
        ToggleButton registerTab = new ToggleButton("Criar conta");
        loginTab.setToggleGroup(modeGroup);
        registerTab.setToggleGroup(modeGroup);
        loginTab.setSelected(true);
        loginTab.setMaxWidth(Double.MAX_VALUE);
        registerTab.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(loginTab, Priority.ALWAYS);
        HBox.setHgrow(registerTab, Priority.ALWAYS);
        HBox tabs = new HBox(8, loginTab, registerTab);

        TextField apiField = new TextField(api.getBaseUrl());
        apiField.setPromptText("http://localhost:8085/api");

        TextField nameField = new TextField();
        nameField.setPromptText("Seu nome");
        VBox nameBox = new VBox(4, new Label("Nome"), nameField);
        nameBox.setVisible(false);
        nameBox.setManaged(false);

        TextField emailField = new TextField();
        emailField.setPromptText("voce@exemplo.com");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Mínimo de 6 caracteres");

        Label feedback = new Label();
        feedback.getStyleClass().add("error-banner");
        feedback.setWrapText(true);
        feedback.setVisible(false);
        feedback.setManaged(false);

        Button submitBtn = new Button("Entrar");
        submitBtn.getStyleClass().add("btn-primary");
        submitBtn.setMaxWidth(Double.MAX_VALUE);

        loginTab.setOnAction(e -> {
            title.setText("Entrar no ErrorCause");
            submitBtn.setText("Entrar");
            nameBox.setVisible(false);
            nameBox.setManaged(false);
            feedback.setVisible(false);
            feedback.setManaged(false);
        });

        registerTab.setOnAction(e -> {
            title.setText("Criar conta ErrorCause");
            submitBtn.setText("Criar conta e entrar");
            nameBox.setVisible(true);
            nameBox.setManaged(true);
            feedback.setVisible(false);
            feedback.setManaged(false);
        });

        submitBtn.setOnAction(e -> {
            api.setBaseUrl(apiField.getText().trim());
            boolean isRegister = registerTab.isSelected();
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String pass = passwordField.getText();

            if (email.isBlank() || pass.isBlank() || (isRegister && name.isBlank())) {
                feedback.setText("Preencha todos os campos obrigatórios.");
                feedback.setVisible(true);
                feedback.setManaged(true);
                return;
            }

            submitBtn.setDisable(true);
            feedback.setVisible(false);
            feedback.setManaged(false);

            CompletableFuture.runAsync(() -> {
                try {
                    if (isRegister) {
                        api.register(name, email, pass);
                    } else {
                        api.login(email, pass);
                    }
                    Platform.runLater(this::showMainWorkspaceScene);
                } catch (Exception ex) {
                    Platform.runLater(() -> {
                        submitBtn.setDisable(false);
                        feedback.setText(ex.getMessage());
                        feedback.setVisible(true);
                        feedback.setManaged(true);
                    });
                }
            });
        });

        card.getChildren().addAll(
                tabs,
                title,
                subtitle,
                feedback,
                new VBox(4, new Label("API Backend"), apiField),
                nameBox,
                new VBox(4, new Label("E-mail"), emailField),
                new VBox(4, new Label("Senha"), passwordField),
                submitBtn
        );

        root.getChildren().addAll(brandRow, corneliusNote, card);

        Scene scene = new Scene(root, 1140, 740);
        scene.getStylesheets().add(getClass().getResource("/desktop.css").toExternalForm());
        primaryStage.setScene(scene);
    }

    private void showMainWorkspaceScene() {
        appRoot = new BorderPane();

        // Sidebar matching mockup
        VBox sidebar = new VBox(12);
        sidebar.setPrefWidth(238);
        sidebar.getStyleClass().add("sidebar");

        HBox brandBox = new HBox(10, createLogoIcon(28), createBrandText(false));
        brandBox.setAlignment(Pos.CENTER_LEFT);
        brandBox.setPadding(new Insets(0, 0, 12, 2));

        navAnalyzeBtn = createNavButton("🔍  Analisar erro", true);
        navHistoryBtn = createNavButton("⏱  Histórico", false);
        navKbBtn = createNavButton("🗄  Base de Erros", false);
        navSettingsBtn = createNavButton("⚙  Configurações", false);

        navAnalyzeBtn.setOnAction(e -> switchTab("analyze"));
        navHistoryBtn.setOnAction(e -> {
            switchTab("history");
            refreshHistory();
        });
        navKbBtn.setOnAction(e -> {
            switchTab("kb");
            refreshKnowledgeBase();
        });
        navSettingsBtn.setOnAction(e -> {
            switchTab("settings");
            refreshSettings();
        });

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // Cornelius explicit indicator in sidebar
        VBox corneliusBox = new VBox(3);
        corneliusBox.getStyleClass().add("cornelius-sidebar-box");
        Label cTitle = new Label("● Cornelius Operando");
        cTitle.getStyleClass().add("cornelius-sidebar-title");
        Label cEngine = new Label("Motor: Ollama Local");
        cEngine.getStyleClass().add("cornelius-sidebar-sub");
        sidebarModelLabel = new Label("Modelo: llama3.2:latest");
        sidebarModelLabel.setStyle("-fx-text-fill: #e2e8f0; -fx-font-family: Consolas; -fx-font-size: 11px;");
        corneliusBox.getChildren().addAll(cTitle, cEngine, sidebarModelLabel);

        UserInfo user = api.getCurrentUser();
        Label userLabel = new Label(user != null ? user.name() + "\n" + user.email() : "Usuário autenticado");
        userLabel.setStyle("-fx-text-fill: #cbd5e1; -fx-font-size: 11.5px;");

        Button logoutBtn = new Button("Sair (revogar JWT/JTI)");
        logoutBtn.getStyleClass().add("btn-dark-logout");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setOnAction(e -> {
            CompletableFuture.runAsync(api::logout);
            showAuthScene();
        });

        sidebar.getChildren().addAll(
                brandBox,
                navAnalyzeBtn,
                navHistoryBtn,
                navKbBtn,
                navSettingsBtn,
                spacer,
                corneliusBox,
                userLabel,
                logoutBtn
        );

        // Main workspace
        VBox mainBox = new VBox(16);
        mainBox.getStyleClass().add("workspace");

        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);
        pageTitleLabel = new Label("Analisar erro");
        pageTitleLabel.getStyleClass().add("page-title");

        Region hSpacer = new Region();
        HBox.setHgrow(hSpacer, Priority.ALWAYS);

        headerCorneliusBadge = new Label("● Cornelius AI operando via Ollama Local");
        headerCorneliusBadge.getStyleClass().add("cornelius-badge");
        header.getChildren().addAll(pageTitleLabel, hSpacer, headerCorneliusBadge);

        analyzeView = buildAnalyzeView();
        historyView = buildHistoryView();
        kbView = buildKnowledgeBaseView();
        settingsView = buildSettingsView();

        contentHost = new StackPane(analyzeView);
        VBox.setVgrow(contentHost, Priority.ALWAYS);

        mainBox.getChildren().addAll(header, contentHost);

        appRoot.setLeft(sidebar);
        appRoot.setCenter(mainBox);

        Scene scene = new Scene(appRoot, 1180, 760);
        scene.getStylesheets().add(getClass().getResource("/desktop.css").toExternalForm());
        primaryStage.setScene(scene);

        refreshSettings();
    }

    private Node buildAnalyzeView() {
        HBox grid = new HBox(18);
        grid.setFillHeight(true);

        // Left Column: input + waiting/result
        VBox leftCol = new VBox(16);
        HBox.setHgrow(leftCol, Priority.ALWAYS);

        VBox inputCard = new VBox(10);
        inputCard.getStyleClass().add("card");

        HBox sampleBar = new HBox(8);
        sampleBar.setAlignment(Pos.CENTER_LEFT);
        Label pasteLabel = new Label("Cole a mensagem de erro ou stack trace");
        pasteLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Button sampleJava = new Button("Ex.: Java NPE");
        sampleJava.getStyleClass().add("btn-secondary");
        sampleJava.setOnAction(e -> {
            stackField.setText("Java 22 / Spring Boot 3");
            errorInputArea.setText("""
                    java.lang.NullPointerException: Cannot invoke "com.errorcause.repository.UserRepository.findByEmail(String)" because "this.userRepository" is null
                    \tat com.errorcause.service.AuthService.authenticate(AuthService.java:47)""");
        });

        Button sampleFx = new Button("Ex.: JavaFX Thread");
        sampleFx.getStyleClass().add("btn-secondary");
        sampleFx.setOnAction(e -> {
            stackField.setText("JavaFX 22");
            errorInputArea.setText("""
                    java.lang.IllegalStateException: Not on FX application thread; currentThread = HttpClient-1-Worker-0
                    \tat javafx.graphics/com.sun.javafx.tk.Toolkit.checkFxUserThread(Toolkit.java:295)""");
        });

        sampleBar.getChildren().addAll(pasteLabel, sp, sampleJava, sampleFx);

        stackField = new TextField("Java / Spring Boot / JavaFX / PostgreSQL");
        stackField.setPromptText("Ambiente / Stack (ex.: Java 22, Spring Boot, React, PostgreSQL)");

        errorInputArea = new TextArea();
        errorInputArea.setPromptText("Cole aqui o erro, exceção ou stack trace...");
        errorInputArea.setPrefRowCount(5);
        errorInputArea.setWrapText(true);
        errorInputArea.getStyleClass().add("code-input");

        analyzeStatusLabel = new Label();
        analyzeStatusLabel.getStyleClass().add("error-banner");
        analyzeStatusLabel.setVisible(false);
        analyzeStatusLabel.setManaged(false);

        HBox actionBar = new HBox(10);
        actionBar.setAlignment(Pos.CENTER_LEFT);
        Label corneliusFoot = new Label("Diagnóstico conduzido pelo Cornelius cruzando a base local");
        corneliusFoot.getStyleClass().add("muted-text");
        Region sp2 = new Region();
        HBox.setHgrow(sp2, Priority.ALWAYS);

        Button clearBtn = new Button("Limpar");
        clearBtn.getStyleClass().add("btn-secondary");
        clearBtn.setOnAction(e -> clearAnalysis());

        analyzeBtn = new Button("Analisar com Cornelius");
        analyzeBtn.getStyleClass().add("btn-primary");
        analyzeBtn.setOnAction(e -> runAnalysis());

        actionBar.getChildren().addAll(corneliusFoot, sp2, clearBtn, analyzeBtn);
        inputCard.getChildren().addAll(sampleBar, stackField, errorInputArea, analyzeStatusLabel, actionBar);

        // Waiting card matching mockup
        waitingPane = new VBox(10);
        waitingPane.setAlignment(Pos.CENTER);
        waitingPane.getStyleClass().add("card");
        VBox.setVgrow(waitingPane, Priority.ALWAYS);

        Label waitingIcon = new Label("</>");
        waitingIcon.setStyle("-fx-font-size: 38px; -fx-font-weight: bold; -fx-text-fill: #16a34a; -fx-border-color: #1e293b; -fx-border-width: 2.5; -fx-border-radius: 12; -fx-padding: 16 20 16 20;");
        Label waitingTitle = new Label("Aguardando análise");
        waitingTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #111827;");
        Label waitingDesc = new Label("Envie seu log ou descreva o erro para começar a análise.");
        waitingDesc.getStyleClass().add("muted-text");
        Label waitingEngine = new Label("Operado por Cornelius AI • Motor local Ollama");
        waitingEngine.getStyleClass().add("ok-banner");
        waitingPane.getChildren().addAll(waitingIcon, waitingTitle, waitingDesc, waitingEngine);

        // Result card
        resultPane = new VBox(10);
        resultPane.getStyleClass().add("card");
        resultPane.setVisible(false);
        resultPane.setManaged(false);
        VBox.setVgrow(resultPane, Priority.ALWAYS);

        HBox resHeader = new HBox(10);
        resHeader.setAlignment(Pos.CENTER_LEFT);
        resultEngineLabel = new Label("Cornelius AI (via Ollama Local)");
        resultEngineLabel.setStyle("-fx-background-color: #111827; -fx-text-fill: #86efac; -fx-font-weight: bold; -fx-padding: 5 11 5 11; -fx-background-radius: 999; -fx-font-size: 12px;");
        resultKbLabel = new Label();
        resultKbLabel.setStyle("-fx-background-color: #ecfdf5; -fx-text-fill: #166534; -fx-font-weight: bold; -fx-padding: 5 10 5 10; -fx-background-radius: 999; -fx-font-size: 11.5px;");
        Region sp3 = new Region();
        HBox.setHgrow(sp3, Priority.ALWAYS);
        Button copyBtn = new Button("Copiar resposta");
        copyBtn.getStyleClass().add("btn-secondary");
        copyBtn.setOnAction(e -> {
            if (currentAnalysis != null && currentAnalysis.corneliusResponse() != null) {
                ClipboardContent cc = new ClipboardContent();
                cc.putString(currentAnalysis.corneliusResponse());
                Clipboard.getSystemClipboard().setContent(cc);
                copyBtn.setText("Copiado!");
            }
        });
        resHeader.getChildren().addAll(resultEngineLabel, resultKbLabel, sp3, copyBtn);

        diagnosisArea = new TextArea();
        diagnosisArea.setEditable(false);
        diagnosisArea.setWrapText(true);
        diagnosisArea.getStyleClass().add("diagnosis-output");
        VBox.setVgrow(diagnosisArea, Priority.ALWAYS);

        resultPane.getChildren().addAll(resHeader, diagnosisArea);

        leftCol.getChildren().addAll(inputCard, waitingPane, resultPane);

        // Right Column: Detalhes do erro + Possíveis motivos (exact mockup!)
        VBox rightCol = new VBox(16);
        rightCol.setPrefWidth(320);
        rightCol.setMinWidth(290);

        VBox detailsCard = new VBox(10);
        detailsCard.getStyleClass().add("card");
        Label detTitle = new Label("Detalhes do erro");
        detTitle.getStyleClass().add("card-title");

        detailTypeVal = new Label("—");
        detailMsgVal = new Label("—");
        detailMsgVal.setWrapText(true);
        detailFileVal = new Label("—");
        detailLineVal = new Label("—");
        detailCodeVal = new Label("—");
        detailCodeVal.getStyleClass().add("detail-code");

        GridPane detGrid = new GridPane();
        detGrid.setHgap(10);
        detGrid.setVgap(10);
        ColumnConstraints c1 = new ColumnConstraints(74);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setHgrow(Priority.ALWAYS);
        detGrid.getColumnConstraints().addAll(c1, c2);

        addDetailRow(detGrid, 0, "Tipo:", detailTypeVal);
        addDetailRow(detGrid, 1, "Mensagem:", detailMsgVal);
        addDetailRow(detGrid, 2, "Arquivo:", detailFileVal);
        addDetailRow(detGrid, 3, "Linha:", detailLineVal);
        addDetailRow(detGrid, 4, "Código:", detailCodeVal);

        detailsCard.getChildren().addAll(detTitle, detGrid);

        VBox reasonsCard = new VBox(10);
        reasonsCard.getStyleClass().add("card");
        Label reaTitle = new Label("Possíveis motivos");
        reaTitle.getStyleClass().add("card-title");
        reasonsBox = new VBox(8);
        setDefaultReasons();
        reasonsCard.getChildren().addAll(reaTitle, reasonsBox);

        rightCol.getChildren().addAll(detailsCard, reasonsCard);

        grid.getChildren().addAll(leftCol, rightCol);
        return grid;
    }

    private void addDetailRow(GridPane grid, int row, String key, Label valueLabel) {
        Label k = new Label(key);
        k.getStyleClass().add("detail-key");
        if (valueLabel.getStyleClass().isEmpty()) {
            valueLabel.getStyleClass().add("detail-val");
        }
        grid.add(k, 0, row);
        grid.add(valueLabel, 1, row);
    }

    private void setDefaultReasons() {
        reasonsBox.getChildren().clear();
        for (String r : List.of("Erro de sintaxe", "Dependência ausente", "Variável indefinida", "Permissão negada", "Falha na requisição")) {
            Label l = new Label("•  " + r);
            l.getStyleClass().add("reason-default");
            reasonsBox.getChildren().add(l);
        }
    }

    private void runAnalysis() {
        String text = errorInputArea.getText();
        if (text == null || text.isBlank()) {
            analyzeStatusLabel.setText("Cole a mensagem de erro ou stack trace antes de analisar.");
            analyzeStatusLabel.setVisible(true);
            analyzeStatusLabel.setManaged(true);
            return;
        }

        analyzeStatusLabel.setVisible(false);
        analyzeStatusLabel.setManaged(false);
        analyzeBtn.setDisable(true);
        analyzeBtn.setText("Cornelius analisando...");

        String stack = stackField.getText();

        CompletableFuture.runAsync(() -> {
            try {
                AnalyzeErrorResponse res = api.analyzeError(text, stack);
                Platform.runLater(() -> {
                    analyzeBtn.setDisable(false);
                    analyzeBtn.setText("Analisar com Cornelius");
                    applyAnalysisToUI(res);
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    analyzeBtn.setDisable(false);
                    analyzeBtn.setText("Analisar com Cornelius");
                    analyzeStatusLabel.setText(ex.getMessage());
                    analyzeStatusLabel.setVisible(true);
                    analyzeStatusLabel.setManaged(true);
                });
            }
        });
    }

    private void applyAnalysisToUI(AnalyzeErrorResponse res) {
        this.currentAnalysis = res;
        waitingPane.setVisible(false);
        waitingPane.setManaged(false);
        resultPane.setVisible(true);
        resultPane.setManaged(true);

        resultEngineLabel.setText(res.engineLabel() != null ? res.engineLabel() : "Cornelius AI (via Ollama Local)");
        resultKbLabel.setText(res.matchedFromKb()
                ? "Base Local: " + (res.matchedKbSummary() != null ? res.matchedKbSummary() : "Correspondência encontrada")
                : "Análise Geral (sem match direto na base)");

        diagnosisArea.setText(res.corneliusResponse());

        if (res.details() != null) {
            detailTypeVal.setText(safe(res.details().type()));
            detailMsgVal.setText(safe(res.details().message()));
            detailFileVal.setText(safe(res.details().file()));
            detailLineVal.setText(safe(res.details().line()));
            detailCodeVal.setText(safe(res.details().code()));
        }

        reasonsBox.getChildren().clear();
        if (res.possibleReasons() != null && !res.possibleReasons().isEmpty()) {
            for (String r : res.possibleReasons()) {
                Label l = new Label("●  " + r);
                l.getStyleClass().add("reason-pill");
                l.setMaxWidth(Double.MAX_VALUE);
                reasonsBox.getChildren().add(l);
            }
        } else {
            setDefaultReasons();
        }
    }

    private void clearAnalysis() {
        currentAnalysis = null;
        errorInputArea.clear();
        waitingPane.setVisible(true);
        waitingPane.setManaged(true);
        resultPane.setVisible(false);
        resultPane.setManaged(false);
        detailTypeVal.setText("—");
        detailMsgVal.setText("—");
        detailFileVal.setText("—");
        detailLineVal.setText("—");
        detailCodeVal.setText("—");
        setDefaultReasons();
    }

    private Node buildHistoryView() {
        VBox box = new VBox(12);
        Button refreshBtn = new Button("Atualizar histórico");
        refreshBtn.getStyleClass().add("btn-secondary");
        refreshBtn.setOnAction(e -> refreshHistory());

        historyListBox = new VBox(10);
        ScrollPane scroll = new ScrollPane(historyListBox);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        box.getChildren().addAll(refreshBtn, scroll);
        return box;
    }

    private void refreshHistory() {
        CompletableFuture.runAsync(() -> {
            try {
                List<AnalyzeErrorResponse> list = api.getHistory();
                Platform.runLater(() -> {
                    historyListBox.getChildren().clear();
                    if (list.isEmpty()) {
                        Label empty = new Label("Nenhuma análise salva ainda.");
                        empty.getStyleClass().add("muted-text");
                        historyListBox.getChildren().add(empty);
                        return;
                    }
                    for (AnalyzeErrorResponse item : list) {
                        HBox row = new HBox(12);
                        row.getStyleClass().add("card");
                        row.setAlignment(Pos.CENTER_LEFT);

                        VBox info = new VBox(4);
                        HBox.setHgrow(info, Priority.ALWAYS);
                        Label t = new Label((item.details() != null ? safe(item.details().type()) : "Erro")
                                + "  •  " + safe(item.environmentStack()));
                        t.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
                        Label msg = new Label(item.details() != null ? safe(item.details().message()) : safe(item.rawError()));
                        msg.getStyleClass().add("muted-text");
                        msg.setWrapText(true);
                        Label meta = new Label("Motor: " + safe(item.engineLabel()) + " | Modelo: " + safe(item.modelUsed()));
                        meta.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #16a34a;");
                        info.getChildren().addAll(t, msg, meta);

                        Button openBtn = new Button("Abrir");
                        openBtn.getStyleClass().add("btn-primary");
                        openBtn.setOnAction(ev -> {
                            errorInputArea.setText(item.rawError());
                            stackField.setText(item.environmentStack());
                            applyAnalysisToUI(item);
                            switchTab("analyze");
                        });

                        Button delBtn = new Button("Excluir");
                        delBtn.getStyleClass().add("btn-secondary");
                        delBtn.setOnAction(ev -> CompletableFuture.runAsync(() -> {
                            try {
                                api.deleteHistory(item.id());
                                Platform.runLater(this::refreshHistory);
                            } catch (Exception ignored) {
                            }
                        }));

                        row.getChildren().addAll(info, openBtn, delBtn);
                        historyListBox.getChildren().add(row);
                    }
                });
            } catch (Exception ignored) {
            }
        });
    }

    private Node buildKnowledgeBaseView() {
        VBox box = new VBox(12);

        VBox addCard = new VBox(8);
        addCard.getStyleClass().add("card");
        Label addTitle = new Label("Adicionar registro na Base de Erros Local (consultada pelo Cornelius)");
        addTitle.getStyleClass().add("card-title");

        TextField kbTitle = new TextField();
        kbTitle.setPromptText("Título do erro");
        TextField kbType = new TextField();
        kbType.setPromptText("Tipo (ex.: NullPointerException)");
        TextField kbStack = new TextField();
        kbStack.setPromptText("Stack (ex.: Java / Spring Boot)");
        TextField kbKeywords = new TextField();
        kbKeywords.setPromptText("Palavras-chave separadas por vírgula");
        TextField kbCause = new TextField();
        kbCause.setPromptText("Causa conhecida");
        TextField kbSteps = new TextField();
        kbSteps.setPromptText("Passos de debug e resolução");
        TextField kbChecks = new TextField();
        kbChecks.setPromptText("O que verificar se persistir");

        HBox row1 = new HBox(8, kbTitle, kbType, kbStack);
        HBox.setHgrow(kbTitle, Priority.ALWAYS);
        HBox.setHgrow(kbType, Priority.ALWAYS);
        HBox.setHgrow(kbStack, Priority.ALWAYS);

        Button saveKbBtn = new Button("Salvar na Base de Erros");
        saveKbBtn.getStyleClass().add("btn-primary");
        saveKbBtn.setOnAction(e -> {
            if (kbTitle.getText().isBlank() || kbType.getText().isBlank() || kbCause.getText().isBlank()) return;
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("title", kbTitle.getText());
            payload.put("errorType", kbType.getText());
            payload.put("errorCode", "");
            payload.put("stackTag", kbStack.getText().isBlank() ? "Geral" : kbStack.getText());
            payload.put("keywords", kbKeywords.getText().isBlank() ? kbType.getText() : kbKeywords.getText());
            payload.put("rootCause", kbCause.getText());
            payload.put("debugSteps", kbSteps.getText().isBlank() ? "Verifique o stack trace e os logs." : kbSteps.getText());
            payload.put("verificationChecks", kbChecks.getText().isBlank() ? "Confirme ambiente e variáveis." : kbChecks.getText());

            CompletableFuture.runAsync(() -> {
                try {
                    api.createKnowledgeEntry(payload);
                    Platform.runLater(() -> {
                        kbTitle.clear();
                        kbType.clear();
                        kbStack.clear();
                        kbKeywords.clear();
                        kbCause.clear();
                        kbSteps.clear();
                        kbChecks.clear();
                        refreshKnowledgeBase();
                    });
                } catch (Exception ignored) {
                }
            });
        });

        addCard.getChildren().addAll(addTitle, row1, kbKeywords, kbCause, kbSteps, kbChecks, saveKbBtn);

        kbListBox = new VBox(10);
        ScrollPane scroll = new ScrollPane(kbListBox);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        box.getChildren().addAll(addCard, scroll);
        return box;
    }

    private void refreshKnowledgeBase() {
        CompletableFuture.runAsync(() -> {
            try {
                List<KnowledgeEntry> entries = api.getKnowledgeBase();
                Platform.runLater(() -> {
                    kbListBox.getChildren().clear();
                    for (KnowledgeEntry entry : entries) {
                        VBox card = new VBox(4);
                        card.getStyleClass().add("card");
                        Label head = new Label(entry.title() + "  [" + entry.errorType() + " • " + entry.stackTag() + "]");
                        head.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
                        Label cause = new Label(entry.rootCause());
                        cause.setWrapText(true);
                        cause.getStyleClass().add("muted-text");
                        Label kw = new Label("Keywords: " + entry.keywords());
                        kw.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #16a34a;");
                        card.getChildren().addAll(head, cause, kw);
                        kbListBox.getChildren().add(card);
                    }
                });
            } catch (Exception ignored) {
            }
        });
    }

    private Node buildSettingsView() {
        HBox grid = new HBox(18);

        VBox ollamaCard = new VBox(12);
        ollamaCard.getStyleClass().add("card");
        HBox.setHgrow(ollamaCard, Priority.ALWAYS);

        Label title = new Label("Motor Cornelius (Ollama Local)");
        title.getStyleClass().add("card-title");

        settingsStatusBanner = new Label("Verificando conexão com Ollama...");
        settingsStatusBanner.getStyleClass().add("ok-banner");
        settingsStatusBanner.setWrapText(true);

        ollamaUrlField = new TextField("http://localhost:11434");
        ollamaModelField = new TextField("llama3.2:latest");
        defaultStackField = new TextField("Java / Spring Boot / JavaFX / PostgreSQL");

        Button saveBtn = new Button("Salvar configurações");
        saveBtn.getStyleClass().add("btn-primary");
        saveBtn.setOnAction(e -> CompletableFuture.runAsync(() -> {
            try {
                SettingsResponse updated = api.updateSettings(
                        ollamaUrlField.getText().trim(),
                        ollamaModelField.getText().trim(),
                        defaultStackField.getText().trim()
                );
                Platform.runLater(() -> applySettingsToUI(updated));
            } catch (Exception ex) {
                Platform.runLater(() -> settingsStatusBanner.setText("Erro: " + ex.getMessage()));
            }
        }));

        ollamaCard.getChildren().addAll(
                title,
                settingsStatusBanner,
                new VBox(4, new Label("URL do Ollama Local"), ollamaUrlField),
                new VBox(4, new Label("Modelo Ollama (Cornelius)"), ollamaModelField),
                new VBox(4, new Label("Stack padrão"), defaultStackField),
                saveBtn
        );

        VBox secCard = new VBox(12);
        secCard.getStyleClass().add("card");
        secCard.setPrefWidth(380);
        Label secTitle = new Label("Sessões JWT & JTI Ativas");
        secTitle.getStyleClass().add("card-title");
        sessionsBox = new VBox(8);

        Button revokeAllBtn = new Button("Revogar todas as sessões (JTIs)");
        revokeAllBtn.getStyleClass().add("btn-danger");
        revokeAllBtn.setOnAction(e -> CompletableFuture.runAsync(() -> {
            try {
                api.logoutAll();
            } catch (Exception ignored) {
            }
            Platform.runLater(this::showAuthScene);
        }));

        secCard.getChildren().addAll(secTitle, sessionsBox, revokeAllBtn);

        grid.getChildren().addAll(ollamaCard, secCard);
        return grid;
    }

    private void refreshSettings() {
        CompletableFuture.runAsync(() -> {
            try {
                SettingsResponse s = api.getSettings();
                List<SessionInfo> sess = api.getSessions();
                Platform.runLater(() -> {
                    applySettingsToUI(s);
                    sessionsBox.getChildren().clear();
                    for (SessionInfo si : sess) {
                        Label l = new Label("[" + si.clientType() + (si.current() ? " • ATUAL" : "") + "]\nJTI: " + si.jti());
                        l.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-border-radius: 8; -fx-padding: 8; -fx-font-family: Consolas; -fx-font-size: 11px;");
                        l.setMaxWidth(Double.MAX_VALUE);
                        sessionsBox.getChildren().add(l);
                    }
                });
            } catch (Exception ignored) {
            }
        });
    }

    private void applySettingsToUI(SettingsResponse s) {
        if (s == null) return;
        ollamaUrlField.setText(safe(s.ollamaBaseUrl()));
        ollamaModelField.setText(safe(s.ollamaModel()));
        defaultStackField.setText(safe(s.defaultStack()));
        settingsStatusBanner.setText(safe(s.statusMessage()));
        sidebarModelLabel.setText("Modelo: " + safe(s.ollamaModel()));
        headerCorneliusBadge.setText((s.ollamaOnline() ? "● " : "○ ") + "Cornelius AI operando via Ollama Local (" + safe(s.ollamaModel()) + ")");
    }

    private void switchTab(String tab) {
        setNavActive(navAnalyzeBtn, "analyze".equals(tab));
        setNavActive(navHistoryBtn, "history".equals(tab));
        setNavActive(navKbBtn, "kb".equals(tab));
        setNavActive(navSettingsBtn, "settings".equals(tab));

        switch (tab) {
            case "history" -> {
                pageTitleLabel.setText("Histórico de análises");
                contentHost.getChildren().setAll(historyView);
            }
            case "kb" -> {
                pageTitleLabel.setText("Base de Erros Local");
                contentHost.getChildren().setAll(kbView);
            }
            case "settings" -> {
                pageTitleLabel.setText("Configurações");
                contentHost.getChildren().setAll(settingsView);
            }
            default -> {
                pageTitleLabel.setText("Analisar erro");
                contentHost.getChildren().setAll(analyzeView);
            }
        }
    }

    private Button createNavButton(String text, boolean active) {
        Button b = new Button(text);
        b.setMaxWidth(Double.MAX_VALUE);
        setNavActive(b, active);
        return b;
    }

    private void setNavActive(Button btn, boolean active) {
        btn.getStyleClass().removeAll("nav-btn", "nav-btn-active");
        btn.getStyleClass().add(active ? "nav-btn-active" : "nav-btn");
    }

    private Node createLogoIcon(double size) {
        Pane pane = new Pane();
        pane.setPrefSize(size, size);
        pane.setMinSize(size, size);
        pane.setMaxSize(size, size);

        double r = size * 0.34;
        Circle lens = new Circle(size * 0.42, size * 0.42, r);
        lens.setFill(Color.web("#22c55e", 0.14));
        lens.setStroke(Color.web("#22c55e"));
        lens.setStrokeWidth(3.0);

        Line handle = new Line(size * 0.66, size * 0.66, size * 0.90, size * 0.90);
        handle.setStroke(Color.web("#16a34a"));
        handle.setStrokeWidth(4.0);

        Label code = new Label("</>");
        code.setFont(Font.font("Consolas", FontWeight.BOLD, size * 0.28));
        code.setTextFill(Color.web("#22c55e"));
        code.setLayoutX(size * 0.19);
        code.setLayoutY(size * 0.25);

        pane.getChildren().addAll(lens, handle, code);
        return pane;
    }

    private Node createBrandText(boolean large) {
        Label err = new Label("Error");
        Label cause = new Label("Cause");
        if (large) {
            err.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");
            cause.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: #22c55e;");
        } else {
            err.getStyleClass().add("brand-title-white");
            cause.getStyleClass().add("brand-title-green");
        }
        HBox title = new HBox(err, cause);
        Label sub = new Label("Detecção de erros");
        sub.getStyleClass().add("brand-subtitle");
        return new VBox(1, title, sub);
    }

    private String safe(String val) {
        return (val == null || val.isBlank()) ? "—" : val;
    }
}
