import java.io.*;
import java.util.*;

class StudentSetOperations {
    private Set<Student> setA = new HashSet<>();
    private Set<Student> setB = new HashSet<>();

    public void loadSetA(String filename) {
        setA = loadFromFile(filename);
        System.out.println("✅ Loaded Set A from " + filename);
    }

    public void loadSetB(String filename) {
        setB = loadFromFile(filename);
        System.out.println("✅ Loaded Set B from " + filename);
    }

    private Set<Student> loadFromFile(String filename) {
        Set<Student> resultSet = new HashSet<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            int studentCount = Integer.parseInt(reader.readLine());
            for (int i = 0; i < studentCount; i++) {
                String name = reader.readLine();
                String surname = reader.readLine();
                String fatherName = reader.readLine();
                int courseNumber = Integer.parseInt(reader.readLine());
                int groupNumber = Integer.parseInt(reader.readLine());

                LocalRegistry localRegistry = new LocalRegistry();
                int sessionCount = Integer.parseInt(reader.readLine());
                for (int j = 0; j < sessionCount; j++) {
                    int sessionNumber = Integer.parseInt(reader.readLine());
                    LocalRegistry.Session session = new LocalRegistry.Session(sessionNumber);
                    int markCount = Integer.parseInt(reader.readLine());
                    for (int k = 0; k < markCount; k++) {
                        String[] parts = reader.readLine().split(",");
                        session.marks.add(new LocalRegistry.Session.Mark(parts[0], Integer.parseInt(parts[1])));
                    }
                    localRegistry.allSessions.add(session);
                }

                resultSet.add(new Student(name, surname, fatherName, courseNumber, groupNumber, localRegistry));
            }
        } catch (IOException e) {
            System.err.println("❌ Error loading file: " + e.getMessage());
        }
        return resultSet;
    }

    public Set<Student> union() {
        Set<Student> result = new HashSet<>(setA);
        result.addAll(setB);
        return result;
    }

    public Set<Student> intersection() {
        Set<Student> result = new HashSet<>(setA);
        result.retainAll(setB);
        return result;
    }

    public Set<Student> differenceAminusB() {
        Set<Student> result = new HashSet<>(setA);
        result.removeAll(setB);
        return result;
    }

    public Set<Student> differenceBminusA() {
        Set<Student> result = new HashSet<>(setB);
        result.removeAll(setA);
        return result;
    }

    public void printStudents(Set<Student> students) {
        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }
        for (Student s : students) {
            System.out.println(s);
        }
    }
}
