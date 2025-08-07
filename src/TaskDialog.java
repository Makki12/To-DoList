import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.time.LocalDateTime;
import java.time.LocalTime;

public class TaskDialog extends Stage {
    private boolean saved = false;
    private TextField titleField;
    private TextField descriptionField;
    private DatePicker datePicker;
    private ComboBox<Integer> hourBox;
    private ComboBox<Integer> minuteBox;
    private ComboBox<String> repeatCombo;
    private ComboBox<String> categoryBox;

    public TaskDialog(Task task) {
        
        titleField = new TextField();
        descriptionField = new TextField();
        datePicker = new DatePicker();

        hourBox = new ComboBox<>();
        minuteBox = new ComboBox<>();
        for (int i = 0; i < 24; i++) hourBox.getItems().add(i);
        for (int i = 0; i < 60; i++) minuteBox.getItems().add(i);

        repeatCombo = new ComboBox<>();
        repeatCombo.getItems().addAll("Yok", "Günlük", "Haftalık", "Aylık");
        repeatCombo.setValue("Yok");

        repeatCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
        if (!"Yok".equals(newVal)) {
                if (hourBox.getValue() == null || minuteBox.getValue() == null) {
                    hourBox.requestFocus();
                }
            }
        });
        
        categoryBox = new ComboBox<>();
        categoryBox.getItems().addAll("İş", "Kişisel", "Alışveriş", "Okul", "Diğer");
        categoryBox.setValue("Diğer");
        categoryBox.setEditable(true);
        categoryBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            categoryBox.setEditable("Diğer".equals(newVal));
            if (!"Diğer".equals(newVal)) {
                categoryBox.getEditor().setText(newVal); // diğerlerini sabitle
            }   
        });

        if (task != null) {
            titleField.setText(task.getTitle());
            descriptionField.setText(task.getDescription());
            if (task.getReminderTime() != null) {
                datePicker.setValue(task.getReminderTime().toLocalDate());
                hourBox.setValue(task.getReminderTime().getHour());
                minuteBox.setValue(task.getReminderTime().getMinute());
            }
            repeatCombo.setValue(task.getRepeatInterval() != null ? task.getRepeatInterval() : "Yok");
            categoryBox.setValue(task.getCategory() != null ? task.getCategory() : "Diğer");
        }

        Button saveButton = new Button("Save");
        Button cancelButton = new Button("Cancel");

        saveButton.setOnAction(e -> {
            boolean repeat = getRepeatInterval() != null && !getRepeatInterval().equals("Yok");
            Integer hour = hourBox.getValue();
            Integer minute = minuteBox.getValue();
            boolean hasTime = hour != null && minute != null;
            boolean hasDate = datePicker.getValue() != null;

            if (repeat && (!hasTime || !hasDate)) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Eksik Bilgi");
                alert.setHeaderText(null);
                alert.setContentText("Tekrarlayan görevler için tarih ve saat bilgisi zorunludur.");
                alert.showAndWait();
                return;
            }

            saved = true;
            close();
        });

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

        grid.add(new Label("Reminder Time:"), 0, 3);
        HBox timeBox = new HBox(5, hourBox, new Label(":"), minuteBox);
        grid.add(timeBox, 1, 3);

        grid.add(new Label("Repeat Interval:"), 0, 4);
        grid.add(repeatCombo, 1, 4);

        grid.add(new Label("Category:"), 0, 5);
        grid.add(categoryBox, 1, 5);

        grid.add(saveButton, 0, 6);
        grid.add(cancelButton, 1, 6);

        setScene(new Scene(grid));
        setTitle(task == null ? "Add Task" : "Edit Task");
    }

    public boolean isSaved() {
        return saved;
    }

    public String getTitleInput() {
        return titleField.getText();
    }

    public String getDescriptionInput() {
        return descriptionField.getText();
    }

    public LocalDateTime getReminderTime() {
        if (datePicker.getValue() == null) return null;

        Integer hour = hourBox.getValue();
        Integer minute = minuteBox.getValue();

        boolean repeat = getRepeatInterval() != null && !getRepeatInterval().equals("Yok");

        if (repeat && (hour == null || minute == null)) {
            throw new IllegalArgumentException("Tekrarlayan görevler için saat zorunludur.");
        }

        if (hour != null && minute != null) {
            return datePicker.getValue().atTime(LocalTime.of(hour, minute));
        }

        return datePicker.getValue().atStartOfDay();
    }

    public String getRepeatInterval() {
        return repeatCombo.getValue();
    }

    public String getCategory() {
        return categoryBox.getEditor().getText(); // editable alanı destekler
    }
}
