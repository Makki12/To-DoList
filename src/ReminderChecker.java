import javafx.application.Platform;
import javafx.scene.control.Alert;
import java.time.LocalDateTime;
import java.util.Timer;
import java.util.TimerTask;

public class ReminderChecker {
    private Timer timer = new Timer(true);
    private TaskDatabase db = new TaskDatabase();

    public void start() {
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                LocalDateTime now = LocalDateTime.now();
                for (Task task : db.getAllTasks()) {
                    if (task.getReminderTime() != null &&
                        !task.isCompleted() &&
                        task.getReminderTime().isBefore(now.plusSeconds(1)) &&
                        task.getReminderTime().isAfter(now.minusSeconds(30))) {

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
        }, 0, 30_000); // 30 saniyede bir kontrol
    }

    public void stop() {
        timer.cancel();
    }
}
