package org.lalaland.contrwork;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;

public class GiftSelectionBox extends VBox {
    private ObservableList<Gift> allItems;
    private ObservableList<Gift> selectedItems;
    private VBox checkBoxContainer;
    private Label selectedLabel;
    private Button toggleButton;
    private boolean isOpen = false;

    public GiftSelectionBox() {
        super();
        this.allItems = FXCollections.observableArrayList();
        this.selectedItems = FXCollections.observableArrayList();
        initializeUI();
    }

    private void initializeUI() {
        this.setSpacing(0);
        this.setPadding(Insets.EMPTY);
        this.setStyle("-fx-border-color: #E0E0E0; -fx-border-width: 1.5; -fx-border-radius: 4;");

        // Верхняя часть (кнопка)
        HBox topBar = new HBox();
        topBar.setPadding(new Insets(6));
        topBar.setStyle(
                "-fx-background-color: #FFFFFF;" +
                        "-fx-border-color: #E0E0E0;" +
                        "-fx-border-width: 0 0 0 0;"
        );

        selectedLabel = new Label("Выберите подарки...");
        selectedLabel.setStyle(
                "-fx-text-fill: #757575;" +
                        "-fx-font-size: 12px;"
        );

        toggleButton = new Button("▼");
        toggleButton.setStyle(
                "-fx-padding: 0 8 0 0;" +
                        "-fx-font-size: 10px;" +
                        "-fx-text-fill: #757575;" +
                        "-fx-background-color: transparent;" +
                        "-fx-border-width: 0;" +
                        "-fx-cursor: hand;"
        );
        toggleButton.setOnAction(e -> toggleDropdown());

        topBar.getChildren().addAll(selectedLabel, new javafx.scene.layout.Region(), toggleButton);
        HBox.setHgrow(selectedLabel, javafx.scene.layout.Priority.ALWAYS);

        // Контейнер с чекбоксами (по умолчанию скрыт)
        checkBoxContainer = new VBox(6);
        checkBoxContainer.setPadding(new Insets(8));
        checkBoxContainer.setStyle(
                "-fx-background-color: #F9F9F9;" +
                        "-fx-border-color: #E0E0E0;" +
                        "-fx-border-width: 1 0 0 0;"
        );
        checkBoxContainer.setVisible(false);
        checkBoxContainer.setManaged(false);

        this.getChildren().addAll(topBar, checkBoxContainer);
    }

    private void toggleDropdown() {
        isOpen = !isOpen;
        checkBoxContainer.setVisible(isOpen);
        checkBoxContainer.setManaged(isOpen);
        toggleButton.setText(isOpen ? "▲" : "▼");
    }

    /**
     * Устанавливает все доступные элементы
     */
    public void setItems(ObservableList<Gift> items) {
        this.allItems = items;
        rebuildCheckBoxes();
    }

    /**
     * Перестраивает список чекбоксов
     */
    private void rebuildCheckBoxes() {
        checkBoxContainer.getChildren().clear();

        if (allItems.isEmpty()) {
            Label emptyLabel = new Label("Нет доступных подарков");
            emptyLabel.setStyle("-fx-text-fill: #757575; -fx-font-size: 11px;");
            checkBoxContainer.getChildren().add(emptyLabel);
            return;
        }

        for (Gift item : allItems) {
            CheckBox checkBox = new CheckBox(item.getName() + " (" + String.format("%.0f", item.getPrice()) + " р.)");
            checkBox.setStyle(
                    "-fx-text-fill: #212121;" +
                            "-fx-font-size: 12px;" +
                            "-fx-padding: 4px;" +
                            "-fx-cursor: hand;"
            );

            // Проверяем, выбран ли этот элемент
            if (selectedItems.contains(item)) {
                checkBox.setSelected(true);
            }

            // Обработчик изменения состояния чекбокса
            checkBox.selectedProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal) {
                    if (!selectedItems.contains(item)) {
                        selectedItems.add(item);
                    }
                } else {
                    selectedItems.remove(item);
                }
                updateDisplayLabel();
            });

            checkBoxContainer.getChildren().add(checkBox);
        }
    }

    /**
     * Обновляет отображение выбранных элементов
     */
    private void updateDisplayLabel() {
        if (selectedItems.isEmpty()) {
            selectedLabel.setText("Выберите подарки...");
            selectedLabel.setStyle("-fx-text-fill: #757575; -fx-font-size: 12px;");
        } else if (selectedItems.size() == 1) {
            selectedLabel.setText(selectedItems.get(0).getName());
            selectedLabel.setStyle("-fx-text-fill: #212121; -fx-font-size: 12px;");
        } else {
            selectedLabel.setText("Выбрано подарков: " + selectedItems.size());
            selectedLabel.setStyle("-fx-text-fill: #212121; -fx-font-size: 12px;");
        }
    }

    /**
     * Получает список выбранных элементов
     */
    public ObservableList<Gift> getSelectedItems() {
        return selectedItems;
    }

    /**
     * Очищает выбранные элементы
     */
    public void clearSelection() {
        selectedItems.clear();
        rebuildCheckBoxes();
        updateDisplayLabel();
    }
}
