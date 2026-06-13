package com.contacthub.view;

import com.contacthub.model.Contact;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.Arrays;
import java.util.function.Consumer;

public class ContactFormDialog {

    private static final String BG = "#0d0d1a";
    private static final String BG2 = "#12122a";
    private static final String BG3 = "#1a1a3e";
    private static final String FG = "#e8e8ff";
    private static final String FG2 = "#8888aa";
    private static final String ACCENT = "#7c4dff";
    private static final String ACCENT2 = "#651fff";

    public static void show(Stage owner, Contact existing, Consumer<Contact> onSave) {
        boolean editing = existing != null;

        Stage stage = new Stage();
        stage.initOwner(owner);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle(editing ? "Editar contacto" : "Nuevo contacto");
        stage.setMinWidth(420);
        stage.setMinHeight(560);

        VBox root = new VBox(12);
        root.setPadding(new Insets(24));
        root.setStyle("-fx-background-color: " + BG + ";");

        Label title = new Label(editing ? "Editar contacto" : "Nuevo contacto");
        title.setTextFill(Color.web(FG));
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));

        TextField nameField = createField("Nombre", editing ? existing.getName() : "");
        TextField phoneField = createField("Teléfono", editing ? existing.getPhone() : "");
        TextField emailField = createField("Email", editing ? existing.getEmail() : "");
        TextField addressField = createField("Dirección", editing ? existing.getAddress() : "");

        TextArea notesArea = new TextArea(editing ? existing.getNotes() : "");
        notesArea.setPromptText("Notas");
        notesArea.setPrefRowCount(3);
        notesArea.setWrapText(true);
        notesArea.setStyle(
                "-fx-control-inner-background: " + BG3 + ";" +
                        "-fx-text-fill: " + FG + ";" +
                        "-fx-prompt-text-fill: " + FG2 + ";" +
                        "-fx-background-color: " + BG3 + ";" +
                        "-fx-background-radius: 6;" +
                        "-fx-font-size: 13px;"
        );

        TextField tagsField = createField("Etiquetas (separadas por coma)",
                editing ? String.join(", ", existing.getTags()) : "");

        CheckBox favoriteCheck = new CheckBox("Marcar como favorito");
        favoriteCheck.setTextFill(Color.web(FG));
        favoriteCheck.setSelected(editing && existing.isFavorite());

        Button saveBtn = new Button("Guardar");
        saveBtn.setMaxWidth(Double.MAX_VALUE);
        saveBtn.setStyle(
                "-fx-background-color: " + ACCENT + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 10;" +
                "-fx-background-radius: 6;" +
                "-fx-cursor: hand;"
        );

        Label errorLabel = new Label();
        errorLabel.setTextFill(Color.web("#ff5252"));
        errorLabel.setFont(Font.font("Segoe UI", 11));
        errorLabel.setVisible(false);

        saveBtn.setOnAction(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                errorLabel.setText("⚠ El nombre no puede estar vacío");
                errorLabel.setVisible(true);
                return;
            }

            Contact contact = editing ? existing : new Contact();
            contact.setName(name);
            contact.setPhone(phoneField.getText().trim());
            contact.setEmail(emailField.getText().trim());
            contact.setAddress(addressField.getText().trim());
            contact.setNotes(notesArea.getText().trim());
            contact.setFavorite(favoriteCheck.isSelected());

            String tagsText = tagsField.getText().trim();
            if (tagsText.isEmpty()) {
                contact.setTags(new java.util.ArrayList<>());
            } else {
                contact.setTags(Arrays.stream(tagsText.split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .collect(java.util.stream.Collectors.toList()));
            }

            onSave.accept(contact);
            stage.close();
        });

        root.getChildren().addAll(
                title, nameField, phoneField, emailField, addressField,
                notesArea, tagsField, favoriteCheck, errorLabel, saveBtn
        );

        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: " + BG + "; -fx-background-color: " + BG + ";");

        Scene scene = new Scene(scrollPane);
        stage.setScene(scene);
        stage.showAndWait();
    }

    private static TextField createField(String prompt, String value) {
        TextField field = new TextField(value);
        field.setPromptText(prompt);
        styleControl(field);
        return field;
    }

    private static void styleControl(javafx.scene.control.Control control) {
        control.setStyle(
                "-fx-background-color: " + BG3 + ";" +
                "-fx-text-fill: " + FG + ";" +
                "-fx-prompt-text-fill: " + FG2 + ";" +
                "-fx-background-radius: 6;" +
                "-fx-padding: 8;" +
                "-fx-font-size: 13px;"
        );
    }
}