// src/Task.java
import java.time.LocalDateTime;

public class Task {
    private int id;
    private String title;
    private String description;
    private boolean completed;
    private LocalDateTime reminderTime;
    private String repeatInterval;
    private String category;

    // Parametreli kurucu (veritabanından gelen görevler için)
    public Task(int id, String title, String description, boolean completed, LocalDateTime reminderTime, String repeatInterval, String category) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.completed = completed;
        this.reminderTime = reminderTime;
        this.repeatInterval = repeatInterval;
        this.category = category;
    }

    // Parametresiz kurucu (yeni görev oluştururken kullanılır)
    public Task() {
        this.id = -1;
        this.title = "";
        this.description = "";
        this.completed = false;
        this.reminderTime = null;
        this.repeatInterval = null;
        this.category = null;
    }

    // GETTER'lar
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public boolean isCompleted() { return completed; }
    public LocalDateTime getReminderTime() { return reminderTime; }
    public String getRepeatInterval() { return repeatInterval; }
    public String getCategory() { return category; }

    // SETTER'lar
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setCompleted(boolean completed) { this.completed = completed; }
    public void setReminderTime(LocalDateTime reminderTime) { this.reminderTime = reminderTime; }
    public void setRepeatInterval(String repeatInterval) { this.repeatInterval = repeatInterval; }
    public void setCategory(String category) { this.category = category; }

    // ListView için
    @Override
    public String toString() {
        return title != null && !title.isEmpty() ? title : "(No Title)";
    }
}
