package com.libraryxmlproject.service;


import com.libraryxmlproject.model.*;




import org.springframework.stereotype.Service;
import org.w3c.dom.*;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.xpath.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

@Service
public class XmlBookService {
    // Путь к файлу. В Windows важно указывать правильно.
    // Используем относительный путь от корня проекта.
    private final String FILE_PATH = "data/library.xml";

    // --- Чтение всех книг ---
    public List<Book> getAllBooks() throws Exception {
        List<Book> books = new ArrayList<>();
        Document doc = getDocument();
        NodeList nodeList = doc.getElementsByTagName("book");

        for (int i = 0; i < nodeList.getLength(); i++) {
            books.add(nodeToBook(nodeList.item(i)));
        }
        return books;
    }

    // --- Добавление книги ---
    public void addBook(Book book) throws Exception {
        Document doc = getDocument();
        Element root = doc.getDocumentElement();

        Element newBook = doc.createElement("book");
        newBook.setAttribute("id", String.valueOf(System.currentTimeMillis() / 1000)); // Генерируем простой ID

        addChild(doc, newBook, "title", book.getTitle());
        addChild(doc, newBook, "author", book.getAuthor());
        addChild(doc, newBook, "year", String.valueOf(book.getYear()));
        addChild(doc, newBook, "category", book.getCategory());
        addChild(doc, newBook, "price", String.valueOf(book.getPrice()));
        addChild(doc, newBook, "count", String.valueOf(book.getCount()));

        root.appendChild(newBook);
        saveDocument(doc); // Обновление XML
    }

    // --- Изменение цены ---
    public void updatePrice(Integer id, double newPrice) throws Exception {
        Document doc = getDocument();
        // Используем XPath для поиска
        Node bookNode = findBookNodeById(doc, id);
        if (bookNode != null) {
            NodeList children = bookNode.getChildNodes();
            for (int i = 0; i < children.getLength(); i++) {
                Node node = children.item(i);
                if ("price".equals(node.getNodeName())) {
                    node.setTextContent(String.valueOf(newPrice));
                    break;
                }
            }
            saveDocument(doc); // Перезапись
        }
    }

    // --- Выдача книги (уменьшение количества) ---
    public Book decreaseStock(Integer id) throws Exception {
        Document doc = getDocument();
        Node bookNode = findBookNodeById(doc, id);

        if (bookNode != null) {
            Book book = nodeToBook(bookNode);
            if (book.getCount() > 0) {
                NodeList children = bookNode.getChildNodes();
                for (int i = 0; i < children.getLength(); i++) {
                    Node node = children.item(i);
                    if ("count".equals(node.getNodeName())) {
                        int current = Integer.parseInt(node.getTextContent());
                        node.setTextContent(String.valueOf(current - 1));
                        book.setCount(current - 1);
                        break;
                    }
                }
                saveDocument(doc);
                return book;
            }
        }
        throw new RuntimeException("Книги нет в наличии или она не найдена");
    }

    // --- Поиск (XPath) ---
    public List<Book> searchBooks(String criteria, String value) throws Exception {
        Document doc = getDocument();
        XPath xpath = XPathFactory.newInstance().newXPath();
        // Пример XPath: /library/book[author='Лев Толстой']
        // contains используется для частичного совпадения
        String expression = String.format("/library/book[contains(translate(%s, 'ABCDEFGHIJKLMNOPQRSTUVWXYZАБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯ', 'abcdefghijklmnopqrstuvwxyzабвгдеёжзийклмнопрстуфхцчшщъыьэюя'), '%s')]",
                criteria, value.toLowerCase());

        NodeList nodeList = (NodeList) xpath.compile(expression).evaluate(doc, XPathConstants.NODESET);
        List<Book> books = new ArrayList<>();
        for (int i = 0; i < nodeList.getLength(); i++) {
            books.add(nodeToBook(nodeList.item(i)));
        }
        return books;
    }

    // --- Вспомогательные методы ---
    private Document getDocument() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        // Валидацию по XSD можно включить здесь, но для простоты опустим
        return factory.newDocumentBuilder().parse(new File(FILE_PATH));
    }

    private void saveDocument(Document doc) throws Exception {
        Transformer transformer = TransformerFactory.newInstance().newTransformer();
        // Красивое форматирование
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        DOMSource source = new DOMSource(doc);
        StreamResult result = new StreamResult(new File(FILE_PATH));
        transformer.transform(source, result);
    }

    private Node findBookNodeById(Document doc, Integer id) throws XPathExpressionException {
        XPath xpath = XPathFactory.newInstance().newXPath();
        String expr = "/library/book[@id='" + id + "']";
        return (Node) xpath.compile(expr).evaluate(doc, XPathConstants.NODE);
    }

    private Book nodeToBook(Node node) {
        Element el = (Element) node;
        return new Book(
                Integer.parseInt(el.getAttribute("id")),
                getTagValue("title", el),
                getTagValue("author", el),
                Integer.parseInt(getTagValue("year", el)),
                getTagValue("category", el),
                Double.parseDouble(getTagValue("price", el)),
                Integer.parseInt(getTagValue("count", el))
        );
    }

    private String getTagValue(String tag, Element element) {
        return element.getElementsByTagName(tag).item(0).getTextContent();
    }

    private void addChild(Document doc, Element parent, String tagName, String text) {
        Element el = doc.createElement(tagName);
        el.setTextContent(text);
        parent.appendChild(el);
    }
}