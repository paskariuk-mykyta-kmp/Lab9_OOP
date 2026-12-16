package persistence;

import com.github.javafaker.Faker;
import entity.Employee;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class EmployeePersistence {

    public void createTable() throws SQLException {
        String dropSql = "DROP TABLE IF EXISTS employees";
        String createSql = "CREATE TABLE employees ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "full_name VARCHAR(100) NOT NULL, "
                + "salary DOUBLE NOT NULL, "
                + "experience_years INT NOT NULL, "
                + "education VARCHAR(50) NOT NULL, "
                + "work_date DATE NOT NULL, "
                + "worked_hours INT NOT NULL"
                + ")";

        try (Connection con = DatabaseConnection.getConnection();
             Statement stmt = con.createStatement()) {
            stmt.execute(dropSql);
            stmt.execute(createSql);
        }
    }

    public void generateAndInsertEmployees(int count) throws SQLException {
        Faker faker = new Faker();
        int poolSize = 500;
        String[] firstNames = new String[poolSize];
        String[] lastNames = new String[poolSize];
        for (int i = 0; i < poolSize; i++) {
            firstNames[i] = faker.name().firstName();
            lastNames[i] = faker.name().lastName();
        }

        String[] educations = {
                "Вища",
                "Середня спеціальна",
                "Неповна вища",
                "Середня"
        };

        String sql = "INSERT INTO employees (full_name, salary, experience_years, education, work_date, worked_hours) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            con.setAutoCommit(false);
            ThreadLocalRandom random = ThreadLocalRandom.current();

            for (int i = 1; i <= count; i++) {
                String fullName = firstNames[random.nextInt(poolSize)] + " " + lastNames[random.nextInt(poolSize)];
                double salary = Math.round((12000.0 + random.nextDouble(48000.0)) * 100.0) / 100.0;
                int experienceYears = random.nextInt(0, 21);
                String education = educations[random.nextInt(educations.length)];
                LocalDate workDate = LocalDate.of(2026, random.nextInt(1, 13), random.nextInt(1, 29));
                int workedHours = random.nextInt(120, 201);

                ps.setString(1, fullName);
                ps.setDouble(2, salary);
                ps.setInt(3, experienceYears);
                ps.setString(4, education);
                ps.setDate(5, Date.valueOf(workDate));
                ps.setInt(6, workedHours);
                ps.addBatch();

                if (i % 10000 == 0) {
                    ps.executeBatch();
                }
            }

            ps.executeBatch();
            con.commit();
            con.setAutoCommit(true);
        }
    }

    public List<Employee> findAll() throws SQLException {
        List<Employee> employees = new ArrayList<>(1000000);
        String sql = "SELECT id, full_name, salary, experience_years, education, work_date, worked_hours FROM employees";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setFetchSize(10000);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String fullName = rs.getString("full_name");
                    double salary = rs.getDouble("salary");
                    int experienceYears = rs.getInt("experience_years");
                    String education = rs.getString("education");
                    LocalDate workDate = rs.getDate("work_date").toLocalDate();
                    int workedHours = rs.getInt("worked_hours");

                    employees.add(new Employee(id, fullName, salary, experienceYears, education, workDate, workedHours));
                }
            }
        }
        return employees;
    }

}