package LW4;
import java.util.*;

public class ZachetnayaKnizhka {
    private String fam;
    private String imya;
    private String otch;
    private int kurs;
    private String group;
    private List<Session> sessions = new ArrayList<>();

    public ZachetnayaKnizhka(String fam, String imya, String otch, int kurs, String group) {
        this.fam = fam;
        this.imya = imya;
        this.otch = otch;
        this.kurs = kurs;
        this.group = group;
    }

    public void addSessionRecord(int num, String predmet, String tip, int ocenka) {
        sessions.add(new Session(num, predmet, tip, ocenka));
    }

    public boolean isOtlichnik() {
        for (Session s : sessions) {
            if (s.tip.equals("экзамен") && s.ocenka < 9) return false;
            if (s.tip.equals("зачет") && s.ocenka == 0) return false;
        }
        return true;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Session s : sessions) {
            sb.append(fam).append(" ").append(imya).append(" ").append(otch).append(" ")
              .append(kurs).append(" ").append(group).append(" ")
              .append("Сессия: ").append(s.num).append(" ")
              .append("Предмет: ").append(s.predmet).append(" ")
              .append("Тип: ").append(s.tip).append(" ")
              .append("Оценка: ").append(s.ocenka).append("\n");
        }
        return sb.toString();
    }

    // внутренний класс
    public class Session {
        int num;
        String predmet;
        String tip;
        int ocenka;

        Session(int num, String predmet, String tip, int ocenka) {
            this.num = num;
            this.predmet = predmet;
            this.tip = tip;
            this.ocenka = ocenka;
        }
    }

    // геттеры
    public String getFam() { return fam; }
    public String getImya() { return imya; }
    public String getOtch() { return otch; }
    public int getKurs() { return kurs; }
    public String getGroup() { return group; }
    public List<Session> getSessions() { return sessions; }
}
