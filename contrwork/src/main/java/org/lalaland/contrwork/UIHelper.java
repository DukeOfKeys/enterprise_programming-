package org.lalaland.contrwork;

import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.geometry.Insets;
import javafx.util.Callback;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;

public class UIHelper {

    // Светлая цветовая палитра
    public static final String PRIMARY_COLOR = "#5E35B1";
    public static final String SECONDARY_COLOR = "#00BCD4";
    public static final String BACKGROUND_COLOR = "#F5F5F5";
    public static final String SURFACE_COLOR = "#FFFFFF";
    public static final String TEXT_PRIMARY = "#212121";
    public static final String TEXT_SECONDARY = "#757575";
    public static final String SUCCESS_COLOR = "#4CAF50";
    public static final String WARNING_COLOR = "#FF9800";
    public static final String BORDER_COLOR = "#E0E0E0";

    public static TitledPane createStyledSection(String title) {
        VBox content = new VBox(8);
        content.setPadding(new Insets(10));
        content.setStyle("-fx-background-color: " + SURFACE_COLOR + ";");

        TitledPane section = new TitledPane(title, content);
        section.setStyle(
                "-fx-text-fill: " + TEXT_PRIMARY + ";" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 0;" +
                        "-fx-border-color: " + PRIMARY_COLOR + ";" +
                        "-fx-border-width: 0 0 2 0;" +
                        "-fx-background-color: " + SURFACE_COLOR + ";"
        );
        section.setCollapsible(false);
        section.setAnimated(true);

        // Легкая тень
        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.web("#000000", 0.1));
        shadow.setRadius(5);
        shadow.setOffsetY(1);
        section.setEffect(shadow);

