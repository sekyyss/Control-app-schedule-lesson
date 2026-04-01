


import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class ScheduleApp {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter FULL_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    // Расписание уроков
    private static final List<Lesson> SCHEDULE = Arrays.asList(
            new Lesson(LocalTime.of(9, 0), "Математика"),
            new Lesson(LocalTime.of(10, 45), "Физика"),
            new Lesson(LocalTime.of(12, 30), "Русский язык"),
            new Lesson(LocalTime.of(14, 15), "Английский"),
            new Lesson(LocalTime.of(16, 0), "История"),
            new Lesson(LocalTime.of(17, 45), "Информатика")
    );

    private static class Lesson {
        LocalTime startTime;
        String subject;

        Lesson(LocalTime startTime, String subject) {
            this.startTime = startTime;
            this.subject = subject;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== Расписание уроков ===");
        System.out.println("Команды: now, next, previous, 'list lesson', exit");
        System.out.println();

        while (true) {
            System.out.print("> ");
            String command = scanner.nextLine().trim().toLowerCase();

            switch (command) {
                case "now":
                    showCurrentLesson();
                    break;
                case "next":
                    showNextLesson();
                    break;
                case "previous":
                    showPreviousLesson();
                    break;
                case "list lesson":
                    showFullSchedule();
                    break;
                case "exit":
                    System.out.println("До свидания!");
                    return;
                default:
                    System.out.println("""
                            Неизвестная команда. Доступно: now, next, previous, 'list lesson', exit""");
            }
            System.out.println();
        }
    }

    private static void showFullSchedule() {
        System.out.println("Полное расписание уроков:");
        System.out.println( "Scheldue Lesson ");

        for (int i = 0; i < SCHEDULE.size(); i++) {
            Lesson lesson = SCHEDULE.get(i);
            System.out.printf("%d. %s - %s%n",
                    i + 1,
                    lesson.startTime.format(TIME_FORMAT),
                    lesson.subject
            );
        }
        System.out.println("─────────────────────────");
    }

    static void showCurrentLesson() {
        LocalDateTime now = LocalDateTime.now();
        LocalTime currentTime = now.toLocalTime();

        Optional<Lesson> currentLesson = findCurrentLesson(currentTime);

        if (currentLesson.isPresent()) {
            System.out.println("Сейчас идет: " + currentLesson.get().subject);
            System.out.println("Время начала: " + currentLesson.get().startTime.format(TIME_FORMAT));
            System.out.println("Текущее время: " + currentTime.format(TIME_FORMAT));
        } else {
            System.out.println("Сейчас нет урока. Перемена.");
            Optional<Lesson> nextLesson = SCHEDULE.stream()
                    .filter(lesson -> lesson.startTime.isAfter(currentTime))
                    .findFirst();

            if (nextLesson.isPresent()) {
                long minutesUntilNext = ChronoUnit.MINUTES.between(currentTime, nextLesson.get().startTime);
                System.out.println("Следующий урок: " + nextLesson.get().subject + " через " +
                        minutesUntilNext + " минут");
            } else {
                System.out.println("Уроки на сегодня закончились.");
            }
        }
    }

    private static void showNextLesson() {
        LocalTime currentTime = LocalTime.now();

        Optional<Lesson> nextLesson = SCHEDULE.stream()
                .filter(lesson -> lesson.startTime.isAfter(currentTime))
                .findFirst();

        if (nextLesson.isPresent()) {
            long minutesUntilNext = ChronoUnit.MINUTES.between(currentTime, nextLesson.get().startTime);
            System.out.println("Следующий урок: " + nextLesson.get().subject);
            System.out.println("Время начала: " + nextLesson.get().startTime.format(TIME_FORMAT));
            System.out.println("Через: " + minutesUntilNext + " минут");
        } else {
            System.out.println("Уроки на сегодня закончились.");
        }
    }

    private static void showPreviousLesson() {
        LocalTime currentTime = LocalTime.now();

        Optional<Lesson> previousLesson = SCHEDULE.stream()
                .filter(lesson -> lesson.startTime.isBefore(currentTime))
                .max(Comparator.comparing(lesson -> lesson.startTime));

        if (previousLesson.isPresent()) {
            System.out.println("Предыдущий урок: " + previousLesson.get().subject);
            System.out.println("Время начала: " + previousLesson.get().startTime.format(TIME_FORMAT));
        } else {
            System.out.println("Сегодня еще не было уроков.");
        }
    }

    private static Optional<Lesson> findCurrentLesson(LocalTime currentTime) {
        return SCHEDULE.stream()
                .filter(lesson -> {
                    LocalTime endTime = lesson.startTime.plusMinutes(45);
                    return !currentTime.isBefore(lesson.startTime) && currentTime.isBefore(endTime);
                })
                .findFirst();
    }
}