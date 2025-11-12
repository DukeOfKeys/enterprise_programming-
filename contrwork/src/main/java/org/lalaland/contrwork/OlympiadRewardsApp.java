package org.lalaland.contrwork;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.util.HashMap;
import java.util.Map;

public class OlympiadRewardsApp extends Application {

    private Map<String, CheckBox> congratulatorCheckBoxes;
    private GiftSelectionBox giftSelectionBox;
    private RadioButton rbConcertYes;
    private RadioButton rbConcertNo;
    private CheckBox cbRegularClient;
    private Label lblTotalCost;
    private TextArea txtOrderDetails;

    private GiftDataManager dataManager;
    private OrderCalculator calculator;
    private String selectedCongratulator = "";

    @Override
    public void start(Stage primaryStage) {
        // Инициализация данных и калькулятора
        dataManager = new GiftDataManager();
        calculator = new OrderCalculator();
        congratulatorCheckBoxes = new HashMap<>();

        // Главный контейнер
        VBox mainContainer = new VBox();
        mainContainer.setStyle("-fx-background-color: " + UIHelper.BACKGROUND_COLOR + ";");

        // Заголовок
        HBox header = UIHelper.createHeader();

        // Содержимое (компактное)
        VBox contentContainer = new VBox(12);
        contentContainer.setPadding(new Insets(15));
        contentContainer.setStyle("-fx-background-color: " + UIHelper.BACKGROUND_COLOR + ";");

        // Секции
        TitledPane congratulatorSection = createCongratulatorSection();
        TitledPane giftSection = createGiftSection();
        TitledPane concertSection = createConcertSection();
        TitledPane clientSection = createClientSection();
        TitledPane resultsSection = createResultsSection();

        // Добавление всех секций
        contentContainer.getChildren().addAll(
                congratulatorSection,
                giftSection,
                concertSection,
                clientSection,
                resultsSection
        );

        // ScrollPane для прокрутки
        ScrollPane scrollPane = new ScrollPane(contentContainer);
        scrollPane.setStyle(
                "-fx-background-color: " + UIHelper.BACKGROUND_COLOR + ";" +
                        "-fx-control-inner-background: " + UIHelper.BACKGROUND_COLOR + ";"
        );
        scrollPane.setFitToWidth(true);
        scrollPane.setPannable(true);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        // Добавление в главный контейнер
        mainContainer.getChildren().addAll(header, scrollPane);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        // Создание сцены с оптимальными размерами
        Scene scene = new Scene(mainContainer, 700, 800);

        primaryStage.setTitle("Награждение победителей олимпиады");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(650);
        primaryStage.setMinHeight(550);
        primaryStage.setMaximized(false);
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    private TitledPane createCongratulatorSection() {
        TitledPane section = UIHelper.createStyledSection("👤 Поздравитель");
        VBox content = (VBox) section.getContent();
        content.setSpacing(6);

        // Динамически создаем чекбоксы из загруженных данных
        for (String congName : dataManager.getAllCongratulators().keySet()) {
            CheckBox checkBox = UIHelper.createStyledCheckBox(congName);
            congratulatorCheckBoxes.put(congName, checkBox);
            checkBox.setOnAction(e -> handleCongratulatorSelection(congName, checkBox));
            content.getChildren().add(checkBox);
        }

        return section;
    }

    private void handleCongratulatorSelection(String congName, CheckBox selected) {
        if (selected.isSelected()) {
            // Снимаем выделение со всех остальных чекбоксов
            for (CheckBox cb : congratulatorCheckBoxes.values()) {
                if (cb != selected) {
                    cb.setSelected(false);
                }
            }
            selectedCongratulator = congName;
            calculator.setSelectedCongratulator(congName);
            updateGiftList();
        } else {
            selectedCongratulator = "";
            calculator.setSelectedCongratulator("");
            giftSelectionBox.clearSelection();
            calculator.clearSelectedGifts();
        }
        updateResults();
    }

    private TitledPane createGiftSection() {
        TitledPane section = UIHelper.createStyledSection("🎁 Подарки");
        VBox content = (VBox) section.getContent();
        content.setSpacing(8);

        Label instruction = UIHelper.createStyledLabel(
                "Выберите один или несколько подарков",
                "10",
                UIHelper.TEXT_SECONDARY
        );

        giftSelectionBox = new GiftSelectionBox();
        giftSelectionBox.setPrefHeight(45);

        // Обработчик изменения выбора
        giftSelectionBox.getSelectedItems().addListener((javafx.collections.ListChangeListener<Gift>) change -> {
            calculator.clearSelectedGifts();
            giftSelectionBox.getSelectedItems().forEach(calculator::addSelectedGift);
            updateResults();
        });

        content.getChildren().addAll(instruction, giftSelectionBox);

        return section;
    }

    private TitledPane createConcertSection() {
        TitledPane section = UIHelper.createStyledSection("🎵 Концерт (20 000 р.)");
        VBox content = (VBox) section.getContent();
        content.setSpacing(6);

        ToggleGroup concertGroup = new ToggleGroup();

        rbConcertYes = UIHelper.createStyledRadioButton("Да, добавить");
        rbConcertYes.setToggleGroup(concertGroup);
        rbConcertYes.setStyle(rbConcertYes.getStyle() + "-fx-text-fill: " + UIHelper.SUCCESS_COLOR + ";");
        rbConcertYes.setOnAction(e -> {
            calculator.setHasConcert(true);
            updateResults();
        });

        rbConcertNo = UIHelper.createStyledRadioButton("Нет");
        rbConcertNo.setToggleGroup(concertGroup);
        rbConcertNo.setSelected(true);
        rbConcertNo.setOnAction(e -> {
            calculator.setHasConcert(false);
            updateResults();
        });

        content.getChildren().addAll(rbConcertYes, rbConcertNo);
        return section;
    }

    private TitledPane createClientSection() {
        TitledPane section = UIHelper.createStyledSection("💎 Статус");
        VBox content = (VBox) section.getContent();

        cbRegularClient = UIHelper.createStyledCheckBox("Постоянный клиент (-10%)");
        cbRegularClient.setStyle(cbRegularClient.getStyle() + "-fx-text-fill: " + UIHelper.WARNING_COLOR + ";");
        cbRegularClient.setOnAction(e -> {
            calculator.setIsRegularClient(cbRegularClient.isSelected());
            updateResults();
        });

        content.getChildren().add(cbRegularClient);
        return section;
    }

    private TitledPane createResultsSection() {
        TitledPane section = UIHelper.createStyledSection("📊 Результат");
        VBox content = (VBox) section.getContent();
        content.setSpacing(10);

        lblTotalCost = UIHelper.createTotalCostLabel();

        Label detailsLabel = UIHelper.createStyledLabel(
                "Состав заказа:",
                "11",
                UIHelper.TEXT_PRIMARY
        );

        txtOrderDetails = UIHelper.createStyledTextArea();

        content.getChildren().addAll(lblTotalCost, detailsLabel, txtOrderDetails);
        VBox.setVgrow(txtOrderDetails, Priority.ALWAYS);

        return section;
    }

    private void updateGiftList() {
        giftSelectionBox.clearSelection();
        if (!selectedCongratulator.isEmpty()) {
            Congratulator congr = dataManager.getCongratulator(selectedCongratulator);
            if (congr != null) {
                giftSelectionBox.setItems(congr.getGifts());
            }
        }
        calculator.clearSelectedGifts();
        updateResults();
    }

    private void updateResults() {
        double total = calculator.calculateTotal();
        String details = calculator.getOrderDetails();

        lblTotalCost.setText("💰 Стоимость: " + String.format("%.2f", total) + " р.");
        txtOrderDetails.setText(details);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