        return section;
    }

    public static CheckBox createStyledCheckBox(String text) {
        CheckBox checkBox = new CheckBox(text);
        checkBox.setStyle(
                "-fx-text-fill: " + TEXT_PRIMARY + ";" +
                        "-fx-font-size: 12px;" +
                        "-fx-padding: 4px;" +
                        "-fx-cursor: hand;"
        );
        return checkBox;
    }

    public static RadioButton createStyledRadioButton(String text) {
        RadioButton radioButton = new RadioButton(text);
        radioButton.setStyle(
                "-fx-text-fill: " + TEXT_PRIMARY + ";" +
                        "-fx-font-size: 12px;" +
                        "-fx-padding: 4px;" +
                        "-fx-cursor: hand;"
        );
        return radioButton;
    }

    public static ListView<Gift> createStyledGiftListView() {
        ListView<Gift> listView = new ListView<>();
        listView.setStyle(
                "-fx-background-color: " + SURFACE_COLOR + ";" +
                        "-fx-text-fill: " + TEXT_PRIMARY + ";" +
                        "-fx-border-color: " + BORDER_COLOR + ";" +
                        "-fx-border-width: 1.5;" +
                        "-fx-padding: 0;" +
                        "-fx-font-size: 12px;"
        );
        listView.setPrefHeight(120);
        listView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        // Кастомизируем ячейки для лучшего отображения
        listView.setCellFactory(param -> new ListCell<Gift>() {
            @Override
            protected void updateItem(Gift item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item.getName() + " — " + String.format("%.0f", item.getPrice()) + " р.");
                    setStyle(
                            "-fx-text-fill: " + TEXT_PRIMARY + ";" +
                                    "-fx-padding: 6px;" +
                                    "-fx-font-size: 12px;"
                    );
                }
            }
        });

        return listView;
    }

    public static ComboBox<Gift> createStyledComboBox() {
        ComboBox<Gift> comboBox = new ComboBox<>();
        comboBox.setStyle(
                "-fx-background-color: " + SURFACE_COLOR + ";" +
                        "-fx-text-fill: " + TEXT_PRIMARY + ";" +
                        "-fx-border-color: " + BORDER_COLOR + ";" +
                        "-fx-border-width: 1.5;" +
                        "-fx-border-radius: 4;" +
                        "-fx-padding: 6px;" +
                        "-fx-font-size: 12px;" +
                        "-fx-cursor: hand;"
        );
        comboBox.setPromptText("Выберите опцию");
        comboBox.setPrefHeight(32);
        return comboBox;
    }

    public static Label createStyledLabel(String text, String fontSize, String color) {
        Label label = new Label(text);
        label.setStyle(
                "-fx-text-fill: " + color + ";" +
                        "-fx-font-size: " + fontSize + "px;" +
                        "-fx-font-weight: bold;"
        );
        label.setWrapText(true);
        return label;
    }

    public static Label createTotalCostLabel() {
        Label label = new Label("💰 Стоимость: 0.00 руб.");
        label.setStyle(
                "-fx-text-fill: " + SUCCESS_COLOR + ";" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 12px;" +
                        "-fx-background-color: rgba(76, 175, 80, 0.08);" +
                        "-fx-border-color: " + SUCCESS_COLOR + ";" +
                        "-fx-border-width: 1.5;" +
                        "-fx-border-radius: 5;" +
                        "-fx-background-radius: 5;"
        );
        label.setWrapText(true);
        return label;
    }

    public static TextArea createStyledTextArea() {
        TextArea textArea = new TextArea();
        textArea.setStyle(
                "-fx-control-inner-background: " + SURFACE_COLOR + ";" +
                        "-fx-text-fill: " + TEXT_PRIMARY + ";" +
                        "-fx-font-family: 'Courier New';" +
                        "-fx-font-size: 11px;" +
                        "-fx-border-color: " + BORDER_COLOR + ";" +
                        "-fx-border-width: 1.5;" +
                        "-fx-padding: 8px;" +
                        "-fx-text-wrap: true;"
        );
        textArea.setPrefRowCount(6);
        textArea.setEditable(false);
        textArea.setWrapText(true);

        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.web("#000000", 0.08));
        shadow.setRadius(3);
        textArea.setEffect(shadow);

        return textArea;
    }

    public static Separator createStyledSeparator() {
        Separator separator = new Separator();
        separator.setStyle("-fx-padding: 5px;");
        return separator;
    }

    public static void setupGiftComboBoxCellFactory(ComboBox<Gift> comboBox) {
        Callback<ListView<Gift>, ListCell<Gift>> cellFactory =
                new Callback<ListView<Gift>, ListCell<Gift>>() {
                    @Override
                    public ListCell<Gift> call(ListView<Gift> param) {
                        return new ListCell<Gift>() {
                            @Override
                            protected void updateItem(Gift item, boolean empty) {
                                super.updateItem(item, empty);
                                if (empty || item == null) {
                                    setText(null);
                                    setStyle("-fx-text-fill: " + TEXT_PRIMARY + ";");
                                } else {
                                    setText(item.getName() + " — " + String.format("%.0f", item.getPrice()) + " р.");
                                    setStyle(
                                            "-fx-text-fill: " + TEXT_PRIMARY + ";" +
                                                    "-fx-padding: 5px;" +
                                                    "-fx-font-size: 12px;"
                                    );
                                }
                            }
                        };
                    }
                };

        comboBox.setCellFactory(cellFactory);
        comboBox.setButtonCell(cellFactory.call(null));
    }

    public static HBox createHeader() {
        HBox header = new HBox();
        header.setPadding(new Insets(15, 20, 15, 20));
        header.setStyle(
                "-fx-background-color: linear-gradient(to right, " + PRIMARY_COLOR + ", " + SECONDARY_COLOR + ");" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 6, 0, 0, 2);"
        );

        Label title = new Label("🎓 Награждение Олимпиады");
        title.setStyle(
                "-fx-text-fill: white;" +
                        "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;"
        );

        header.getChildren().add(title);
        return header;
    }
}

