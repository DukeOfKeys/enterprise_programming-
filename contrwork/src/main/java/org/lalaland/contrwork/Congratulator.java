package org.lalaland.contrwork;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class Congratulator {
    private String name;
    private ObservableList<Gift> gifts;

    public Congratulator(String name) {
        this.name = name;
        this.gifts = FXCollections.observableArrayList();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public ObservableList<Gift> getGifts() {
        return gifts;
    }

    public void addGift(Gift gift) {
        gifts.add(gift);
    }

    public void removeGift(Gift gift) {
        gifts.remove(gift);
    }

    @Override
    public String toString() {
        return name;
    }
}
