package com.contacthub.util;

import com.contacthub.model.Contact;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class ContactStorage {

    private static final Path STORAGE_DIR = Paths.get(System.getProperty("user.home"), ".contacthub");
    private static final Path STORAGE_FILE = STORAGE_DIR.resolve("contacts.json");
    private static final ObjectMapper mapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    public static List<Contact> loadContacts() {
        try {
            if (!Files.exists(STORAGE_FILE)) {
                return new ArrayList<>();
            }
            Contact[] contacts = mapper.readValue(STORAGE_FILE.toFile(), Contact[].class);
            List<Contact> list = new ArrayList<>();
            for (Contact c : contacts) {
                list.add(c);
            }
            return list;
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    public static void saveContacts(List<Contact> contacts) {
        try {
            if (!Files.exists(STORAGE_DIR)) {
                Files.createDirectories(STORAGE_DIR);
            }
            mapper.writeValue(STORAGE_FILE.toFile(), contacts);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void exportToCSV(List<Contact> contacts, File file) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("Nombre,Telefono,Email,Direccion,Notas,Etiquetas,Favorito\n");
        for (Contact c : contacts) {
            sb.append(escapeCSV(c.getName())).append(",");
            sb.append(escapeCSV(c.getPhone())).append(",");
            sb.append(escapeCSV(c.getEmail())).append(",");
            sb.append(escapeCSV(c.getAddress())).append(",");
            sb.append(escapeCSV(c.getNotes())).append(",");
            sb.append(escapeCSV(String.join(";", c.getTags()))).append(",");
            sb.append(c.isFavorite() ? "Si" : "No").append("\n");
        }
        Files.writeString(file.toPath(), sb.toString());
    }

    private static String escapeCSV(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}