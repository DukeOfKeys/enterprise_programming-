package org.lalaland.lw9;

import javafx.application.Application;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.w3c.dom.*;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.xpath.*;
import java.io.File;
import java.io.IOException;
import java.util.Optional;

public class LibraryApp extends Application {

    private TableView<Book> table = new TableView<>();
    private ObservableList<Book> bookData = FXCollections.observableArrayList();
    private FilteredList<Book> filteredData;

    private File currentFile;
    private File currentXsdFile;
    private Document currentDoc;
    private XPath xpath;
    private Label statusLabel = new Label();

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Управление библиотекой (XML) — XPath/DOM");

        // Меню
        MenuBar menuBar = new MenuBar();
        Menu menuFile = new Menu("Файл");
        MenuItem loadItem = new MenuItem("Загрузить XML...");
        MenuItem saveItem = new MenuItem("Сохранить (вручную)");
        MenuItem chooseXsdItem = new MenuItem("Выбрать XSD...");
        MenuItem exitItem = new MenuItem("Выход");
        menuFile.getItems().addAll(loadItem, saveItem, chooseXsdItem, new SeparatorMenuItem(), exitItem);

        Menu menuEdit = new Menu("Правка");
        MenuItem addItem = new MenuItem("Добавить книгу");
        MenuItem priceItem = new MenuItem("Переоценка (изменить цену)");
        MenuItem borrowItem = new MenuItem("Выдать книгу читателю");
        menuEdit.getItems().addAll(addItem, priceItem, borrowItem);

        menuBar.getMenus().addAll(menuFile, menuEdit);

        // Таблица
        setupTable();
        filteredData = new FilteredList<>(bookData, p -> true);
        table.setItems(filteredData);

