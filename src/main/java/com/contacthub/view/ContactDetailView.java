package com.contacthub.view;

import com.contacthub.model.Contact;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.function.Consumer;

public class ContactDetailView extends VBox {

    private static final String BG = "#0d0d1a";
    private static final String BG2 = "#12122a";
    private static final String BG3 = "#1a1a3e";
    private static final String BG4 = "#222244";
    private static final String FG = "#e8e8ff";
    private static final String FG2 = "#8888aa";
    private static final String ACCENT = "#7c4dff";
    private static final String ACCENT2 = "#651fff";
    private static final String ERROR = "#ff5252";

    public ContactDetailView(Contact contact, Consumer<Contact> onEdit,
                              Consumer<Contact> onDelete, Consumer<Contact> onToggleFavorite) {
        setPadding(new Insets(30));
        setSpacing(16);
        setStyle("-fx-background-color: " + BG + ";");

        if (contact == null) {
            VBox emptyState = new VBox(10);
            emptyState.setAlignment(Pos.CENTER);
            emptyState.setStyle("-fx-background-color: " + BG + ";");
            Label icon = new Label("📇");
            icon.setFont(Font.font(48));
            Label text = new Label("Selecciona un contacto para ver sus detalles");
            text.setTextFill(Color.web(FG2));
            text.setFont(Font.font("Segoe UI", 13));
            emptyState.getChildren().addAll(icon, text);
            VBox.setVgrow(emptyState, Priority.ALWAYS);
            getChildren().add(emptyState);
            return;
        }

        HBox header = new HBox(16);
        header.setAlignment(Pos.CENTER_LEFT);

        Circle avatarCircle = new Circle(40);
        avatarCircle.setFill(Color.web(ACCENT));
        Label avatarInitial = new Label(contact.getInitial());
        avatarInitial.setTextFill(Color.WHITE);
        avatarInitial.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        StackPane avatar = new StackPane(avatarCircle, avatarInitial);

        VBox titleBox = new VBox(4);
        Label nameLabel = new Label(contact.getName());
        nameLabel.setTextFill(Color.web(FG));
        nameLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));

        Label favLabel = new Label(contact.isFavorite() ? "★ Favorito" : "☆ Marcar como favorito");
        favLabel.setTextFill(Color.web(contact.isFavorite() ? "#ffab40" : FG2));
        favLabel.setFont(Font.font("Segoe UI", 11));
        favLabel.setCursor(javafx.scene.Cursor.HAND);
        favLabel.setOnMouseClicked(e -> onToggleFavorite.accept(contact));

        titleBox.getChildren().addAll(nameLabel, favLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button editBtn = createActionButton("✏️ Editar", ACCENT, ACCENT2);
        editBtn.setOnAction(e -> onEdit.accept(contact));

        Button deleteBtn = createActionButton("🗑 Eliminar", BG3, ERROR);
        deleteBtn.setTextFill(Color.web(ERROR));
        deleteBtn.setOnAction(e -> onDelete.accept(contact));

        HBox actions = new HBox(8, editBtn, deleteBtn);

        header.getChildren().addAll(avatar, titleBox, spacer, actions);

        Separator separator = new Separator();
        separator.setStyle("-fx-background-color: " + BG3 + ";");

        VBox fields = new VBox(14);
        fields.getChildren().addAll(
                createField("📞 Teléfono", contact.getPhone()),
                createField("✉️ Email", contact.getEmail()),
                createField("📍 Dirección", contact.getAddress()),
                createField("📝 Notas", contact.getNotes())
        );

        if (!contact.getTags().isEmpty()) {
            VBox tagsField = new VBox(8);
            Label tagsTitle = new Label("🏷️ Etiquetas");
            tagsTitle.setTextFill(Color.web(FG2));
            tagsTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));

            FlowPane tagsPane = new FlowPane(8, 8);
            for (String tag : contact.getTags()) {
                Label tagLabel = new Label(tag);
                tagLabel.setStyle(
                        "-fx-background-color: " + BG3 + ";" +
                        "-fx-text-fill: " + ACCENT + ";" +
                        "-fx-font-size: 12px;" +
                        "-fx-padding: 4 12 4 12;" +
                        "-fx-background-radius: 12;"
                );
                tagsPane.getChildren().add(tagLabel);
            }
            tagsField.getChildren().addAll(tagsTitle, tagsPane);
            fields.getChildren().add(tagsField);
        }

        getChildren().addAll(header, separator, fields);
    }

    private Button createActionButton(String text, String bg, String hoverColor) {
        Button btn = new Button(text);
        btn.setStyle(
                "-fx-background-color: " + bg + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 8 16 8 16;" +
                "-fx-background-radius: 6;" +
                "-fx-cursor: hand;"
        );
        return btn;
    }

    private VBox createField(String label, String value) {
        VBox box = new VBox(4);
        Label titleLabel = new Label(label);
        titleLabel.setTextFill(Color.web(FG2));
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));

        Label valueLabel = new Label(value != null && !value.isEmpty() ? value : "—");
        valueLabel.setTextFill(Color.web(FG));
        valueLabel.setFont(Font.font("Segoe UI", 13));
        valueLabel.setWrapText(true);

        box.getChildren().addAll(titleLabel, valueLabel);
        return box;
    }
}