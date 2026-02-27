package com.example.issuetracker.repository;

import com.example.issuetracker.model.Ticket;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class TicketStorage {

    private static final Path FILE_PATH = Paths.get("data", "tickets.txt");
    private static final String SEP = "|";

    private TicketStorage() {}

    // recall method would be easir
    public static List<Ticket> loadTickets() {
        ensureDataFolder();

        if (!Files.exists(FILE_PATH)) {
            return new ArrayList<>();
        }

        try {
            List<String> lines = Files.readAllLines(FILE_PATH, StandardCharsets.UTF_8);
            List<Ticket> result = new ArrayList<>();

            for (String line : lines) {
                if (line == null || line.isBlank()) continue;

                String[] parts = splitPreserveAll(line);
                if (parts.length != 7) continue;

                int id = Integer.parseInt(unescape(parts[0]));
                String type = unescape(parts[1]);
                String title = unescape(parts[2]);
                String description = unescape(parts[3]);
                String priority = unescape(parts[4]);
                String status = unescape(parts[5]);
                LocalDate created = LocalDate.parse(unescape(parts[6]));

                result.add(new Ticket(id, type, title, description, priority, status, created));
            }

            return result;

        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // need to save all tickets
    public static void saveTickets(List<Ticket> tickets) {
        ensureDataFolder();

        List<String> lines = new ArrayList<>();
        for (Ticket t : tickets) {
            String line =
                    escape(String.valueOf(t.getId())) + SEP +
                            escape(t.getType()) + SEP +
                            escape(t.getTitle()) + SEP +
                            escape(t.getDescription()) + SEP +
                            escape(t.getPriority()) + SEP +
                            escape(t.getStatus()) + SEP +
                            escape(String.valueOf(t.getCreated()));

            lines.add(line);
        }

        try {
            Files.write(FILE_PATH, lines, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void ensureDataFolder() {
        try {
            Files.createDirectories(FILE_PATH.getParent());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace(SEP, "\\" + SEP);
    }

    private static String unescape(String s) {
        if (s == null) return "";
        return s.replace("\\" + SEP, SEP)
                .replace("\\r", "\r")
                .replace("\\n", "\n")
                .replace("\\\\", "\\");
    }

    private static String[] splitPreserveAll(String line) {
        List<String> parts = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean escaping = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (escaping) {
                cur.append('\\').append(c);
                escaping = false;
                continue;
            }

            if (c == '\\') {
                escaping = true;
                continue;
            }

            if (c == '|') {
                parts.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(c);
            }
        }

        parts.add(cur.toString());
        return parts.toArray(new String[0]);
    }
}
