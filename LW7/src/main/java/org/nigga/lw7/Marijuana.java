package org.nigga.lw7;


import javafx.beans.property.*;

public class Marijuana {
    private final IntegerProperty id;
    private final DoubleProperty price;
    private final StringProperty sort;
    private final StringProperty producerCountry;

    public Marijuana(int id, double price, String sort, String producerCountry) {
        this.id = new SimpleIntegerProperty(id);
        this.price = new SimpleDoubleProperty(price);
        this.sort = new SimpleStringProperty(sort);
        this.producerCountry = new SimpleStringProperty(producerCountry);
    }

    // Геттеры
    public int getId() { return id.get(); }
    public double getPrice() { return price.get(); }
    public String getSort() { return sort.get(); }
    public String getProducerCountry() { return producerCountry.get(); }

    // Сеттеры
    public void setId(int id) { this.id.set(id); }
    public void setPrice(double price) { this.price.set(price); }
    public void setSort(String sort) { this.sort.set(sort); }
    public void setProducerCountry(String producerCountry) { this.producerCountry.set(producerCountry); }

    // Property методы (для использования с PropertyValueFactory)
    public IntegerProperty idProperty() { return id; }
    public DoubleProperty priceProperty() { return price; }
    public StringProperty sortProperty() { return sort; }
    public StringProperty producerCountryProperty() { return producerCountry; }
}
