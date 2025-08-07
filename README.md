# TO-DO List Application (JavaFX)

A simple desktop to-do list app built with Java and JavaFX.

## 🔧 Requirements
- Java JDK **22+**
- JavaFX SDK **24.0.1**
- IDE: Visual Studio Code (recommended) or IntelliJ IDEA

## 🚀 Features
- Add, delete and edit tasks
- Support for recurring tasks
- Simple and clean UI

## 💡 Notes
If you're getting errors like `major version 66 is newer than 65`, make sure your installed Java JDK is version **22 or newer**, as this project uses **JavaFX 24.0.1**, which requires that.

## 📦 How to Run
```bash
# Compile and run with correct module path
java --module-path "path/to/javafx-sdk-24.0.1/lib" --add-modules javafx.controls,javafx.fxml -jar yourapp.jar
