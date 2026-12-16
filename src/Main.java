import entity.Employee;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import persistence.EmployeePersistence;
import service.ExecutorAnalyticsService;
import service.RaceConditionDemoService;
import service.SingleThreadAnalyticsService;
import service.ThreadAnalyticsService;

public class Main {

    public static void main(String[] args) {
        EmployeePersistence persistence = new EmployeePersistence();
        SingleThreadAnalyticsService singleService = new SingleThreadAnalyticsService();
        ThreadAnalyticsService threadService = new ThreadAnalyticsService();
        ExecutorAnalyticsService executorService = new ExecutorAnalyticsService();
        RaceConditionDemoService raceService = new RaceConditionDemoService();

        int recordsCount = 1000000;
        LocalDate periodFrom = LocalDate.of(2026, 1, 1);
        LocalDate periodTo = LocalDate.of(2026, 6, 30);
        int minExperience = 5;
        String targetEducation = "Вища";

        try {
            System.out.println("Доступно логічних процесорів: " + threadService.getThreadCount());

            long genStart = System.nanoTime();
            persistence.createTable();
            persistence.generateAndInsertEmployees(recordsCount);
            double genTimeMs = (System.nanoTime() - genStart) / 1000000.0;
            System.out.println("Згенеровано та записано в БД H2 записів: " + recordsCount
                    + " (час: " + String.format(Locale.US, "%.2f", genTimeMs) + " мс)");

            List<Employee> employees = persistence.findAll();
            System.out.println("Завантажено з БД записів: " + employees.size());
            System.out.println("Приклад першого запису: " + employees.get(0) + "\n");

            System.out.println("=== Багатопотокові обчислення через Thread + Runnable + join() ===");
            long t1Start = System.nanoTime();
            double avgSalaryThread = threadService.calculateAverageSalaryForPeriod(employees, periodFrom, periodTo);
            double t1Ms = (System.nanoTime() - t1Start) / 1000000.0;

            int expCountThread = threadService.countByExperienceGreaterThan(employees, minExperience);
            double[] minMaxSalary = threadService.findMinAndMaxSalary(employees);

            long t4Start = System.nanoTime();
            int eduCountThread = threadService.countByEducation(employees, targetEducation);
            double t4Ms = (System.nanoTime() - t4Start) / 1000000.0;

            long t5Start = System.nanoTime();
            long hoursThread = threadService.calculateTotalHoursForPeriod(employees, periodFrom, periodTo);
            double t5Ms = (System.nanoTime() - t5Start) / 1000000.0;

            System.out.println("3.1. Середня ЗП за період (" + periodFrom + " - " + periodTo + "): "
                    + String.format(Locale.US, "%.2f", avgSalaryThread) + " грн");
            System.out.println("3.2. Працівників із досвідом > " + minExperience + " років: " + expCountThread);
            System.out.println("3.3. Найнижча ЗП: " + minMaxSalary[0] + " грн | Найвища ЗП: " + minMaxSalary[1] + " грн");
            System.out.println("3.4. Працівників з освітою '" + targetEducation + "': " + eduCountThread);
            System.out.println("3.5. Загальна кількість годин за період: " + hoursThread + " год.\n");

            System.out.println("=== Багатопотокові обчислення через ExecutorService + Callable + Future ===");
            long e1Start = System.nanoTime();
            double avgSalaryExec = executorService.calculateAverageSalaryForPeriod(employees, periodFrom, periodTo);
            double e1Ms = (System.nanoTime() - e1Start) / 1000000.0;

            long e4Start = System.nanoTime();
            int eduCountExec = executorService.countByEducation(employees, targetEducation);
            double e4Ms = (System.nanoTime() - e4Start) / 1000000.0;

            long e5Start = System.nanoTime();
            long hoursExec = executorService.calculateTotalHoursForPeriod(employees, periodFrom, periodTo);
            double e5Ms = (System.nanoTime() - e5Start) / 1000000.0;

            System.out.println("3.1. Середня ЗП (ExecutorService): "
                    + String.format(Locale.US, "%.2f", avgSalaryExec) + " грн");
            System.out.println("3.4. Працівників з освітою '" + targetEducation + "' (ExecutorService): " + eduCountExec);
            System.out.println("3.5. Загальна кількість годин (ExecutorService): " + hoursExec + " год.\n");

            System.out.println("=== Демонстрація Race Condition (досвід > " + minExperience + " років) ===");
            int unsafeResult = raceService.countUnsafe(employees, minExperience);
            int syncResult = raceService.countWithSynchronized(employees, minExperience);
            int atomicResult = raceService.countWithAtomicInteger(employees, minExperience);

            System.out.println("Без синхронізації (Race Condition): " + unsafeResult);
            System.out.println("Із використанням synchronized:       " + syncResult);
            System.out.println("Із використанням AtomicInteger:      " + atomicResult);
            System.out.println("Втрачено записів через гонку потоків: " + (atomicResult - unsafeResult) + "\n");

            System.out.println("=== Порівняння часу виконання (однопотоково vs Thread vs ExecutorService) ===");
            long s1Start = System.nanoTime();
            singleService.calculateAverageSalaryForPeriod(employees, periodFrom, periodTo);
            double s1Ms = (System.nanoTime() - s1Start) / 1000000.0;

            long s4Start = System.nanoTime();
            singleService.countByEducation(employees, targetEducation);
            double s4Ms = (System.nanoTime() - s4Start) / 1000000.0;

            long s5Start = System.nanoTime();
            singleService.calculateTotalHoursForPeriod(employees, periodFrom, periodTo);
            double s5Ms = (System.nanoTime() - s5Start) / 1000000.0;

            System.out.println("Завдання 3.1 (Середня ЗП): Single = " + String.format(Locale.US, "%.2f", s1Ms)
                    + " мс | Thread = " + String.format(Locale.US, "%.2f", t1Ms)
                    + " мс | ExecutorService = " + String.format(Locale.US, "%.2f", e1Ms) + " мс");
            System.out.println("Завдання 3.4 (Освіта):     Single = " + String.format(Locale.US, "%.2f", s4Ms)
                    + " мс | Thread = " + String.format(Locale.US, "%.2f", t4Ms)
                    + " мс | ExecutorService = " + String.format(Locale.US, "%.2f", e4Ms) + " мс");
            System.out.println("Завдання 3.5 (Години):     Single = " + String.format(Locale.US, "%.2f", s5Ms)
                    + " мс | Thread = " + String.format(Locale.US, "%.2f", t5Ms)
                    + " мс | ExecutorService = " + String.format(Locale.US, "%.2f", e5Ms) + " мс");

        } catch (Exception e) {
            System.out.println("Помилка виконання програми: " + e.getMessage());
        }
    }

}