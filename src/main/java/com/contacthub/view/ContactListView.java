package com.contacthub.view;

import com.contacthub.model.Contact;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.function.Consumer;

public class ContactListView extends VBox {

    private static final String BG3 = "#1a1a3e";
    private static final String BG4 = "#222244";
    private static final String FG = "#e8e8ff";
    private static final String FG2 = "#8888aa";
    private static final String ACCENT = "#7c4dff";
    private static final String WARNING = "#ffab40";

    public ContactListView(Contact contact, boolean selected,
                            Consumer<Contact> onSelect, Consumer<Contact> onToggleFavorite) {
        setPadding(new Insets(10, 14, 10, 14));
        setSpacing(2);
        setCursor(javafx.scene.Cursor.HAND);
        setStyle("-fx-background-color: " + (selected ? BG4 : BG3) + "; -fx-background-radius: 8;");

        HBox topRow = new HBox(10);
        topRow.setAlignment(Pos.CENTER_LEFT);

        StackPane avatar = createAvatar(contact);

        VBox info = new VBox(2);
        Label nameLabel = new Label(contact.getName());
        nameLabel.setTextFill(Color.web(FG));
        nameLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));

        Label phoneLabel = new Label(contact.getPhone() != null ? contact.getPhone() : "");
        phoneLabel.setTextFill(Color.web(FG2));
        phoneLabel.setFont(Font.font("Segoe UI", 11));

        info.getChildren().addAll(nameLabel, phoneLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label favIcon = new Label(contact.isFavorite() ? "★" : "☆");
        favIcon.setTextFill(Color.web(contact.isFavorite() ? WARNING : FG2));
        favIcon.setFont(Font.font(16));
        favIcon.setCursor(javafx.scene.Cursor.HAND);
        favIcon.setOnMouseClicked(e -> {
            e.consume();
            onToggleFavorite.accept(contact);
        });

        topRow.getChildren().addAll(avatar, info, spacer, favIcon);

        if (!contact.getTags().isEmpty()) {
            HBox tagsRow = new HBox(4);
            tagsRow.setPadding(new Insets(4, 0, 0, 48));
            for (String tag : contact.getTags()) {
                Label tagLabel = new Label(tag);
                tagLabel.setStyle(
                        "-fx-background-color: " + BG4 + ";" +
                        "-fx-text-fill: " + ACCENT + ";" +
                        "-fx-font-size: 10px;" +
                        "-fx-padding: 2 8 2 8;" +
                        "-fx-background-radius: 10;"
                );
                tagsRow.getChildren().add(tagLabel);
            }
            getChildren().addAll(topRow, tagsRow);
        } else {
            getChildren().add(topRow);
        }

        setOnMouseClicked(e -> onSelect.accept(contact));
    }

    private StackPane createAvatar(Contact contact) {
        Circle circle = new Circle(18);
        circle.setFill(Color.web(ACCENT));

        Label initial = new Label(contact.getInitial());
        initial.setTextFill(Color.WHITE);
        initial.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));

        StackPane stack = new StackPane(circle, initial);
        return stack;
    }
}