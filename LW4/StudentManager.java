package LW4;
import java.io.*;
import java.util.*;

public class StudentManager {

    public static List<ZachetnayaKnizhka> readData(String inputFile) {
        List<ZachetnayaKnizhka> knizhki = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(inputFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                parseAndAdd(knizhki, line);
            }
        } catch (IOException e) {
            System.out.println("Ошибка чтения файла: " + e.getMessage());
        }
        return knizhki;
    }

    private static void parseAndAdd(List<ZachetnayaKnizhka> knizhki, String line) {
        String[] parts = line.split(" ");
        String fam = parts[0];
        String imya = parts[1];
        String otch = parts[2];
        int kurs = Integer.parseInt(parts[3]);
        String group = parts[4];
        int sessiya = Integer.parseInt(parts[5]);
        String predmet = parts[6];
        String tip = parts[7];
        int ocenka = Integer.parseInt(parts[8]);

        ZachetnayaKnizhka knizhka = findKnizhka(knizhki, fam, imya, otch, kurs, group);
        if (knizhka == null) {
            knizhka = new ZachetnayaKnizhka(fam, imya, otch, kurs, group);
            knizhki.add(knizhka);
        }
        knizhka.addSessionRecord(sessiya, predmet, tip, ocenka);
    }

    public static void addStudentManual(List<ZachetnayaKnizhka> knizhki, Scanner sc) {
        System.out.print("Фамилия: ");
        String fam = sc.nextLine().trim();

        System.out.print("Имя: ");
        String imya = sc.nextLine().trim();

        System.out.print("Отчество: ");
        String otch = sc.nextLine().trim();

        System.out.print("Курс: ");
        int kurs = Integer.parseInt(sc.nextLine().trim());

        System.out.print("Группа: ");
        String group = sc.nextLine().trim();

        System.out.print("Номер сессии: ");
        int sessiya = Integer.parseInt(sc.nextLine().trim());

        System.out.print("Предмет: ");
        String predmet = sc.nextLine().trim();

        System.out.print("Тип контроля (экзамен/зачет): ");
        String tip = sc.nextLine().trim();

        System.out.print("Оценка: ");
        int ocenka = Integer.parseInt(sc.nextLine().trim());

        ZachetnayaKnizhka knizhka = findKnizhka(knizhki, fam, imya, otch, kurs, group);
        if (knizhka == null) {
            knizhka = new ZachetnayaKnizhka(fam, imya, otch, kurs, group);
            knizhki.add(knizhka);
        }
        knizhka.addSessionRecord(sessiya, predmet, tip, ocenka);

        System.out.println("Студент успешно добавлен!");
    }

    public static void printStudents(List<ZachetnayaKnizhka> knizhki) {
        if (knizhki.isEmpty()) {
            System.out.println("Список студентов пуст.");
            return;
        }

        System.out.printf("%-12s %-10s %-12s %-4s %-8s %-8s %-15s %-10s %-6s%n",
                "Фамилия", "Имя", "Отчество", "Курс", "Группа", "Сессия", "Предмет", "Тип", "Оценка");
        System.out.println("------------------------------------------------------------------------------------------");

        for (ZachetnayaKnizhka k : knizhki) {
            for (ZachetnayaKnizhka.Session s : k.getSessions()) {
                System.out.printf("%-12s %-10s %-12s %-4d %-8s %-8d %-15s %-10s %-6d%n",
                        k.getFam(), k.getImya(), k.getOtch(), k.getKurs(),
                        k.getGroup(), s.num, s.predmet, s.tip, s.ocenka);
            }
        }
    }

    public static List<ZachetnayaKnizhka> getOtlichniki(List<ZachetnayaKnizhka> knizhki) {
        List<ZachetnayaKnizhka> otlichniki = new ArrayList<>();
        for (ZachetnayaKnizhka k : knizhki) {
            if (k.isOtlichnik()) otlichniki.add(k);
        }
        return otlichniki;
    }

    public static void searchStudent(List<ZachetnayaKnizhka> knizhki, Scanner sc) {
        System.out.println("Поиск по: 1-Фамилии, 2-Группе, 3-Курсу");
        String choice = sc.nextLine().trim();

        List<ZachetnayaKnizhka> result = new ArrayList<>();

        switch (choice) {
            case "1":
                System.out.print("Введите фамилию: ");
                String fam = sc.nextLine().trim();
                for (ZachetnayaKnizhka k : knizhki) {
                    if (k.getFam().equalsIgnoreCase(fam)) result.add(k);
                }
                break;
            case "2":
                System.out.print("Введите группу: ");
                String group = sc.nextLine().trim();
                for (ZachetnayaKnizhka k : knizhki) {
                    if (k.getGroup().equalsIgnoreCase(group)) result.add(k);
                }
                break;
            case "3":
                System.out.print("Введите курс: ");
                int kurs = Integer.parseInt(sc.nextLine().trim());
                for (ZachetnayaKnizhka k : knizhki) {
                    if (k.getKurs() == kurs) result.add(k);
                }
                break;
            default:
                System.out.println("Неверный выбор.");
                return;
        }

        if (result.isEmpty()) {
            System.out.println("Студенты не найдены.");
        } else {
            printStudents(result);
        }
    }

    public static void writeOtlichniki(List<ZachetnayaKnizhka> knizhki, String outputFile) {
        List<ZachetnayaKnizhka> otlichniki = getOtlichniki(knizhki);
        try (PrintWriter pw = new PrintWriter(new FileWriter(outputFile))) {
            for (ZachetnayaKnizhka k : otlichniki) {
                pw.println(k);
            }
            System.out.println("Отличники записаны в файл " + outputFile);
        } catch (IOException e) {
            System.out.println("Ошибка записи файла: " + e.getMessage());
        }
    }

    private static ZachetnayaKnizhka findKnizhka(List<ZachetnayaKnizhka> list,
                                                String f, String i, String o, int k, String g) {
        for (ZachetnayaKnizhka z : list) {
            if (z.getFam().equals(f) &&
                z.getImya().equals(i) &&
                z.getOtch().equals(o) &&
                z.getKurs() == k &&
                z.getGroup().equals(g)) {
                return z;
            }
        }
        return null;
    }
}
