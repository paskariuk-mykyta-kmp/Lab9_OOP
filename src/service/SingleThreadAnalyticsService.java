package service;

import entity.Employee;
import java.time.LocalDate;
import java.util.List;

public class SingleThreadAnalyticsService {

    public double calculateAverageSalaryForPeriod(List<Employee> employees, LocalDate from, LocalDate to) {
        double sum = 0;
        int count = 0;
        for (Employee emp : employees) {
            LocalDate date = emp.getWorkDate();
            if (!date.isBefore(from) && !date.isAfter(to)) {
                sum += emp.getSalary();
                count++;
            }
        }
        return count == 0 ? 0 : sum / count;
    }

    public int countByExperienceGreaterThan(List<Employee> employees, int minYears) {
        int count = 0;
        for (Employee emp : employees) {
            if (emp.getExperienceYears() > minYears) {
                count++;
            }
        }
        return count;
    }

    public double[] findMinAndMaxSalary(List<Employee> employees) {
        double min = Double.MAX_VALUE;
        double max = Double.MIN_VALUE;
        for (Employee emp : employees) {
            double salary = emp.getSalary();
            if (salary < min) {
                min = salary;
            }
            if (salary > max) {
                max = salary;
            }
        }
        return new double[]{min, max};
    }

    public int countByEducation(List<Employee> employees, String education) {
        int count = 0;
        for (Employee emp : employees) {
            if (emp.getEducation().equals(education)) {
                count++;
            }
        }
        return count;
    }

    public long calculateTotalHoursForPeriod(List<Employee> employees, LocalDate from, LocalDate to) {
        long totalHours = 0;
        for (Employee emp : employees) {
            LocalDate date = emp.getWorkDate();
            if (!date.isBefore(from) && !date.isAfter(to)) {
                totalHours += emp.getWorkedHours();
            }
        }
        return totalHours;
    }

}