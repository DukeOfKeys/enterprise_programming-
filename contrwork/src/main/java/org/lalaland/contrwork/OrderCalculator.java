package org.lalaland.contrwork;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class OrderCalculator {
    private static final double CONCERT_COST = 20000.0;
    private static final double DISCOUNT_RATE = 0.10;

    private String selectedCongratulator;
    private ObservableList<Gift> selectedGifts;
    private boolean hasConcert;
    private boolean isRegularClient;

    public OrderCalculator() {
        this.selectedCongratulator = "";
        this.selectedGifts = FXCollections.observableArrayList();
        this.hasConcert = false;
        this.isRegularClient = false;
    }

    public void setSelectedCongratulator(String congratulator) {
        this.selectedCongratulator = congratulator;
    }

    public void addSelectedGift(Gift gift) {
        if (!selectedGifts.contains(gift)) {
            selectedGifts.add(gift);
        }
    }

    public void removeSelectedGift(Gift gift) {
        selectedGifts.remove(gift);
    }

    public void clearSelectedGifts() {
        selectedGifts.clear();
    }

    public ObservableList<Gift> getSelectedGifts() {
        return selectedGifts;
    }

    public void setHasConcert(boolean hasConcert) {
        this.hasConcert = hasConcert;
    }

    public void setIsRegularClient(boolean isRegularClient) {
        this.isRegularClient = isRegularClient;
    }

    public double calculateTotal() {
        double total = 0.0;

        // Суммируем все выбранные подарки
        for (Gift gift : selectedGifts) {
            total += gift.getPrice();
        }

        if (hasConcert) {
            total += CONCERT_COST;
        }

        if (isRegularClient) {
            total -= total * DISCOUNT_RATE;
        }

        return total;
    }

    public String getOrderDetails() {
        double total = calculateTotal();
        double subtotal = 0.0;

        // Вычисляем промежуточную сумму (без скидки)
        for (Gift gift : selectedGifts) {
            subtotal += gift.getPrice();
        }

        if (hasConcert) {
            subtotal += CONCERT_COST;
        }

        StringBuilder details = new StringBuilder();

        details.append("═══════════════════════════════════════\n");
        details.append("         СОСТАВ ЗАКАЗА\n");
        details.append("═══════════════════════════════════════\n\n");

        // Поздравитель
        if (!selectedCongratulator.isEmpty()) {
            details.append("Поздравитель: ").append(selectedCongratulator).append("\n\n");
        } else {
            details.append("Поздравитель: не выбран\n\n");
        }

        // Подарки
        if (!selectedGifts.isEmpty()) {
            details.append("Подарки:\n");
            for (Gift gift : selectedGifts) {
                details.append("  • ").append(gift.getName()).append(" - ");
                details.append(String.format("%.0f", gift.getPrice())).append(" р.\n");
            }
            details.append("\nОбщая стоимость подарков: ");
            double giftsTotal = selectedGifts.stream().mapToDouble(Gift::getPrice).sum();
            details.append(String.format("%.2f", giftsTotal)).append(" р.\n\n");
        } else {
            details.append("Подарки: не выбраны\n");
            details.append("Стоимость подарков: 0.00 р.\n\n");
        }

        // Концерт
        if (hasConcert) {
            details.append("Концерт: Да\n");
            details.append("Стоимость концерта: ").append(CONCERT_COST).append(" р.\n\n");
        } else {
            details.append("Концерт: Нет\n");
            details.append("Стоимость концерта: 0.00 р.\n\n");
        }

        // Промежуточный итог
        details.append("───────────────────────────────────────\n");
        details.append("Промежуточная сумма: ").append(String.format("%.2f", subtotal)).append(" р.\n\n");

        // Скидка
        if (isRegularClient) {
            double discount = subtotal * DISCOUNT_RATE;
            details.append("Постоянный клиент: Да\n");
            details.append("Скидка (10%): -").append(String.format("%.2f", discount)).append(" р.\n\n");
        } else {
            details.append("Постоянный клиент: Нет\n");
            details.append("Скидка: 0.00 р.\n\n");
        }

        // Итоговая сумма
        details.append("═══════════════════════════════════════\n");
        details.append("ИТОГО К ОПЛАТЕ: ").append(String.format("%.2f", total)).append(" р.\n");
        details.append("═══════════════════════════════════════");

        return details.toString();
    }
}
