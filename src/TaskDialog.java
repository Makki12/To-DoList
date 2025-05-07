import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class TaskDialog extends Stage {
    //deneme
    private boolean saved = false;
    private Task task;
    private TextField titleField;
    private TextField descriptionField;
    private DatePicker datePicker;
    private TextField timeField; // HH:mm formatında
    private ComboBox<String> repeatCombo;
    private TextField categoryField;

    public TaskDialog(Task task) {
        this.task = task == null ? new Task() : task;

        titleField = new TextField();
        descriptionField = new TextField();
        datePicker = new DatePicker();
        timeField = new TextField();
        repeatCombo = new ComboBox<>();
        categoryField = new TextField();

        // ComboBox içeriği
        repeatCombo.getItems().addAll("", "Günlük", "Haftalık", "Aylık");

        // Eski verileri doldur
        if (task != null) {
            titleField.setText(task.getTitle());
            descriptionField.setText(task.getDescription());
            if (task.getReminderTime() != null) {
                datePicker.setValue(task.getReminderTime().toLocalDate());
                timeField.setText(task.getReminderTime().toLocalTime().toString());
            }
            repeatCombo.setValue(task.getRepeatInterval() != null ? task.getRepeatInterval() : "");
            categoryField.setText(task.getCategory());
        }

        // UI
        Button saveButton = new Button("Save");
        Button cancelButton = new Button("Cancel");

        saveButton.setOnAction(e -> {
            saved = true;
            close();
        });

        cancelButton.setOnAction(e -> {
            saved = false;
            close();
        });

        // Layout
        GridPane grid = new GridPane();
        grid.setVgap(8);
        grid.setHgap(10);
        grid.setStyle("-fx-padding: 10;");

        grid.add(new Label("Title:"), 0, 0);
        grid.add(titleField, 1, 0);

        grid.add(new Label("Description:"), 0, 1);
        grid.add(descriptionField, 1, 1);

        grid.add(new Label("Reminder Date:"), 0, 2);
        grid.add(datePicker, 1, 2);

        grid.add(new Label("Reminder Time (HH:mm):"), 0, 3);
        grid.add(timeField, 1, 3);

        grid.add(new Label("Repeat Interval:"), 0, 4);
        grid.add(repeatCombo, 1, 4);

        grid.add(new Label("Category:"), 0, 5);
        grid.add(categoryField, 1, 5);

        grid.add(saveButton, 0, 6);
        grid.add(cancelButton, 1, 6);

        setScene(new Scene(grid));
        initModality(Modality.APPLICATION_MODAL);
        setTitle(task == null ? "Add Task" : "Edit Task");
    }

    

    public boolean isSaved() {
        return saved;
    }

    public String getTitleText() {
        return titleField.getText();
    }

    public String getDescription() {
        return descriptionField.getText();
    }

    public LocalDateTime getReminderTime() {
        if (datePicker.getValue() == null || timeField.getText().isBlank()) {
            return null;
        }
        try {
            LocalTime time = LocalTime.parse(timeField.getText());
            return LocalDateTime.of(datePicker.getValue(), time);
        } catch (Exception e) {
            return null;
        }
    }

    public String getRepeatInterval() {
        return repeatCombo.getValue();
    }

    public String getCategory() {
        return categoryField.getText();
    }
    public String getTitleInput() {
        return titleField.getText();
    }
    
    public String getDescriptionInput() {
        return descriptionField.getText();
    }
}
