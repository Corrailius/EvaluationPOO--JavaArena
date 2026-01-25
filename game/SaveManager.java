package game;

import java.io.*;

import player.Trainer;

/** Saves/loads trainer to save.json. Format: name,money,health,seen,captured. Inventory not saved. */
public class SaveManager {

    private static final String SAVE_FILE = "save.json";

    /** Writes name, money, health, and bestiary sets (seen|..., captured|...). */
    public static void savePlayer(Trainer trainer) throws IOException {
        Bestiary b = trainer.getBestiary();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(SAVE_FILE))) {
            writer.write(trainer.getName() + ","
                    + trainer.getMoney() + ","
                    + trainer.getHealth() + ","
                    + b.serializeSet(b.getSeen()) + ","
                    + b.serializeSet(b.getCaptured()));
            writer.newLine();
        }
        System.out.println("Saved to: " + new File(SAVE_FILE).getAbsolutePath());
    }

    /** Reads save file; returns Trainer or null. */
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
            String[] parts = line.split(",", 5);
            if (parts.length < 3) {
                throw new IOException("Corrupted save file: " + line);
            }

            String name = parts[0];
            int money = Integer.parseInt(parts[1]);
            int health = Integer.parseInt(parts[2]);
            String seenStr = parts.length >= 4 ? parts[3] : "";
            String capturedStr = parts.length >= 5 ? parts[4] : "";

            Bestiary bestiary = Bestiary.from(seenStr, capturedStr);
            return new Trainer(name, money, health, bestiary);
        } catch (NumberFormatException e) {
            throw new IOException("Invalid number in save file.", e);
        }
    }
}