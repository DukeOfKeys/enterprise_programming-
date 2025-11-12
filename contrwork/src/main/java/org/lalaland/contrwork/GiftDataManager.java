package org.lalaland.contrwork;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class GiftDataManager {
    private Map<String, Congratulator> congratulatorsMap;
    private static final String DEFAULT_FILE_PATH = "congratulators_data.txt";

    public GiftDataManager() {
        this.congratulatorsMap = new HashMap<>();
        loadDataFromFile();
    }

    public GiftDataManager(String filePath) {
        this.congratulatorsMap = new HashMap<>();
        loadDataFromFile(filePath);
    }


    private void loadDataFromFile() {
        loadDataFromFile(DEFAULT_FILE_PATH);
    }


    private void loadDataFromFile(String filePath) {
        try {
            DataFileReader reader = new DataFileReader(filePath);
            this.congratulatorsMap = reader.loadCongratulatorsSafe();
            System.out.println("Данные успешно загружены из файла: " + filePath);
            System.out.println("Загружено поздравителей: " + congratulatorsMap.size());
        } catch (IOException e) {
            System.err.println("Ошибка при загрузке файла: " + e.getMessage());
            System.out.println("Используются стандартные данные.");
            initializeDefaultData();
        }
    }


    private void initializeDefaultData() {
        Congratulator rector = new Congratulator("Ректор");
        rector.addGift(new Gift("Книга", 500));
        rector.addGift(new Gift("Сертификат", 1000));
        rector.addGift(new Gift("Планшет", 15000));
        rector.addGift(new Gift("Ноутбук", 50000));

        Congratulator dean = new Congratulator("Декан");
        dean.addGift(new Gift("Ручка", 200));
        dean.addGift(new Gift("Блокнот", 300));
        dean.addGift(new Gift("Книга", 500));
        dean.addGift(new Gift("Сертификат", 1000));

        Congratulator head = new Congratulator("Заведующий кафедрой");
        head.addGift(new Gift("Блокнот", 300));
        head.addGift(new Gift("Ручка", 200));
        head.addGift(new Gift("Флешка", 800));
        head.addGift(new Gift("Книга", 500));

        congratulatorsMap.put("Ректор", rector);
        congratulatorsMap.put("Декан", dean);
        congratulatorsMap.put("Заведующий кафедрой", head);
    }

    public Congratulator getCongratulator(String name) {
        return congratulatorsMap.get(name);
    }

    public Map<String, Congratulator> getAllCongratulators() {
        return congratulatorsMap;
    }

    public void saveDataToFile() {
        try {
            DataFileReader writer = new DataFileReader(DEFAULT_FILE_PATH);
            writer.saveCongratulators(congratulatorsMap);
        } catch (IOException e) {
            System.err.println("Ошибка при сохранении файла: " + e.getMessage());
        }
    }


    public void saveDataToFile(String filePath) {
        try {
            DataFileReader writer = new DataFileReader(filePath);
            writer.saveCongratulators(congratulatorsMap);
        } catch (IOException e) {
            System.err.println("Ошибка при сохранении файла: " + e.getMessage());
        }
    }
}