        // Поиск (с учётом title)
        TextField searchField = new TextField();
        searchField.setPromptText("Поиск (название, автор, год, категория)...");
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(book -> {
                if (newValue == null || newValue.trim().isEmpty()) return true;
                String filter = newValue.toLowerCase().trim();
                return book.getTitle().toLowerCase().contains(filter) ||
                        book.getAuthor().toLowerCase().contains(filter) ||
                        String.valueOf(book.getYear()).contains(filter) ||
                        book.getCategory().toLowerCase().contains(filter);
            });
        });
        HBox searchBox = new HBox(10, new Label("Поиск:"), searchField);
        searchBox.setPadding(new Insets(10));

        // Статус
        statusLabel.setPadding(new Insets(8));
        updateStatus("Готов", "");

        // Компоновка
        BorderPane root = new BorderPane();
        root.setTop(new VBox(menuBar, searchBox));
        root.setCenter(table);
        root.setBottom(statusLabel);

        // Инициализация XPath
        xpath = XPathFactory.newInstance().newXPath();

        // Обработчики
        loadItem.setOnAction(e -> loadXML(primaryStage));
        saveItem.setOnAction(e -> manualSave());
        chooseXsdItem.setOnAction(e -> chooseXsdFile(primaryStage));
        exitItem.setOnAction(e -> System.exit(0));

        addItem.setOnAction(e -> showAddBookDialog());
        priceItem.setOnAction(e -> showChangePriceDialog());
        borrowItem.setOnAction(e -> borrowBook());

        Scene scene = new Scene(root, 1000, 600);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void setupTable() {
        TableColumn<Book, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Book, String> titleCol = new TableColumn<>("Название");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleCol.setPrefWidth(300);

        TableColumn<Book, String> authorCol = new TableColumn<>("Автор");
        authorCol.setCellValueFactory(new PropertyValueFactory<>("author"));

        TableColumn<Book, Integer> yearCol = new TableColumn<>("Год");
        yearCol.setCellValueFactory(new PropertyValueFactory<>("year"));

        TableColumn<Book, Double> priceCol = new TableColumn<>("Цена");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));

        TableColumn<Book, String> catCol = new TableColumn<>("Категория");
        catCol.setCellValueFactory(new PropertyValueFactory<>("category"));

        TableColumn<Book, Integer> totalCol = new TableColumn<>("Всего");
        totalCol.setCellValueFactory(new PropertyValueFactory<>("total"));

        TableColumn<Book, Integer> availCol = new TableColumn<>("В наличии");
        availCol.setCellValueFactory(new PropertyValueFactory<>("available"));

        table.getColumns().addAll(idCol, titleCol, authorCol, yearCol, priceCol, catCol, totalCol, availCol);
    }

    // ----------------- Загрузка и валидация -----------------

    private void loadXML(Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Выберите XML файл");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("XML Files", "*.xml"));
        File xml = fileChooser.showOpenDialog(stage);

        if (xml == null) return;

        // Выбор XSD обязателен
        File xsd = askForXsd(stage);
        if (xsd == null) {
            showAlert(Alert.AlertType.WARNING, "XSD не выбран", "Для загрузки XML необходимо выбрать XSD-файл.");
            updateStatus("Ошибка: XSD не выбран", "");
            return;
        }

        // Валидация
        boolean valid = validateXMLSchema(xml, xsd);
        if (!valid) {
            showAlert(Alert.AlertType.ERROR, "Ошибка валидации", "XML не соответствует выбранной XSD.");
            updateStatus("Валидация: ОШИБКА", xsd.getName());
            return;
        }

        // Парсинг в DOM
        try {
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            dbFactory.setNamespaceAware(true);
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(xml);
            doc.getDocumentElement().normalize();

            // Успешная загрузка
            currentDoc = doc;
            currentFile = xml;
            currentXsdFile = xsd;
            bookData.clear();

            // Заполнить bookData используя XPath для каждого <book>
            NodeList books = doc.getElementsByTagName("book");
            for (int i = 0; i < books.getLength(); i++) {
                Node n = books.item(i);
                if (n.getNodeType() == Node.ELEMENT_NODE) {
                    Element e = (Element) n;
                    int id = Integer.parseInt(e.getAttribute("id"));
                    int total = Integer.parseInt(e.getAttribute("total"));
                    int available = Integer.parseInt(e.getAttribute("available"));
                    String title = getTagValue("title", e);
                    String author = getTagValue("author", e);
                    int year = Integer.parseInt(getTagValue("year", e));
                    double price = Double.parseDouble(getTagValue("price", e));
                    String category = getTagValue("category", e);
                    bookData.add(new Book(id, title, author, year, price, category, total, available));
                }
            }

            updateStatus("Валидация: Успешна", currentXsdFile.getName());
            showAlert(Alert.AlertType.INFORMATION, "Успех", "XML загружен и прошёл валидацию.");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось загрузить XML: " + e.getMessage());
            updateStatus("Ошибка загрузки XML", "");
        }
    }

    private File askForXsd(Stage stage) {
        FileChooser xsdChooser = new FileChooser();
        xsdChooser.setTitle("Выберите XSD файл");
        xsdChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("XSD Files", "*.xsd"));
        return xsdChooser.showOpenDialog(stage);
    }

    private void chooseXsdFile(Stage stage) {
        File chosen = askForXsd(stage);
        if (chosen != null) {
            currentXsdFile = chosen;
            updateStatus("XSD выбран", chosen.getName());
            showAlert(Alert.AlertType.INFORMATION, "XSD выбран", "Текущий XSD: " + chosen.getName());
        } else {
            showAlert(Alert.AlertType.INFORMATION, "Отменено", "Выбор XSD отменён.");
        }
    }

    private boolean validateXMLSchema(File xmlFile, File xsdFile) {
        try {
            SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            Schema schema = factory.newSchema(xsdFile);
            javax.xml.validation.Validator validator = schema.newValidator();
            validator.validate(new StreamSource(xmlFile));
            return true;
        } catch (SAXException | IOException e) {
            System.out.println("Validation error: " + e.getMessage());
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ----------------- Сохранение DOM в файл -----------------

    /**
     * Сохраняет текущий DOM (currentDoc) в currentFile. Возвращает true при успехе.
     */
    private boolean saveDocumentToFile() {
        if (currentDoc == null || currentFile == null) {
            showAlert(Alert.AlertType.WARNING, "Ошибка", "Нет открытого документа/файла для сохранения.");
            return false;
        }
        try {
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            // немного форматирования отступов
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
            DOMSource source = new DOMSource(currentDoc);
            StreamResult result = new StreamResult(currentFile);
            transformer.transform(source, result);
            updateStatus("Файл сохранён", currentFile.getName());
            return true;
        } catch (TransformerException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось сохранить файл: " + e.getMessage());
            updateStatus("Ошибка сохранения", "");
            return false;
        }
    }

    private void manualSave() {
        if (saveDocumentToFile()) {
            showAlert(Alert.AlertType.INFORMATION, "Сохранено", "Документ сохранён вручную.");
        }
    }

    // ----------------- Операции: добавить/переоценка/выдать -----------------

    private void showAddBookDialog() {
        if (currentDoc == null || currentFile == null) {
            showAlert(Alert.AlertType.WARNING, "Ошибка", "Сначала загрузите XML-файл для работы.");
            return;
        }

        Dialog<Book> dialog = new Dialog<>();
        dialog.setTitle("Добавить книгу");
        dialog.setHeaderText("Введите данные новой книги");

        ButtonType addButtonType = new ButtonType("Добавить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField idField = new TextField();
        TextField titleField = new TextField();
        TextField authorField = new TextField();
        TextField yearField = new TextField();
        TextField priceField = new TextField();
        TextField catField = new TextField();
        TextField totalField = new TextField();

        grid.add(new Label("ID:"), 0, 0); grid.add(idField, 1, 0);
        grid.add(new Label("Название:"), 0, 1); grid.add(titleField, 1, 1);
        grid.add(new Label("Автор:"), 0, 2); grid.add(authorField, 1, 2);
        grid.add(new Label("Год:"), 0, 3); grid.add(yearField, 1, 3);
        grid.add(new Label("Цена:"), 0, 4); grid.add(priceField, 1, 4);
        grid.add(new Label("Категория:"), 0, 5); grid.add(catField, 1, 5);
        grid.add(new Label("Количество:"), 0, 6); grid.add(totalField, 1, 6);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                try {
                    return new Book(
                            Integer.parseInt(idField.getText()),
                            titleField.getText(),
                            authorField.getText(),
                            Integer.parseInt(yearField.getText()),
                            Double.parseDouble(priceField.getText()),
                            catField.getText(),
                            Integer.parseInt(totalField.getText()),
                            Integer.parseInt(totalField.getText())
                    );
                } catch (NumberFormatException e) {
                    showAlert(Alert.AlertType.ERROR, "Ошибка", "Некорректный формат чисел");
                    return null;
                }
            }
            return null;
        });

        Optional<Book> result = dialog.showAndWait();
        result.ifPresent(book -> {
            try {
                // Добавляем в DOM через XPath (на самом деле используем DOM API, а XPath — для поиска/поиска элементов)
                Element root = currentDoc.getDocumentElement();
                Element bookEl = currentDoc.createElement("book");
                bookEl.setAttribute("id", String.valueOf(book.getId()));
                bookEl.setAttribute("total", String.valueOf(book.getTotal()));
                bookEl.setAttribute("available", String.valueOf(book.getAvailable()));

                bookEl.appendChild(createElement(currentDoc, "title", book.getTitle()));
                bookEl.appendChild(createElement(currentDoc, "author", book.getAuthor()));
                bookEl.appendChild(createElement(currentDoc, "year", String.valueOf(book.getYear())));
                bookEl.appendChild(createElement(currentDoc, "price", String.valueOf(book.getPrice())));
                bookEl.appendChild(createElement(currentDoc, "category", book.getCategory()));

                root.appendChild(bookEl);

                // Обновляем локальный список и сохраняем файл
                bookData.add(book);
                boolean ok = saveDocumentToFile();
                if (ok) {
                    showAlert(Alert.AlertType.INFORMATION, "Успех", "Книга добавлена и сохранена.");
                }
            } catch (Exception e) {
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось добавить книгу: " + e.getMessage());
            }
        });
    }

    private void showChangePriceDialog() {
        Book selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Внимание", "Выберите книгу в таблице.");
            return;
        }
        if (currentDoc == null) {
            showAlert(Alert.AlertType.WARNING, "Ошибка", "Документ не загружен.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog(String.valueOf(selected.getPrice()));
        dialog.setTitle("Переоценка");
        dialog.setHeaderText("Изменение цены для: " + selected.getTitle());
        dialog.setContentText("Новая цена:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(priceStr -> {
            try {
                double newPrice = Double.parseDouble(priceStr);

                String expr = String.format("//book[@id='%d']/price", selected.getId());
                Node priceNode = (Node) xpath.evaluate(expr, currentDoc, XPathConstants.NODE);
                if (priceNode != null) {
                    priceNode.setTextContent(String.valueOf(newPrice));
                } else {
                    Element bookEl = findBookElementById(selected.getId());
                    if (bookEl != null) {
                        NodeList pl = bookEl.getElementsByTagName("price");
                        if (pl.getLength() > 0) {
                            pl.item(0).setTextContent(String.valueOf(newPrice));
                        } else {
                            bookEl.appendChild(createElement(currentDoc, "price", String.valueOf(newPrice)));
                        }
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Ошибка", "Не найден элемент книги в DOM.");
                        return;
                    }
                }

                // 2) Обновляем модель
                selected.setPrice(newPrice);
                table.refresh();

                // 3) Сохраняем сразу
                boolean ok = saveDocumentToFile();
                if (ok) showAlert(Alert.AlertType.INFORMATION, "Успех", "Цена обновлена и сохранена.");
            } catch (NumberFormatException e) {
                showAlert(Alert.AlertType.ERROR, "Ошибка", "Некорректная цена");
            } catch (XPathExpressionException e) {
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Ошибка", "XPath ошибка: " + e.getMessage());
            }
        });
    }

    private void borrowBook() {
        Book selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Внимание", "Выберите книгу для выдачи.");
            return;
        }
        if (currentDoc == null) {
            showAlert(Alert.AlertType.WARNING, "Ошибка", "Документ не загружен.");
            return;
        }

        if (selected.getAvailable() <= 0) {
            showAlert(Alert.AlertType.ERROR, "Ошибка", "Нет доступных экземпляров!");
            return;
        }

        try {
            Element bookEl = findBookElementById(selected.getId());
            if (bookEl == null) {
                showAlert(Alert.AlertType.ERROR, "Ошибка", "Не найден элемент книги в DOM.");
                return;
            }

            // уменьшаем атрибут available
            int newAvailable = selected.getAvailable() - 1;
            bookEl.setAttribute("available", String.valueOf(newAvailable));

            // обновляем модель
            selected.setAvailable(newAvailable);
            table.refresh();

            // сразу сохраняем
            boolean ok = saveDocumentToFile();
            if (ok) showAlert(Alert.AlertType.INFORMATION, "Успех", "Книга выдана. Осталось: " + newAvailable);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось выдать книгу: " + e.getMessage());
        }
    }

    // ----------------- Утилиты для DOM/XPath -----------------

    private Element findBookElementById(int id) throws XPathExpressionException {
        if (currentDoc == null) return null;
        String expr = String.format("//book[@id='%d']", id);
        Node node = (Node) xpath.evaluate(expr, currentDoc, XPathConstants.NODE);
        if (node != null && node.getNodeType() == Node.ELEMENT_NODE) {
            return (Element) node;
        }
        return null;
    }

    private Element createElement(Document doc, String name, String value) {
        Element node = doc.createElement(name);
        node.appendChild(doc.createTextNode(value));
        return node;
    }

    private String getTagValue(String tag, Element element) {
        NodeList nl = element.getElementsByTagName(tag);
        if (nl.getLength() == 0) return "";
        Node item = nl.item(0);
        return item.getTextContent();
    }

    // ----------------- UI Helpers -----------------

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void updateStatus(String status, String extra) {
        if (status == null) status = "";
        String text = status;
        if (extra != null && !extra.isEmpty()) text += " — " + extra;
        statusLabel.setText(text);
        if (status.toLowerCase().contains("успеш") || status.toLowerCase().contains("сохран")) {
            statusLabel.setStyle("-fx-text-fill: green;");
        } else if (status.toLowerCase().contains("ошиб") || status.toLowerCase().contains("не")) {
            statusLabel.setStyle("-fx-text-fill: red;");
        } else {
            statusLabel.setStyle("-fx-text-fill: black;");
        }
    }

    // ----------------- Класс модели Book -----------------

    public static class Book {
        private final SimpleIntegerProperty id;
        private final SimpleStringProperty title;
        private final SimpleStringProperty author;
        private final SimpleIntegerProperty year;
        private final SimpleDoubleProperty price;
        private final SimpleStringProperty category;
        private final SimpleIntegerProperty total;
        private final SimpleIntegerProperty available;

        public Book(int id, String title, String author, int year, double price, String category, int total, int available) {
            this.id = new SimpleIntegerProperty(id);
            this.title = new SimpleStringProperty(title);
            this.author = new SimpleStringProperty(author);
            this.year = new SimpleIntegerProperty(year);
            this.price = new SimpleDoubleProperty(price);
            this.category = new SimpleStringProperty(category);
            this.total = new SimpleIntegerProperty(total);
            this.available = new SimpleIntegerProperty(available);
        }

        public int getId() { return id.get(); }
        public void setId(int v) { id.set(v); }
        public SimpleIntegerProperty idProperty() { return id; }

        public String getTitle() { return title.get(); }
        public void setTitle(String v) { title.set(v); }
        public SimpleStringProperty titleProperty() { return title; }

        public String getAuthor() { return author.get(); }
        public void setAuthor(String v) { author.set(v); }
        public SimpleStringProperty authorProperty() { return author; }

        public int getYear() { return year.get(); }
        public void setYear(int v) { year.set(v); }
        public SimpleIntegerProperty yearProperty() { return year; }

        public double getPrice() { return price.get(); }
        public void setPrice(double v) { price.set(v); }
        public SimpleDoubleProperty priceProperty() { return price; }

        public String getCategory() { return category.get(); }
        public void setCategory(String v) { category.set(v); }
        public SimpleStringProperty categoryProperty() { return category; }

        public int getTotal() { return total.get(); }
        public void setTotal(int v) { total.set(v); }
        public SimpleIntegerProperty totalProperty() { return total; }

        public int getAvailable() { return available.get(); }
        public void setAvailable(int v) { available.set(v); }
        public SimpleIntegerProperty availableProperty() { return available; }
    }
}
