package org.nigga.lw7;


import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MarijuanaTableApp extends Application {

    private TableView<Marijuana> table;
    private ObservableList<Marijuana> data;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Таблица марихуаны");

        // Создаем TableView
        table = new TableView<>();
        table.setEditable(false);

        // Колонка ID
        TableColumn<Marijuana, Integer> idCol = new TableColumn<>("Идентификатор");
        idCol.setMinWidth(100);
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        // Колонка Цена
        TableColumn<Marijuana, Double> priceCol = new TableColumn<>("Цена (руб.)");
        priceCol.setMinWidth(120);
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));

        // Колонка Сорт
        TableColumn<Marijuana, String> sortCol = new TableColumn<>("Сорт");
        sortCol.setMinWidth(200);
        sortCol.setCellValueFactory(new PropertyValueFactory<>("sort"));

        // Колонка Страна производитель
        TableColumn<Marijuana, String> countryCol = new TableColumn<>("Страна производитель");
        countryCol.setMinWidth(180);
        countryCol.setCellValueFactory(new PropertyValueFactory<>("producerCountry"));

        // Добавляем колонки в таблицу
        table.getColumns().addAll(idCol, priceCol, sortCol, countryCol);

        // Создаем тестовые данные
        data = FXCollections.observableArrayList(
                new Marijuana(1, 1200.0, "Amnesia Haze", "Нидерланды"),
                new Marijuana(2, 950.0, "White Widow", "Канада"),
                new Marijuana(3, 1350.0, "AK-47", "США"),
                new Marijuana(4, 1100.0, "Blue Dream", "Испания"),
                new Marijuana(5, 1600.0, "Girl Scout Cookies", "США"),
                new Marijuana(6, 980.0, "Northern Lights", "Канада"),
                new Marijuana(7, 1450.0, "OG Kush", "Мексика"),
                new Marijuana(8, 870.0, "Lemon Haze", "Чехия"),
                new Marijuana(9, 1020.0, "Pineapple Express", "Ямайка"),
                new Marijuana(10, 890.0, "Critical Mass", "Уругвай")
        );

        // Загружаем данные в таблицу
        table.setItems(data);

        // Создаем layout
        VBox vbox = new VBox();
        vbox.setSpacing(10);
        vbox.setPadding(new Insets(10));
        vbox.getChildren().add(table);

        // Создаем сцену
        Scene scene = new Scene(vbox, 700, 500);
        primaryStage.setScene(scene);
        primaryStage.show();
    }
}
