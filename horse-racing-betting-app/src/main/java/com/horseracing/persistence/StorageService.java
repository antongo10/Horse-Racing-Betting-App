package com.horseracing.persistence;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.horseracing.domain.Bet;
import com.horseracing.domain.User;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class StorageService {
    private final File dataDir;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public StorageService(File baseDir) {
        this.dataDir = new File(baseDir, "data");
        if (!dataDir.exists()) {
            //noinspection ResultOfMethodCallIgnored
            dataDir.mkdirs();
        }
    }

    public User loadUserOrDefault(String name) {
        File f = new File(dataDir, "user.json");
        if (!f.exists()) {
            return new User(name, new BigDecimal("100.00"));
        }
        try (FileReader r = new FileReader(f)) {
            return gson.fromJson(r, User.class);
        } catch (IOException e) {
            return new User(name, new BigDecimal("100.00"));
        }
    }

    public void saveUser(User user) {
        File f = new File(dataDir, "user.json");
        try (FileWriter w = new FileWriter(f)) {
            gson.toJson(user, w);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public List<Bet> loadBets() {
        File f = new File(dataDir, "bets.json");
        if (!f.exists()) return new ArrayList<>();
        try (FileReader r = new FileReader(f)) {
            Bet[] arr = gson.fromJson(r, Bet[].class);
            List<Bet> list = new ArrayList<>();
            if (arr != null) {
                for (Bet b : arr) list.add(b);
            }
            return list;
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    public void saveBets(List<Bet> bets) {
        File f = new File(dataDir, "bets.json");
        try (FileWriter w = new FileWriter(f)) {
            gson.toJson(bets, w);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}