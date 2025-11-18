package com.example.mathgame;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class SaveManager {
    private static final Path SAVE_FILE = Paths.get(System.getProperty("user.home"), ".mathgame_save.json");

    public static class Progress {
        public int levelIndex;
        public int score;
        public int lives;
    }

    public static void saveProgress(int levelIndex, int score, int lives) {
        try {
            String json = String.format("{\"levelIndex\":%d,\"score\":%d,\"lives\":%d}", levelIndex, score, lives);
            Files.write(SAVE_FILE, json.getBytes());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static Progress loadProgress() {
        try {
            if (!Files.exists(SAVE_FILE)) return null;
            String content = new String(Files.readAllBytes(SAVE_FILE));
            Progress p = new Progress();
            content = content.replaceAll("[{}\"]", "");
            String[] parts = content.split(",");
            for (String part : parts) {
                String[] kv = part.split(":");
                if (kv[0].trim().equals("levelIndex")) p.levelIndex = Integer.parseInt(kv[1].trim());
                if (kv[0].trim().equals("score")) p.score = Integer.parseInt(kv[1].trim());
                if (kv[0].trim().equals("lives")) p.lives = Integer.parseInt(kv[1].trim());
            }
            return p;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
