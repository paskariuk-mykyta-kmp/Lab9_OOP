package entity;

import java.time.LocalDate;

public class Employee {

    private int id;
    private String fullName;
    private double salary;
    private int experienceYears;
    private String education;
    private LocalDate workDate;
    private int workedHours;

    public Employee(int id, String fullName, double salary, int experienceYears,
                    String education, LocalDate workDate, int workedHours) {
        this.id = id;
        this.fullName = fullName;
        this.salary = salary;
        this.experienceYears = experienceYears;
        this.education = education;
        this.workDate = workDate;
        this.workedHours = workedHours;
    }

    public int getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public double getSalary() {
        return salary;
    }

    public int getExperienceYears() {
        return experienceYears;
    }

    public String getEducation() {
        return education;
    }

    public LocalDate getWorkDate() {
        return workDate;
    }

    public int getWorkedHours() {
        return workedHours;
    }

    @Override
    public String toString() {
        return "Працівник [ID=" + id + ", ПІБ='" + fullName + "', ЗП=" + salary
                + " грн, досвід=" + experienceYears + " р., освіта='" + education
                + "', дата=" + workDate + ", годин=" + workedHours + "]";
    }

}