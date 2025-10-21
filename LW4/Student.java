import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.*;
import java.util.Objects;

public class Student {

    private String name;
    private String surname;
    private String fatherName;
    private int courseNumber;
    private int groupNumber;
    private LocalRegistry gradesInfo;

    // ✅ 1. Обязателен публичный пустой конструктор для Jackson
    public Student() {
        this.gradesInfo = new LocalRegistry();
    }

    // ✅ 2. Конструктор с аннотациями @JsonProperty (чтобы Jackson знал, как заполнять поля)
    @JsonCreator
    public Student(
            @JsonProperty("name") String name,
            @JsonProperty("surname") String surname,
            @JsonProperty("fatherName") String fatherName,
            @JsonProperty("courseNumber") int courseNumber,
            @JsonProperty("groupNumber") int groupNumber,
            @JsonProperty("gradesInfo") LocalRegistry gradesInfo) {

        this.name = name;
        this.surname = surname;
        this.fatherName = fatherName;
        this.courseNumber = courseNumber;
        this.groupNumber = groupNumber;
        this.gradesInfo = gradesInfo != null ? gradesInfo : new LocalRegistry();
    }

    // ✅ 3. Геттеры и сеттеры (Jackson их использует)
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSurname() { return surname; }
    public void setSurname(String surname) { this.surname = surname; }

    public String getFatherName() { return fatherName; }
    public void setFatherName(String fatherName) { this.fatherName = fatherName; }

    public int getCourseNumber() { return courseNumber; }
    public void setCourseNumber(int courseNumber) { this.courseNumber = courseNumber; }

    public int getGroupNumber() { return groupNumber; }
    public void setGroupNumber(int groupNumber) { this.groupNumber = groupNumber; }

    public LocalRegistry getGradesInfo() { return gradesInfo; }
    public void setGradesInfo(LocalRegistry gradesInfo) { this.gradesInfo = gradesInfo; }

    // ✅ 4. Остальной функционал без изменений
    @Override
    public String toString() {
        return name + " " + surname + " (" + fatherName + ")\n"
                + "Course: " + courseNumber + ", Group: " + groupNumber + "\n"
                + gradesInfo.toString()
                + String.format("Average mark: %.2f", getAverageMark());
    }

    public double getAverageMark() {
        return gradesInfo.getAverageMark();
    }

    public void saveToTextFile(String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println(name);
            writer.println(surname);
            writer.println(fatherName);
            writer.println(courseNumber);
            writer.println(groupNumber);
            writer.println(gradesInfo.allSessions.size());
            for (LocalRegistry.Session s : gradesInfo.allSessions) {
                writer.println(s.sessionNumber);
                writer.println(s.marks.size());
                for (LocalRegistry.Session.Mark m : s.marks) {
                    writer.println(m.subject + "," + m.evaluation);
                }
            }
            System.out.println("✅ Saved to text file: " + filename);
        } catch (IOException e) {
            System.err.println("❌ Error saving to file: " + e.getMessage());
        }
    }

    public static Student loadFromTextFile(String filename) {
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String name = reader.readLine();
            String surname = reader.readLine();
            String fatherName = reader.readLine();
            int courseNumber = Integer.parseInt(reader.readLine());
            int groupNumber = Integer.parseInt(reader.readLine());

            LocalRegistry registry = new LocalRegistry();
            int sessionCount = Integer.parseInt(reader.readLine());
            for (int i = 0; i < sessionCount; i++) {
                int sessionNumber = Integer.parseInt(reader.readLine());
                LocalRegistry.Session session = new LocalRegistry.Session(sessionNumber);
                int markCount = Integer.parseInt(reader.readLine());
                for (int j = 0; j < markCount; j++) {
                    String[] parts = reader.readLine().split(",");
                    session.marks.add(new LocalRegistry.Session.Mark(parts[0], Integer.parseInt(parts[1])));
                }
                registry.allSessions.add(session);
            }

            System.out.println("✅ Loaded from text file: " + filename);
            return new Student(name, surname, fatherName, courseNumber, groupNumber, registry);
        } catch (IOException e) {
            System.err.println("❌ Error reading file: " + e.getMessage());
            return null;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Student)) return false;
        Student student = (Student) o;
        return Objects.equals(name.toLowerCase(), student.name.toLowerCase())
                && Objects.equals(surname.toLowerCase(), student.surname.toLowerCase())
                && Objects.equals(fatherName.toLowerCase(), student.fatherName.toLowerCase());
    }

    @Override
    public int hashCode() {
        return Objects.hash(name.toLowerCase(), surname.toLowerCase(), fatherName.toLowerCase());
    }
}
