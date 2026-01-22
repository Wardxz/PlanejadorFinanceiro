package com.finance.services;

import com.finance.models.Transaction;
import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;

import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;

public class CsvService {

    public void exportCsv(List<Transaction> data, String path) {
        try (CSVWriter writer = new CSVWriter(new FileWriter(path))) {
            writer.writeNext(new String[]{"date", "category", "value", "income"});

            for (Transaction t : data) {
                writer.writeNext(new String[]{
                        t.getDate(),
                        t.getCategory(),
                        String.valueOf(t.getValue()),
                        String.valueOf(t.isIncome())
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<Transaction> importCsv(String path) {
        List<Transaction> list = new ArrayList<>();

        try (CSVReader reader = new CSVReader(new FileReader(path))) {
            String[] line;
            boolean first = true;
            while ((line = reader.readNext()) != null) {
                if (first) {
                    first = false;
                    continue;
                }
                list.add(new Transaction(
                        line[0],
                        line[1],
                        Double.parseDouble(line[2]),
                        Boolean.parseBoolean(line[3])
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}
