package com.contacthub.controller;

import com.contacthub.model.Contact;
import com.contacthub.util.ContactStorage;
import com.contacthub.view.ContactDetailView;
import com.contacthub.view.ContactFormDialog;
import com.contacthub.view.ContactListView;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class MainController {

    private static final String BG = "#0d0d1a";
    private static final String BG2 = "#12122a";
    private static final String BG3 = "#1a1a3e";
    private static final String BG4 = "#222244";
    private static final String FG = "#e8e8ff";
    private static final String FG2 = "#8888aa";
    private static final String ACCENT = "#7c4dff";
    private static final String ACCENT2 = "#651fff";
    private static final String GREEN = "#00e676";

    private final Stage stage;
    private List<Contact> contacts;
    private Contact selectedContact;
    private String searchQuery = "";
    private boolean showOnlyFavorites = false;
    private String selectedTag = null;

    private BorderPane root;
    private VBox listContainer;
    private ScrollPane listScroll;
    private BorderPane detailContainer;
    private Label countLabel;
    private FlowPane tagsFilterPane;

    public MainController(Stage stage) {
        this.stage = stage;
        this.contacts = ContactStorage.loadContacts();
    }

    public BorderPane getRoot() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: " + BG + ";");

        root.setTop(buildHeader());
        root.setLeft(buildSidebar());
        detailContainer = new BorderPane();
        detailContainer.setStyle("-fx-background-color: " + BG + ";");
        root.setCenter(detailContainer);

        refreshAll();
        return root;
    }

    private VBox buildHeader() {
        VBox header = new VBox();
        header.setStyle("-fx-background-color: " + BG3 + ";");

        HBox topRow = new HBox(12);
        topRow.setAlignment(Pos.CENTER_LEFT);
        topRow.setPadding(new Insets(16, 20, 16, 20));

        Label title = new Label("📇 ContactHub");
        title.setTextFill(Color.web(FG));
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));

        Label subtitle = new Label("  —  Contact Book");
        subtitle.setTextFill(Color.web(FG2));
        subtitle.setFont(Font.font("Segoe UI", 13));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button exportBtn = new Button("📤 Exportar CSV");
        exportBtn.setStyle(getButtonStyle(BG4, FG));
        exportBtn.setOnAction(e -> exportCSV());

        Button addBtn = new Button("+ Nuevo contacto");
        addBtn.setStyle(getButtonStyle(ACCENT, "white"));
        addBtn.setOnAction(e -> openAddDialog());

        topRow.getChildren().addAll(title, subtitle, spacer, exportBtn, addBtn);
        header.getChildren().add(topRow);

        return header;
    }

    private VBox buildSidebar() {
        VBox sidebar = new VBox();
        sidebar.setPrefWidth(320);
        sidebar.setStyle("-fx-background-color: " + BG2 + ";");

        VBox topSection = new VBox(10);
        topSection.setPadding(new Insets(16));

        TextField searchField = new TextField();
        searchField.setPromptText("🔍 Buscar contacto...");
        searchField.setStyle(
                "-fx-background-color: " + BG3 + ";" +
                "-fx-text-fill: " + FG + ";" +
                "-fx-prompt-text-fill: " + FG2 + ";" +
                "-fx-background-radius: 6;" +
                "-fx-padding: 8;" +
                "-fx-font-size: 13px;"
        );
        searchField.textProperty().addListener((obs, old, val) -> {
            searchQuery = val.toLowerCase();
            refreshList();
        });

        ToggleButton favToggle = new ToggleButton("★ Solo favoritos");
        favToggle.setMaxWidth(Double.MAX_VALUE);
        favToggle.setStyle(getButtonStyle(BG3, FG2));
        favToggle.setOnAction(e -> {
            showOnlyFavorites = favToggle.isSelected();
            favToggle.setStyle(getButtonStyle(showOnlyFavorites ? ACCENT : BG3, showOnlyFavorites ? "white" : FG2));
            refreshList();
        });

        tagsFilterPane = new FlowPane(6, 6);

        countLabel = new Label();
        countLabel.setTextFill(Color.web(FG2));
        countLabel.setFont(Font.font("Segoe UI", 11));

        topSection.getChildren().addAll(searchField, favToggle, tagsFilterPane, countLabel);

        listContainer = new VBox(4);
        listContainer.setPadding(new Insets(0, 12, 12, 12));

        listScroll = new ScrollPane(listContainer);
        listScroll.setFitToWidth(true);
        listScroll.setStyle("-fx-background: " + BG2 + "; -fx-background-color: " + BG2 + ";");
        VBox.setVgrow(listScroll, Priority.ALWAYS);

        sidebar.getChildren().addAll(topSection, listScroll);
        return sidebar;
    }

    private void refreshAll() {
        refreshTagsFilter();
        refreshList();
        refreshDetail();
    }

    private void refreshTagsFilter() {
        tagsFilterPane.getChildren().clear();

        List<String> allTags = contacts.stream()
                .flatMap(c -> c.getTags().stream())
                .distinct()
                .sorted()
                .collect(Collectors.toList());

        for (String tag : allTags) {
            Label tagChip = new Label(tag);
            boolean isSelected = tag.equals(selectedTag);
            tagChip.setStyle(
                    "-fx-background-color: " + (isSelected ? ACCENT : BG3) + ";" +
                    "-fx-text-fill: " + (isSelected ? "white" : FG2) + ";" +
                    "-fx-font-size: 11px;" +
                    "-fx-padding: 4 10 4 10;" +
                    "-fx-background-radius: 10;" +
                    "-fx-cursor: hand;"
            );
            tagChip.setOnMouseClicked(e -> {
                selectedTag = isSelected ? null : tag;
                refreshAll();
            });
            tagsFilterPane.getChildren().add(tagChip);
        }
    }

    private void refreshList() {
        listContainer.getChildren().clear();

        List<Contact> filtered = contacts.stream()
                .filter(c -> !showOnlyFavorites || c.isFavorite())
                .filter(c -> selectedTag == null || c.getTags().contains(selectedTag))
                .filter(c -> searchQuery.isEmpty()
                        || (c.getName() != null && c.getName().toLowerCase().contains(searchQuery))
                        || (c.getPhone() != null && c.getPhone().toLowerCase().contains(searchQuery))
                        || (c.getEmail() != null && c.getEmail().toLowerCase().contains(searchQuery)))
                .sorted(Comparator.comparing(c -> c.getName() == null ? "" : c.getName().toLowerCase()))
                .collect(Collectors.toList());

        countLabel.setText(filtered.size() + " contactos");

        if (filtered.isEmpty()) {
            Label empty = new Label("No se encontraron contactos");
            empty.setTextFill(Color.web(FG2));
            empty.setFont(Font.font("Segoe UI", 12));
            empty.setPadding(new Insets(20, 0, 0, 0));
            listContainer.getChildren().add(empty);
            return;
        }

        for (Contact contact : filtered) {
            boolean selected = selectedContact != null && selectedContact.getId().equals(contact.getId());
            ContactListView item = new ContactListView(
                    contact, selected,
                    this::selectContact,
                    this::toggleFavorite
            );
            listContainer.getChildren().add(item);
        }
    }

    private void refreshDetail() {
        ContactDetailView detail = new ContactDetailView(
                selectedContact,
                this::openEditDialog,
                this::deleteContact,
                this::toggleFavorite
        );
        detailContainer.setCenter(detail);
    }

    private void selectContact(Contact contact) {
        selectedContact = contact;
        refreshList();
        refreshDetail();
    }

    private void toggleFavorite(Contact contact) {
        contact.setFavorite(!contact.isFavorite());
        ContactStorage.saveContacts(contacts);
        refreshList();
        if (selectedContact != null && selectedContact.getId().equals(contact.getId())) {
            refreshDetail();
        }
    }

    private void openAddDialog() {
        ContactFormDialog.show(stage, null, contact -> {
            contacts.add(contact);
            ContactStorage.saveContacts(contacts);
            selectedContact = contact;
            refreshAll();
        });
    }

    private void openEditDialog(Contact contact) {
        ContactFormDialog.show(stage, contact, updated -> {
            ContactStorage.saveContacts(contacts);
            refreshAll();
        });
    }

    private void deleteContact(Contact contact) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Eliminar contacto");
        alert.setHeaderText(null);
        alert.setContentText("¿Eliminar a " + contact.getName() + "?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                contacts.remove(contact);
                ContactStorage.saveContacts(contacts);
                if (selectedContact != null && selectedContact.getId().equals(contact.getId())) {
                    selectedContact = null;
                }
                refreshAll();
            }
        });
    }

    private void exportCSV() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Exportar contactos a CSV");
        fileChooser.setInitialFileName("contactos.csv");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", "*.csv"));

        File file = fileChooser.showSaveDialog(stage);
        if (file != null) {
            try {
                ContactStorage.exportToCSV(contacts, file);
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Éxito");
                alert.setHeaderText(null);
                alert.setContentText("Contactos exportados correctamente a:\n" + file.getAbsolutePath());
                alert.showAndWait();
            } catch (IOException e) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText(null);
                alert.setContentText("No se pudo exportar: " + e.getMessage());
                alert.showAndWait();
            }
        }
    }

    private String getButtonStyle(String bg, String fg) {
        return "-fx-background-color: " + bg + ";" +
               "-fx-text-fill: " + fg + ";" +
               "-fx-font-size: 12px;" +
               "-fx-font-weight: bold;" +
               "-fx-padding: 8 14 8 14;" +
               "-fx-background-radius: 6;" +
               "-fx-cursor: hand;";
    }
}