package service;

import entity.Employee;
import java.time.LocalDate;
import java.util.List;

public class ThreadAnalyticsService {

    private final int threadCount;

    public ThreadAnalyticsService() {
        this.threadCount = Runtime.getRuntime().availableProcessors();
    }

    public int getThreadCount() {
        return threadCount;
    }

    public double calculateAverageSalaryForPeriod(List<Employee> employees, LocalDate from, LocalDate to)
            throws InterruptedException {
        int total = employees.size();
        int chunkSize = total / threadCount;
        Thread[] threads = new Thread[threadCount];
        double[] partialSums = new double[threadCount];
        int[] partialCounts = new int[threadCount];

        for (int i = 0; i < threadCount; i++) {
            final int index = i;
            final int start = i * chunkSize;
            final int end = (i == threadCount - 1) ? total : start + chunkSize;

            Runnable task = new Runnable() {
                @Override
                public void run() {
                    double localSum = 0;
                    int localCount = 0;
                    for (int j = start; j < end; j++) {
                        Employee emp = employees.get(j);
                        LocalDate date = emp.getWorkDate();
                        if (!date.isBefore(from) && !date.isAfter(to)) {
                            localSum += emp.getSalary();
                            localCount++;
                        }
                    }
                    partialSums[index] = localSum;
                    partialCounts[index] = localCount;
                }
            };

            threads[i] = new Thread(task);
            threads[i].start();
        }

        double totalSum = 0;
        int totalCount = 0;
        for (int i = 0; i < threadCount; i++) {
            threads[i].join();
            totalSum += partialSums[i];
            totalCount += partialCounts[i];
        }

        return totalCount == 0 ? 0 : totalSum / totalCount;
    }

    public int countByExperienceGreaterThan(List<Employee> employees, int minYears)
            throws InterruptedException {
        int total = employees.size();
        int chunkSize = total / threadCount;
        Thread[] threads = new Thread[threadCount];
        int[] partialCounts = new int[threadCount];

        for (int i = 0; i < threadCount; i++) {
            final int index = i;
            final int start = i * chunkSize;
            final int end = (i == threadCount - 1) ? total : start + chunkSize;

            Runnable task = new Runnable() {
                @Override
                public void run() {
                    int localCount = 0;
                    for (int j = start; j < end; j++) {
                        if (employees.get(j).getExperienceYears() > minYears) {
                            localCount++;
                        }
                    }
                    partialCounts[index] = localCount;
                }
            };

            threads[i] = new Thread(task);
            threads[i].start();
        }

        int totalCount = 0;
        for (int i = 0; i < threadCount; i++) {
            threads[i].join();
            totalCount += partialCounts[i];
        }

        return totalCount;
    }

    public double[] findMinAndMaxSalary(List<Employee> employees) throws InterruptedException {
        int total = employees.size();
        int chunkSize = total / threadCount;
        Thread[] threads = new Thread[threadCount];
        double[] partialMins = new double[threadCount];
        double[] partialMaxs = new double[threadCount];

        for (int i = 0; i < threadCount; i++) {
            final int index = i;
            final int start = i * chunkSize;
            final int end = (i == threadCount - 1) ? total : start + chunkSize;

            Runnable task = new Runnable() {
                @Override
                public void run() {
                    double localMin = Double.MAX_VALUE;
                    double localMax = Double.MIN_VALUE;
                    for (int j = start; j < end; j++) {
                        double salary = employees.get(j).getSalary();
                        if (salary < localMin) {
                            localMin = salary;
                        }
                        if (salary > localMax) {
                            localMax = salary;
                        }
                    }
                    partialMins[index] = localMin;
                    partialMaxs[index] = localMax;
                }
            };

            threads[i] = new Thread(task);
            threads[i].start();
        }

        double globalMin = Double.MAX_VALUE;
        double globalMax = Double.MIN_VALUE;
        for (int i = 0; i < threadCount; i++) {
            threads[i].join();
            if (partialMins[i] < globalMin) {
                globalMin = partialMins[i];
            }
            if (partialMaxs[i] > globalMax) {
                globalMax = partialMaxs[i];
            }
        }

        return new double[]{globalMin, globalMax};
    }

    public int countByEducation(List<Employee> employees, String education)
            throws InterruptedException {
        int total = employees.size();
        int chunkSize = total / threadCount;
        Thread[] threads = new Thread[threadCount];
        int[] partialCounts = new int[threadCount];

        for (int i = 0; i < threadCount; i++) {
            final int index = i;
            final int start = i * chunkSize;
            final int end = (i == threadCount - 1) ? total : start + chunkSize;

            Runnable task = new Runnable() {
                @Override
                public void run() {
                    int localCount = 0;
                    for (int j = start; j < end; j++) {
                        if (employees.get(j).getEducation().equals(education)) {
                            localCount++;
                        }
                    }
                    partialCounts[index] = localCount;
                }
            };

            threads[i] = new Thread(task);
            threads[i].start();
        }

        int totalCount = 0;
        for (int i = 0; i < threadCount; i++) {
            threads[i].join();
            totalCount += partialCounts[i];
        }

        return totalCount;
    }

    public long calculateTotalHoursForPeriod(List<Employee> employees, LocalDate from, LocalDate to)
            throws InterruptedException {
        int total = employees.size();
        int chunkSize = total / threadCount;
        Thread[] threads = new Thread[threadCount];
        long[] partialHours = new long[threadCount];

        for (int i = 0; i < threadCount; i++) {
            final int index = i;
            final int start = i * chunkSize;
            final int end = (i == threadCount - 1) ? total : start + chunkSize;

            Runnable task = new Runnable() {
                @Override
                public void run() {
                    long localHours = 0;
                    for (int j = start; j < end; j++) {
                        Employee emp = employees.get(j);
                        LocalDate date = emp.getWorkDate();
                        if (!date.isBefore(from) && !date.isAfter(to)) {
                            localHours += emp.getWorkedHours();
                        }
                    }
                    partialHours[index] = localHours;
                }
            };

            threads[i] = new Thread(task);
            threads[i].start();
        }

        long totalHours = 0;
        for (int i = 0; i < threadCount; i++) {
            threads[i].join();
            totalHours += partialHours[i];
        }

        return totalHours;
    }

}