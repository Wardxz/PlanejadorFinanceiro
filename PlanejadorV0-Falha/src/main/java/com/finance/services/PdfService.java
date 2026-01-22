package com.finance.services;

import com.finance.models.Transaction;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

import java.util.List;

public class PdfService {

    public void generateSummary(List<Transaction> data, double totalIncome, double totalExpenses, String path) {
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage();
            doc.addPage(page);

            PDPageContentStream content = new PDPageContentStream(doc, page);
            content.setFont(PDType1Font.HELVETICA_BOLD, 18);
            content.beginText();
            content.newLineAtOffset(50, 750);
            content.showText("Financial Summary Report");
            content.endText();

            content.setFont(PDType1Font.HELVETICA, 12);
            content.beginText();
            content.newLineAtOffset(50, 720);
            content.showText("Total Income: " + totalIncome);
            content.newLineAtOffset(0, -15);
            content.showText("Total Expenses: " + totalExpenses);
            content.newLineAtOffset(0, -15);
            content.showText("Net: " + (totalIncome - totalExpenses));
            content.endText();

            content.beginText();
            content.newLineAtOffset(50, 660);
            content.setFont(PDType1Font.HELVETICA_BOLD, 14);
            content.showText("Transactions:");
            content.endText();

            int y = 640;
            content.setFont(PDType1Font.HELVETICA_BOLD, 10);
            for (Transaction t : data) {
                if (y < 50) break;  // Evita overflow
                content.beginText();
                content.newLineAtOffset(50, y);
                content.showText(t.getDate() + " | " +
                        t.getCategory() + " | " +
                        t.getValue() + " | " +
                        (t.isIncome() ? "Income" : "Expense"));
                content.endText();
                y -= 12;
            }

            content.close();
            doc.save(path);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
