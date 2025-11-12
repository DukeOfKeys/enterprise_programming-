package org.lalaland.contrwork;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class CheckComboBox<T> extends ComboBox<T> {
    private ObservableList<T> allItems;
    private ObservableList<T> selectedItems;
    private VBox checkBoxContainer;
    private Label selectedLabel;
    private boolean isUpdating = false;

    public CheckComboBox() {
        super();
        this.allItems = FXCollections.observableArrayList();
        this.selectedItems = FXCollections.observableArrayList();
        initializeUI();
    }

    private void initializeUI() {
        // Создаем кастомный скин для ComboBox
        this.setStyle(
                "-fx-background-color: #FFFFFF;" +
                        "-fx-text-fill: #212121;" +
                        "-fx-border-color: #E0E0E0;" +
                        "-fx-border-width: 1.5;" +
                        "-fx-border-radius: 4;" +
                        "-fx-padding: 6px;" +
                        "-fx-font-size: 12px;" +
                        "-fx-cursor: hand;"
        );

        // Создаем контейнер с чекбоксами
        checkBoxContainer = new VBox(8);
        checkBoxContainer.setPadding(new Insets(8));
        checkBoxContainer.setStyle(
                "-fx-background-color: #FFFFFF;" +
                        "-fx-border-color: #E0E0E0;" +
                        "-fx-border-width: 1;"
        );

        // Создаем ScrollPane для списка
        ScrollPane scrollPane = new ScrollPane(checkBoxContainer);
        scrollPane.setStyle(
                "-fx-background-color: #FFFFFF;" +
                        "-fx-control-inner-background: #FFFFFF;" +
                        "-fx-padding: 0;"
        );
        scrollPane.setPrefHeight(200);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        // Устанавливаем контент как скин ComboBox
        this.setStyle(this.getStyle() +
                "-fx-max-width: infinity;" +
                "-fx-pref-height: 32;"
        );

        // Выставляем скин для отображения выбранных элементов
        updateDisplayLabel();
    }

    /**
     * Устанавливает все доступные элементы
     */
    public void setAllItems(ObservableList<T> items) {
        this.allItems = items;
        rebuildCheckBoxes();
    }

    /**
     * Перестраивает список чекбоксов
     */
    private void rebuildCheckBoxes() {
        checkBoxContainer.getChildren().clear();

        for (T item : allItems) {
            CheckBox checkBox = new CheckBox(item.toString());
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
                if (!isUpdating) {
                    if (newVal) {
                        if (!selectedItems.contains(item)) {
                            selectedItems.add(item);
                        }
                    } else {
                        selectedItems.remove(item);
                    }
                    updateDisplayLabel();
                }
            });

            checkBoxContainer.getChildren().add(checkBox);
        }
    }

    /**
     * Обновляет отображение выбранных элементов
     */
    private void updateDisplayLabel() {
        if (selectedItems.isEmpty()) {
            this.setPromptText("Выберите элементы...");
        } else if (selectedItems.size() == 1) {
            this.setValue(selectedItems.get(0));
        } else {
            this.setValue(null);
            this.setPromptText("Выбрано: " + selectedItems.size() + " элемент(ов)");
        }
    }

    /**
     * Получает список выбранных элементов
     */
    public ObservableList<T> getSelectedItems() {
        return selectedItems;
    }

    /**
     * Добавляет элемент в выбранные
     */
    public void addSelectedItem(T item) {
        if (!selectedItems.contains(item)) {
            selectedItems.add(item);
            rebuildCheckBoxes();
            updateDisplayLabel();
        }
    }

    /**
     * Удаляет элемент из выбранных
     */
    public void removeSelectedItem(T item) {
        selectedItems.remove(item);
        rebuildCheckBoxes();
        updateDisplayLabel();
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

