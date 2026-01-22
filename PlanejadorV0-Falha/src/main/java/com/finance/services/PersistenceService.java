package com.finance.services;

import com.finance.models.Transaction;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;

public class PersistenceService {

    private static final String FILE = "data/data.json";
    private final Gson gson = new Gson();

    public void save(List<Transaction> list) {
        try (FileWriter fw = new FileWriter(FILE)) {
            gson.toJson(list, fw);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public List<Transaction> load() {
        try (FileReader fr = new FileReader(FILE)) {
            Type listType = new TypeToken<List<Transaction>>(){}.getType();
            return gson.fromJson(fr, listType);
        } catch (IOException e) {
            return new java.util.ArrayList<>();
        }
    }
}
