import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class Main extends Application {
    private final TaskDatabase db = new TaskDatabase();
    private final ObservableList<Task> taskList = FXCollections.observableArrayList();
    private final ReminderChecker reminderChecker = new ReminderChecker();
    private ListView<Task> listView;
    private ComboBox<String> filterBox;
    private TextField searchField;
    private static ComboBox<String> categoryFilterBox;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("To-Do List");
        String basePath = System.getProperty("user.dir") + "/icons/";
        primaryStage.getIcons().add(new Image("file:" + basePath + "app.png"));

        // Menü bar
        MenuBar menuBar = new MenuBar();
        Menu fileMenu = new Menu("File");
        MenuItem exitItem = new MenuItem("Exit");
        exitItem.setOnAction(e -> primaryStage.close());
        fileMenu.getItems().add(exitItem);

        Menu helpMenu = new Menu("Help");
        MenuItem aboutItem = new MenuItem("About");
        aboutItem.setOnAction(e -> showAlert("About", "To-Do List App\nVersion 1.0"));
        helpMenu.getItems().add(aboutItem);
        menuBar.getMenus().addAll(fileMenu, helpMenu);

        // Filtre kutuları
        filterBox = new ComboBox<>();
        filterBox.getItems().addAll("Tüm Görevler", "Tamamlananlar", "Tamamlanmamışlar");
        filterBox.setValue("Tüm Görevler");
        filterBox.setOnAction(e -> updateTaskList());

        categoryFilterBox = new ComboBox<>();
        categoryFilterBox.getItems().addAll("Tüm Kategoriler", "İş", "Kişisel", "Alışveriş", "Okul", "Diğer","Özel");
        categoryFilterBox.setValue("Tüm Kategoriler");
        categoryFilterBox.setEditable(false);
        categoryFilterBox.setOnAction(e -> {
            String selected = categoryFilterBox.getValue();
            // Eğer kullanıcı "Özel" seçtiyse editable yap
            categoryFilterBox.setEditable("Özel".equals(selected));
            updateTaskList();
        });

        searchField = new TextField();
        searchField.setPromptText("Ara...");
        searchField.textProperty().addListener((obs, oldVal, newVal) -> updateTaskList());

        // Liste görünümü
        listView = new ListView<>(taskList);
        listView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Task item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String text = item.getDescription();
                    if (item.isCompleted()) text += " ✔";

                    if (item.getCategory() != null && !"Diğer".equals(item.getCategory()))
                        text += " [" + item.getCategory() + "]";

                    if (item.getReminderTime() != null) {
                        LocalDateTime reminder = item.getReminderTime();
                        boolean isMidnight = reminder.toLocalTime().equals(LocalTime.MIDNIGHT);

                        if (isMidnight) {
                            text += " 📅 " + reminder.toLocalDate();
                        } else if (reminder.toLocalDate().equals(LocalDateTime.now().toLocalDate())) {
                            text += " ⏰ " + reminder.toLocalTime().withSecond(0).withNano(0);
                        } else {
                            text += " 📅 " + reminder.toLocalDate();
                            text += " ⏰ " + reminder.toLocalTime().withSecond(0).withNano(0);
                        }
                    }

                    if (item.getRepeatInterval() != null && !"Yok".equals(item.getRepeatInterval()))
                        text += " 🔁 " + item.getRepeatInterval();

                    setText(text);
                }
            }
        });

        // Girdi alanları
        TextField input = new TextField();
        input.setPromptText("Yeni görev girin...");

        DatePicker datePicker = new DatePicker();
        datePicker.setPromptText("Tarih");

        ComboBox<Integer> hourBox = new ComboBox<>();
        ComboBox<Integer> minuteBox = new ComboBox<>();
        for (int i = 0; i < 24; i++) hourBox.getItems().add(i);
        for (int i = 0; i < 60; i++) minuteBox.getItems().add(i);
        hourBox.setPromptText("Saat");
        minuteBox.setPromptText("Dakika");

        ComboBox<String> recurrenceBox = new ComboBox<>();
        recurrenceBox.getItems().addAll("Yok", "Günlük", "Haftalık", "Aylık");
        recurrenceBox.setValue("Yok");

        ComboBox<String> categoryBox = new ComboBox<>();
        categoryBox.getItems().addAll("İş", "Kişisel", "Alışveriş", "Okul", "Diğer");
        categoryBox.setValue("Diğer");
        categoryBox.setEditable(true);
        categoryBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            categoryBox.setEditable("Diğer".equals(newVal));
            if (!"Diğer".equals(newVal)) {
                categoryBox.getEditor().setText(newVal);
            }
        });
        categoryBox.getEditor().setOnKeyTyped(event -> {
            if (!"Diğer".equals(categoryBox.getValue())) {
                event.consume();
            }
        });

        // Butonlar
        Button addBtn = new Button("Ekle", new ImageView(new Image("file:" + basePath + "add.png", 16, 16, true, true)));
        Button deleteBtn = new Button("Sil", new ImageView(new Image("file:" + basePath + "delete.png", 16, 16, true, true)));
        Button toggleBtn = new Button("Toggle", new ImageView(new Image("file:" + basePath + "toggle.png", 16, 16, true, true)));
        Button editBtn = new Button("Düzenle", new ImageView(new Image("file:" + basePath + "edit.png", 16, 16, true, true)));

        // Buton işlevleri
        addBtn.setOnAction(e -> {
            String desc = input.getText().trim();
            String recurrence = recurrenceBox.getValue();
            String category = categoryBox.getValue();

            if (!desc.isEmpty()) {
                LocalDateTime reminder = null;
                boolean isRecurring = recurrence != null && !"Yok".equals(recurrence);

                Integer hour = hourBox.getValue();
                Integer minute = minuteBox.getValue();
                boolean hasHour = hour != null && minute != null;
                boolean hasDate = datePicker.getValue() != null;

                if (isRecurring && (!hasHour || !hasDate)) {
                    showAlert("Eksik Bilgi", "Tekrarlayan görevler için tarih ve saat bilgisi zorunludur.");
                    return;
                }

                if (hasDate && hasHour) {
                    reminder = datePicker.getValue().atTime(hour, minute);
                } else if (hasDate) {
                    reminder = datePicker.getValue().atStartOfDay();
                } else if (hasHour) {
                    reminder = LocalDateTime.now().with(LocalTime.of(hour, minute));
                }

                String title = desc;
                db.insertTask(title, desc, reminder, recurrence, category);
                input.clear();
                datePicker.setValue(null);
                hourBox.setValue(null);
                minuteBox.setValue(null);
                recurrenceBox.setValue("Yok");
                updateTaskList();
            }
        });

        deleteBtn.setOnAction(e -> {
            Task selected = listView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                db.deleteTask(selected.getId());
                updateTaskList();
            }
        });

        toggleBtn.setOnAction(e -> {
            Task selected = listView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                db.updateTaskStatus(selected.getId(), !selected.isCompleted());
                updateTaskList();
            }
        });

        editBtn.setOnAction(e -> {
            Task selectedTask = listView.getSelectionModel().getSelectedItem();
            if (selectedTask != null) {
                openEditDialog(selectedTask);
            } else {
                showAlert("Seçim Yok", "Lütfen düzenlemek için bir görev seçin.");
            }
        });

        // Düzen - Arayüz birleşimi
        HBox reminderControls = new HBox(10, datePicker, hourBox, minuteBox, recurrenceBox, categoryBox);
        HBox inputRow = new HBox(10, input, addBtn);
        HBox buttons = new HBox(10, deleteBtn, toggleBtn, editBtn);
        VBox controlBox = new VBox(10, reminderControls, inputRow, buttons);

        VBox root = new VBox(10, menuBar, filterBox, categoryFilterBox, searchField, listView, controlBox);
        root.setPadding(new Insets(10));

        Scene scene = new Scene(root, 520, 600);
        scene.getStylesheets().add("file:styles.css");
        primaryStage.setScene(scene);
        primaryStage.show();

        reminderChecker.start();
        updateTaskList();
    }

    private void updateTaskList() {
        String filter = filterBox.getValue();
        String search = searchField.getText();
        List<Task> filtered = db.getFilteredTasks(filter, search);
        taskList.setAll(filtered);
        listView.getSelectionModel().clearSelection();
    }

    private void openEditDialog(Task task) {
        TaskDialog dialog = new TaskDialog(task);
        dialog.showAndWait();

        if (dialog.isSaved()) {
            String title = dialog.getTitleInput();
            String description = dialog.getDescriptionInput();
            LocalDateTime reminder;
            try {
                reminder = dialog.getReminderTime();
            } catch (IllegalArgumentException ex) {
                showAlert("Eksik Bilgi", ex.getMessage());
                return;
            }
            String repeat = dialog.getRepeatInterval();
            String category = dialog.getCategory();

            db.updateTask(task.getId(), title, description, reminder, repeat, category);
            updateTaskList();
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

   public static String getCategoryFilter() {
    if (categoryFilterBox == null) return null;

    String selected = categoryFilterBox.getValue();
    if ("Özel".equals(selected)) {
        return categoryFilterBox.getEditor().getText(); // kullanıcının yazdığı metni al
        }
        return selected;
    }
}
