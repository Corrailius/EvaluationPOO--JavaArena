package game;

import java.io.*;
import java.util.ArrayList;
import player.Minimon;
import player.Trainer;

/** Saves/loads trainer to save.json. Format: name,money,health,team (team = name:lv:hp|...). Inventory not saved. */
public class SaveManager {

    private static final String SAVE_FILE = "save.json";

    /** Writes name, money, health, and team (each Minimon as name:level:health, |-separated). */
    public static void savePlayer(Trainer trainer) throws IOException {
        StringBuilder teamStr = new StringBuilder();
        for (Minimon m : trainer.getTeam()) {
            if (teamStr.length() > 0) teamStr.append("|");
            teamStr.append(m.getName()).append(":").append(m.getLevel()).append(":").append(m.getHealth());
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(SAVE_FILE))) {
            writer.write(trainer.getName() + ","
                    + trainer.getMoney() + ","
                    + trainer.getHealth() + ","
                    + teamStr.toString());
            writer.newLine();
        }
        System.out.println("Saved to: " + new File(SAVE_FILE).getAbsolutePath());
    }

    /** Reads save file; returns Trainer or null. Team parsed from name:level:health entries. */
    public static Trainer loadPlayer() throws IOException {
        File file = new File(SAVE_FILE);
        if (!file.exists()) {
            System.out.println("No save file found.");
            return null;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();
            if (line == null || line.isEmpty()) {
                return null;
            }
            String[] parts = line.split(",", 4);
            if (parts.length < 4) {
                throw new IOException("Corrupted save file: " + line);
            }

            String name = parts[0];
            int money = Integer.parseInt(parts[1]);
            int health = Integer.parseInt(parts[2]);
            String teamData = parts[3];

            ArrayList<Minimon> team = new ArrayList<>();
            if (teamData != null && !teamData.isEmpty()) {
                for (String entry : teamData.split("\\|")) {
                    String[] f = entry.split(":", 3);
                    if (f.length >= 3) {
                        try {
                            team.add(new Minimon(f[0], Integer.parseInt(f[1]), Integer.parseInt(f[2])));
                        } catch (NumberFormatException e) {
                            // skip malformed entry
                        }
                    }
                }
            }

            return new Trainer(name, money, health, team);
        } catch (NumberFormatException e) {
            throw new IOException("Invalid number in save file.", e);
        }
    }
}