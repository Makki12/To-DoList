import javafx.application.Platform;
import javafx.scene.control.Alert;
import java.time.LocalDateTime;
import java.util.Timer;
import java.util.TimerTask;

public class ReminderChecker {
    private final Timer timer = new Timer(true);
    private final TaskDatabase db = new TaskDatabase();

    public void start() {
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                LocalDateTime now = LocalDateTime.now();

                for (Task task : db.getAllTasks()) {
                    if (task.getReminderTime() == null || task.isCompleted()) continue;

                    LocalDateTime reminder = task.getReminderTime();
                    String repeat = task.getRepeatInterval();

                    // 🔁 Tekrarlayan görevler için ileri tarih hesapla
                    if (repeat != null && !repeat.equals("Yok")) {
                        while (reminder.isBefore(now.minusSeconds(30))) {
                            reminder = switch (repeat) {
                                case "Günlük" -> reminder.plusDays(1);
                                case "Haftalık" -> reminder.plusWeeks(1);
                                case "Aylık" -> reminder.plusMonths(1);
                                default -> reminder;
                            };
                        }

                        task.setReminderTime(reminder); // yeni tarihi güncelle
                        db.updateTask(task);
                    }

                    // 🛎 Hatırlatma zamanı gelmişse göster
                    if (reminder.isBefore(now.plusSeconds(1)) && reminder.isAfter(now.minusSeconds(30))) {
                        Platform.runLater(() -> {
                            Alert alert = new Alert(Alert.AlertType.INFORMATION);
                            alert.setTitle("Hatırlatma");
                            alert.setHeaderText("Görev Zamanı Geldi!");
                            alert.setContentText(task.getDescription());
                            alert.show();
                        });
                    }
                }
            }
        }, 0, 30_000); // her 30 saniyede bir kontrol
    }

    public void stop() {
        timer.cancel();
    }
}
