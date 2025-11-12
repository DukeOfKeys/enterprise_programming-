package org.lalaland.contrwork;

import java.io.*;
import java.util.*;

public class DataFileReader {
    private String filePath;

    public DataFileReader(String filePath) {
        this.filePath = filePath;
    }


    public Map<String, Congratulator> loadCongratulators() throws IOException {
        Map<String, Congratulator> congratulatorsMap = new HashMap<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            Congratulator currentCongratulator = null;

            while ((line = reader.readLine()) != null) {
                line = line.trim();

                // Пропускаем пустые строки и комментарии
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                // Проверяем заголовок [CONGRATULATOR]
                if (line.equals("[CONGRATULATOR]")) {
                    // Читаем имя поздравителя
                    String nameAndGifts = reader.readLine();
                    if (nameAndGifts != null) {
                        nameAndGifts = nameAndGifts.trim();
                        currentCongratulator = new Congratulator(nameAndGifts);
                        congratulatorsMap.put(nameAndGifts, currentCongratulator);

                        // Читаем подарки для этого поздравителя
                        while ((line = reader.readLine()) != null) {
                            line = line.trim();

                            // Если встретили новый поздравитель, выходим из цикла подарков
                            if (line.equals("[CONGRATULATOR]")) {
                                // Возвращаем строку обратно в буфер (симуляция)
                                // На самом деле используем другой подход
                                BufferedReader tempReader = new BufferedReader(
                                        new StringReader(line + "\n" + reader.readLine())
                                );
                                break;
                            }

                            // Пропускаем пустые строки
                            if (line.isEmpty() || line.startsWith("#")) {
                                continue;
                            }

                            // Парсим подарок
                            String[] parts = line.split(",");
                            if (parts.length == 2) {
                                try {
                                    String giftName = parts[0].trim();
                                    double price = Double.parseDouble(parts[1].trim());
                                    currentCongratulator.addGift(new Gift(giftName, price));
                                } catch (NumberFormatException e) {
                                    System.err.println("Ошибка парсинга цены: " + line);
                                }
                            }
                        }
                    }
                }
            }
        } catch (FileNotFoundException e) {
            System.err.println("Файл не найден: " + filePath);
            throw new IOException("Файл данных не найден: " + filePath, e);
        }

        return congratulatorsMap;
    }


    public Map<String, Congratulator> loadCongratulatorsSafe() throws IOException {
        Map<String, Congratulator> congratulatorsMap = new HashMap<>();
        List<String> lines = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } catch (FileNotFoundException e) {
            System.err.println("Файл не найден: " + filePath);
            throw new IOException("Файл данных не найден: " + filePath, e);
        }

        int i = 0;
        while (i < lines.size()) {
            String line = lines.get(i).trim();

            if (line.isEmpty() || line.startsWith("#")) {
                i++;
                continue;
            }

            if (line.equals("[CONGRATULATOR]")) {
                i++;

                if (i < lines.size()) {
                    String nameAndGifts = lines.get(i).trim();
                    if (!nameAndGifts.isEmpty() && !nameAndGifts.startsWith("[")) {
                        Congratulator currentCongratulator = new Congratulator(nameAndGifts);
                        congratulatorsMap.put(nameAndGifts, currentCongratulator);
                        i++;

                        while (i < lines.size()) {
                            String giftLine = lines.get(i).trim();

                            if (giftLine.equals("[CONGRATULATOR]")) {
                                break;
                            }

                            if (giftLine.isEmpty() || giftLine.startsWith("#")) {
                                i++;
                                continue;
                            }

                            String[] parts = giftLine.split(",");
                            if (parts.length == 2) {
                                try {
                                    String giftName = parts[0].trim();
                                    double price = Double.parseDouble(parts[1].trim());
                                    currentCongratulator.addGift(new Gift(giftName, price));
                                } catch (NumberFormatException e) {
                                    System.err.println("Ошибка парсинга цены: " + giftLine);
                                }
                            }
                            i++;
                        }
                    }
                }
            } else {
                i++;
            }
        }

        return congratulatorsMap;
    }


    public void saveCongratulators(Map<String, Congratulator> congratulatorsMap) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.println("# Файл конфигурации для программы 'Награждение Олимпиады'");
            writer.println("# Формат:");
            writer.println("# [CONGRATULATOR]");
            writer.println("# Имя поздравителя");
            writer.println("# Подарок,Цена");
            writer.println("# Подарок2,Цена2");
            writer.println();

            for (Map.Entry<String, Congratulator> entry : congratulatorsMap.entrySet()) {
                writer.println("[CONGRATULATOR]");
                writer.println(entry.getKey());

                for (Gift gift : entry.getValue().getGifts()) {
                    writer.printf("%s,%.0f%n", gift.getName(), gift.getPrice());
                }
                writer.println();
            }

            System.out.println("Данные сохранены в файл: " + filePath);
        }
    }
}
