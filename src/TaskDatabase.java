// src/TaskDatabase.java
import javafx.application.Platform;
import javafx.scene.control.Alert;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class TaskDatabase {
    private static final String DB_URL = "jdbc:sqlite:tasks.db";

    static {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            String createTableSQL = """
                CREATE TABLE IF NOT EXISTS tasks (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    title TEXT,
                    description TEXT NOT NULL,
                    completed INTEGER NOT NULL,
                    reminder_time TEXT,
                    repeat_interval TEXT,
                    category TEXT
                );
                """;
            stmt.execute(createTableSQL);
        } catch (SQLException e) {
            Platform.runLater(() -> {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Veritabanı Hatası");
                alert.setHeaderText("İşlem sırasında bir hata oluştu");
                alert.setContentText(e.getMessage());
                alert.showAndWait();
            });
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public List<Task> getAllTasks() {
        return getTasksByQuery("SELECT * FROM tasks");
    }

    public List<Task> getCompletedTasks() {
        return getTasksByQuery("SELECT * FROM tasks WHERE completed = 1");
    }

    public List<Task> getIncompleteTasks() {
        return getTasksByQuery("SELECT * FROM tasks WHERE completed = 0");
    }

    // Filtreli görev sorgulama
    public List<Task> getFilteredTasks(String statusFilter, String search) {
        String categoryFilter = Main.getCategoryFilter();
        StringBuilder query = new StringBuilder("SELECT * FROM tasks");
        List<String> conditions = new ArrayList<>();

        if (statusFilter != null) {
            switch (statusFilter) {
                case "Tamamlananlar" -> conditions.add("completed = 1");
                case "Tamamlanmamışlar" -> conditions.add("completed = 0");
            }
        }

        if (search != null && !search.isBlank()) {
            conditions.add("LOWER(description) LIKE LOWER('%" + search + "%')");
        }

        if (categoryFilter != null && !"Tüm Kategoriler".equals(categoryFilter)) {
            conditions.add("category = '" + categoryFilter + "'");
        }

        if (!conditions.isEmpty()) {
            query.append(" WHERE ").append(String.join(" AND ", conditions));
        }

        return getTasksByQuery(query.toString());
    }

    // Görevleri SQL sorgusuna göre getir
    private List<Task> getTasksByQuery(String query) {
        List<Task> tasks = new ArrayList<>();
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                String reminderStr = rs.getString("reminder_time");
                LocalDateTime reminderTime = null;
                if (reminderStr != null) {
                    reminderTime = LocalDateTime.parse(reminderStr);
                }

                Task task = new Task(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getInt("completed") == 1,
                        reminderTime,
                        rs.getString("repeat_interval"),
                        rs.getString("category")
                );

                tasks.add(task);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tasks;
    }

    public void insertTask(String title, String description, LocalDateTime reminderTime, String repeatInterval, String category) {
        String sql = "INSERT INTO tasks (title, description, completed, reminder_time, repeat_interval, category) VALUES (?, ?, 0, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, title);
            pstmt.setString(2, description);
            pstmt.setString(3, reminderTime != null ? reminderTime.toString() : null);
            pstmt.setString(4, repeatInterval);
            pstmt.setString(5, category);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateTaskStatus(int id, boolean completed) {
        String sql = "UPDATE tasks SET completed = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, completed ? 1 : 0);
            pstmt.setInt(2, id);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteTask(int id) {
        String sql = "DELETE FROM tasks WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateTask(Task task) {
        String sql = "UPDATE tasks SET title = ?, description = ?, completed = ?, reminder_time = ?, repeat_interval = ?, category = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, task.getTitle());
            pstmt.setString(2, task.getDescription());
            pstmt.setBoolean(3, task.isCompleted());

            if (task.getReminderTime() != null) {
                pstmt.setString(4, task.getReminderTime().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            } else {
                pstmt.setNull(4, Types.NULL);
            }

            pstmt.setString(5, task.getRepeatInterval());
            pstmt.setString(6, task.getCategory());
            pstmt.setInt(7, task.getId());

            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateTask(int id, String title, String description, LocalDateTime reminderTime, String repeatInterval, String category) {
        Task task = new Task(id, title, description, false, reminderTime, repeatInterval, category);
        updateTask(task);
    }
}
