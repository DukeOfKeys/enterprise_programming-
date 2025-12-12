package org.lalaland.lw8;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class SortingVisualizerApp extends Application {

    private static final int COLUMN_WIDTH = 250;
    private static final int COLUMN_HEIGHT = 500;

    private List<Integer> dataList = new ArrayList<>();
    private VBox bubbleColumn;
    private VBox insertionColumn;
    private VBox heapColumn;
    private Slider speedSlider;
    private Label statusLabel;
    private Button loadButton;
    private Button startButton;
    private Label startTimeLabel;

    private volatile boolean isRunning = false;

    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        // Верхняя панель управления
        HBox controlPanel = createControlPanel();
        root.setTop(controlPanel);

        // Центральная область с тремя колонками
        HBox columnsBox = createColumnsBox();
        root.setCenter(columnsBox);

        // Нижняя панель статуса
        statusLabel = new Label("Загрузите файл с данными");
        statusLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: blue;");
        root.setBottom(statusLabel);

        Scene scene = new Scene(root, 900, 700);
        primaryStage.setTitle("Визуализатор алгоритмов сортировки");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private HBox createControlPanel() {
        HBox panel = new HBox(15);
        panel.setPadding(new Insets(10));
        panel.setAlignment(Pos.CENTER_LEFT);

        loadButton = new Button("Загрузить файл");
        loadButton.setOnAction(e -> loadFile());

        startButton = new Button("Запустить сортировку");
        startButton.setDisable(true);
        startButton.setOnAction(e -> startSorting());

        Label speedLabel = new Label("Скорость:");
        speedSlider = new Slider(1, 100, 50);
        speedSlider.setShowTickLabels(true);
        speedSlider.setShowTickMarks(true);
        speedSlider.setPrefWidth(200);

        startTimeLabel = new Label(""); // будет показывать время старта
        startTimeLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        panel.getChildren().addAll(loadButton, startButton, speedLabel, speedSlider, spacer, startTimeLabel);
        return panel;
    }

    private HBox createColumnsBox() {
        HBox box = new HBox(10);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(10));

        bubbleColumn = createColumn("Пузырьковая сортировка");
        insertionColumn = createColumn("Сортировка вставками");
        heapColumn = createColumn("Пирамидальная сортировка");

        box.getChildren().addAll(bubbleColumn, insertionColumn, heapColumn);
        return box;
    }

    /**
     * Структура колонки:
     * 0 - titleBox (Label)
     * 1 - barsPane (Pane)
     * 2 - endBox (VBox с Label)
     */
    private VBox createColumn(String title) {
        VBox column = new VBox(0);
        column.setPrefSize(COLUMN_WIDTH, COLUMN_HEIGHT + 70);
        column.setMaxSize(COLUMN_WIDTH, COLUMN_HEIGHT + 70);
        column.setMinSize(COLUMN_WIDTH, COLUMN_HEIGHT + 70);
        column.setAlignment(Pos.BOTTOM_CENTER);
        column.setStyle("-fx-border-color: black; -fx-border-width: 2; -fx-background-color: #f5f5f5;");

        Label label = new Label(title);
        label.setStyle("-fx-font-weight: bold; -fx-font-size: 12px;");
        label.setPadding(new Insets(5));
        VBox titleBox = new VBox(label);
        titleBox.setAlignment(Pos.TOP_CENTER);
        titleBox.setPrefHeight(50);

        Pane barsPane = new Pane();
        barsPane.setPrefSize(COLUMN_WIDTH, COLUMN_HEIGHT);
        barsPane.setMaxSize(COLUMN_WIDTH, COLUMN_HEIGHT);
        barsPane.setMinSize(COLUMN_WIDTH, COLUMN_HEIGHT);

        Label endLabel = new Label("Время окончания: -");
        endLabel.setPadding(new Insets(5));
        endLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: darkgreen;");
        VBox endBox = new VBox(endLabel);
        endBox.setAlignment(Pos.CENTER);
        endBox.setPrefHeight(30);

        column.getChildren().addAll(titleBox, barsPane, endBox);
        return column;
    }

    private void loadFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Выберите файл с данными");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Text Files", "*.txt")
        );

        File file = fileChooser.showOpenDialog(null);
        if (file != null) {
            try {
                dataList = readDataFromFile(file);
                if (!dataList.isEmpty()) {
                    statusLabel.setText("Загружено " + dataList.size() + " элементов из файла: " + file.getName());
                    startButton.setDisable(false);
                    displayInitialData();
                } else {
                    statusLabel.setText("Файл пуст или не содержит корректных данных");
                }
            } catch (IOException ex) {
                statusLabel.setText("Ошибка чтения файла: " + ex.getMessage());
            }
        }
    }

    private List<Integer> readDataFromFile(File file) throws IOException {
        List<Integer> data = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.trim().split("\\s+");
                for (String part : parts) {
                    if (!part.isEmpty()) {
                        try {
                            data.add(Integer.parseInt(part));
                        } catch (NumberFormatException e) {
                            // Пропускаем некорректные значения
                        }
                    }
                }
            }
        }
        return data;
    }

    private void displayInitialData() {
        displayDataInColumn(bubbleColumn, new ArrayList<>(dataList));
        displayDataInColumn(insertionColumn, new ArrayList<>(dataList));
        displayDataInColumn(heapColumn, new ArrayList<>(dataList));
        // сбросим метки окончания
        setEndTimeForColumn(bubbleColumn, "Время окончания: -");
        setEndTimeForColumn(insertionColumn, "Время окончания: -");
        setEndTimeForColumn(heapColumn, "Время окончания: -");
    }

    /**
     * Отрисовываем колонку:
     * - высота каждой строки = COLUMN_HEIGHT / количество элементов (равномерно заполняют колонку)
     * - ширина пропорциональна модулю значения: maxAbs -> полная ширина колонки (barMaxWidth)
     * - цвет по знаку: <0 -> BLUE, >0 -> RED, ==0 -> BLACK
     * - бар центрируется горизонтально (чтобы максимальный элемент был виден как полностью заполненный)
     */
    private void displayDataInColumn(VBox column, List<Integer> data) {
        Pane barsPane = (Pane) column.getChildren().get(1);
        barsPane.getChildren().clear();

        if (data.isEmpty()) return;

        double barHeight = Math.max(1.0, (double) COLUMN_HEIGHT / data.size());
        double barMaxWidth = COLUMN_WIDTH - 6; // доступная ширина (с отступами)
        double leftInsetForMax = (COLUMN_WIDTH - barMaxWidth) / 2.0;
        // находим максимум по модулю
        double maxAbs = data.stream().mapToDouble(v -> Math.abs(v)).max().orElse(0.0);

        double yPos = COLUMN_HEIGHT - barHeight;

        for (int value : data) {
            double width;
            if (maxAbs == 0.0) {
                // все нули — рисуем полную ширину
                width = barMaxWidth;
            } else {
                width = (Math.abs((double) value) / maxAbs) * barMaxWidth;
                // минимальная видимая ширина чуть больше нуля
                if (width < 1.0) width = 1.0;
            }

            Rectangle bar = new Rectangle(width, barHeight);
            bar.setArcWidth(3);
            bar.setArcHeight(3);
            bar.setStroke(Color.BLACK);
            bar.setStrokeWidth(0.3);

            // цвет по знаку
            if (value < 0) bar.setFill(Color.BLUE);
            else if (value > 0) bar.setFill(Color.RED);
            else bar.setFill(Color.BLACK);

            // центрируем по горизонтали так, чтобы maxAbs заполнял barMaxWidth
            double x = leftInsetForMax + (barMaxWidth - width) / 2.0;
            bar.setLayoutX(x);
            bar.setLayoutY(yPos);
            barsPane.getChildren().add(bar);

            yPos -= barHeight;
        }
    }

    /**
     * Отрисовка с подсветкой: выделенные индексы — желтые (перекрывают базовый цвет).
     * Остальные — по знаку, ширина рассчитывается так же, пропорционально maxAbs.
     */
    private void displayDataInColumnWithHighlight(VBox column, List<Integer> data, int highlight1, int highlight2) {
        Pane barsPane = (Pane) column.getChildren().get(1);
        barsPane.getChildren().clear();

        if (data.isEmpty()) return;

        double barHeight = Math.max(1.0, (double) COLUMN_HEIGHT / data.size());
        double barMaxWidth = COLUMN_WIDTH - 6;
        double leftInsetForMax = (COLUMN_WIDTH - barMaxWidth) / 2.0;
        double maxAbs = data.stream().mapToDouble(v -> Math.abs(v)).max().orElse(0.0);

        double yPos = COLUMN_HEIGHT - barHeight;

        for (int idx = 0; idx < data.size(); idx++) {
            int value = data.get(idx);
            double width;
            if (maxAbs == 0.0) {
                width = barMaxWidth;
            } else {
                width = (Math.abs((double) value) / maxAbs) * barMaxWidth;
                if (width < 1.0) width = 1.0;
            }

            Rectangle bar = new Rectangle(width, barHeight);
            bar.setArcWidth(3);
            bar.setArcHeight(3);
            bar.setStroke(Color.BLACK);
            bar.setStrokeWidth(0.3);

            if (idx == highlight1 || idx == highlight2) {
                bar.setFill(Color.YELLOW);
            } else {
                if (value < 0) bar.setFill(Color.BLUE);
                else if (value > 0) bar.setFill(Color.RED);
                else bar.setFill(Color.BLACK);
            }

            double x = leftInsetForMax + (barMaxWidth - width) / 2.0;
            bar.setLayoutX(x);
            bar.setLayoutY(yPos);
            barsPane.getChildren().add(bar);

            yPos -= barHeight;
        }
    }

    private void startSorting() {
        if (isRunning) return;

        if (dataList.isEmpty()) {
            statusLabel.setText("Нет данных для сортировки");
            return;
        }

        isRunning = true;
        loadButton.setDisable(true);
        startButton.setDisable(true);
        speedSlider.setDisable(true);
        statusLabel.setText("Сортировка запущена...");

        // выставляем время старта
        String startTime = LocalDateTime.now().format(dtf);
        startTimeLabel.setText("Время старта: " + startTime);

        // Создаем копии данных для каждого потока
        List<Integer> bubbleData = new ArrayList<>(dataList);
        List<Integer> insertionData = new ArrayList<>(dataList);
        List<Integer> heapData = new ArrayList<>(dataList);

        // Запускаем три потока сортировки
        Thread bubbleThread = new Thread(() -> bubbleSort(bubbleData, bubbleColumn));
        Thread insertionThread = new Thread(() -> insertionSort(insertionData, insertionColumn));
        Thread heapThread = new Thread(() -> heapSort(heapData, heapColumn));

        bubbleThread.setDaemon(true);
        insertionThread.setDaemon(true);
        heapThread.setDaemon(true);

        bubbleThread.start();
        insertionThread.start();
        heapThread.start();
    }

    private void bubbleSort(List<Integer> data, VBox column) {
        int n = data.size();
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (data.get(j) > data.get(j + 1)) {
                    int temp = data.get(j);
                    data.set(j, data.get(j + 1));
                    data.set(j + 1, temp);

                    int finalJ = j;
                    Platform.runLater(() -> displayDataInColumnWithHighlight(column, data, finalJ, finalJ + 1));
                    sleep();
                } else {
                    int finalJ = j;
                    Platform.runLater(() -> displayDataInColumnWithHighlight(column, data, finalJ, finalJ + 1));
                    sleepShort();
                }
            }
        }

        Platform.runLater(() -> {
            displayDataInColumn(column, data);
            setEndTimeForColumn(column, "Время окончания: " + LocalDateTime.now().format(dtf));
            checkAllCompleted();
        });
    }

    private void insertionSort(List<Integer> data, VBox column) {
        int n = data.size();
        for (int i = 1; i < n; i++) {
            int key = data.get(i);
            int j = i - 1;

            while (j >= 0 && data.get(j) > key) {
                data.set(j + 1, data.get(j));
                int finalJ = j;
                Platform.runLater(() -> displayDataInColumnWithHighlight(column, data, finalJ, finalJ + 1));
                sleep();
                j--;
            }
            data.set(j + 1, key);

            int finalJ = j + 1;
            Platform.runLater(() -> displayDataInColumnWithHighlight(column, data, finalJ, finalJ));
            sleep();
        }

        Platform.runLater(() -> {
            displayDataInColumn(column, data);
            setEndTimeForColumn(column, "Время окончания: " + LocalDateTime.now().format(dtf));
            checkAllCompleted();
        });
    }

    private void heapSort(List<Integer> data, VBox column) {
        int n = data.size();

        for (int i = n / 2 - 1; i >= 0; i--) {
            heapify(data, n, i, column);
        }

        for (int i = n - 1; i > 0; i--) {
            int temp = data.get(0);
            data.set(0, data.get(i));
            data.set(i, temp);

            int finalI = i;
            Platform.runLater(() -> displayDataInColumnWithHighlight(column, data, 0, finalI));
            sleep();

            heapify(data, i, 0, column);
        }

        Platform.runLater(() -> {
            displayDataInColumn(column, data);
            setEndTimeForColumn(column, "Время окончания: " + LocalDateTime.now().format(dtf));
            checkAllCompleted();
        });
    }

    private void heapify(List<Integer> data, int n, int i, VBox column) {
        int largest = i;
        int left = 2 * i + 1;
        int right = 2 * i + 2;

        if (left < n && data.get(left) > data.get(largest)) {
            largest = left;
        }

        if (right < n && data.get(right) > data.get(largest)) {
            largest = right;
        }

        if (largest != i) {
            int swap = data.get(i);
            data.set(i, data.get(largest));
            data.set(largest, swap);

            int finalI = i;
            int finalLargest = largest;
            Platform.runLater(() -> displayDataInColumnWithHighlight(column, data, finalI, finalLargest));
            sleep();

            heapify(data, n, largest, column);
        } else {
            Platform.runLater(() -> displayDataInColumnWithHighlight(column, data, i, i));
            sleepShort();
        }
    }

    private void setEndTimeForColumn(VBox column, String text) {
        Platform.runLater(() -> {
            if (column.getChildren().size() >= 3) {
                VBox endBox = (VBox) column.getChildren().get(2);
                if (endBox.getChildren().size() > 0 && endBox.getChildren().get(0) instanceof Label) {
                    Label endLabel = (Label) endBox.getChildren().get(0);
                    endLabel.setText(text);
                }
            }
        });
    }

    private void sleep() {
        try {
            long delay = (long) (101 - speedSlider.getValue());
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void sleepShort() {
        try {
            long delay = Math.max(10, (long) (101 - speedSlider.getValue()) / 3);
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private synchronized void checkAllCompleted() {
        Platform.runLater(() -> {
            boolean bDone = !getEndTimeText(bubbleColumn).endsWith("-");
            boolean iDone = !getEndTimeText(insertionColumn).endsWith("-");
            boolean hDone = !getEndTimeText(heapColumn).endsWith("-");

            if (bDone && iDone && hDone) {
                statusLabel.setText("Сортировка завершена!");
                loadButton.setDisable(false);
                startButton.setDisable(false);
                speedSlider.setDisable(false);
                isRunning = false;
            }
        });
    }

    private String getEndTimeText(VBox column) {
        if (column.getChildren().size() >= 3) {
            VBox endBox = (VBox) column.getChildren().get(2);
            if (endBox.getChildren().size() > 0 && endBox.getChildren().get(0) instanceof Label) {
                Label endLabel = (Label) endBox.getChildren().get(0);
                return endLabel.getText();
            }
        }
        return "";
    }

    public static void main(String[] args) {
        launch(args);
    }
}
