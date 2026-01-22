package com.ward.planejador503020.service;

import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.ward.planejador503020.model.Categoria;
import com.ward.planejador503020.model.Transacao;

import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class RelatorioService {

    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public void gerarRelatorio(File arquivoDestino, List<Transacao> transacoes,
                               Map<Categoria, Map<String, Double>> resumo) throws IOException {
        Document document= new Document();

        try {
            PdfWriter.getInstance(document, new FileOutputStream(arquivoDestino));
            document.open();

            Font fonteTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Paragraph titulo = new Paragraph("Relatório Financeiro - Regra 50/30/20", fonteTitulo);
            titulo.setAlignment(Element.ALIGN_CENTER);
            titulo.setSpacingAfter(20);
            document.add(titulo);

            Font fonteSubtitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
            document.add(new Paragraph("Resumo do Período", fonteSubtitulo));
            document.add(new Paragraph(" "));

            PdfPTable tableResumo = new PdfPTable(3);
            tableResumo.setWidthPercentage(100);
            adicionarCabecalho(tableResumo, "Categoria", "Gasto Atual", "Limite Ideal");

            resumo.forEach((cat, dados) -> {
                if (cat != Categoria.RENDA) {
                    tableResumo.addCell(cat.getDescricao());
                    tableResumo.addCell(currencyFormat.format(dados.get("Gasto")));
                    tableResumo.addCell(currencyFormat.format(dados.get("Ideal")));
                }
            });
            document.add(tableResumo);
            document.add(new Paragraph(" "));

            document.add(new Paragraph("Histórico de Transações", fonteSubtitulo));
            document.add(new Paragraph(" "));

            PdfPTable tabelaTransacoes = new PdfPTable(4);
            tabelaTransacoes.setWidthPercentage(100);
            tabelaTransacoes.setWidths(new float[]{2f, 4f, 3f, 2f});

            adicionarCabecalho(tabelaTransacoes, "Data", "Descrição", "Categoria", "Valor");

            for (Transacao t : transacoes) {
                tabelaTransacoes.addCell(t.getData().format(dateFormatter));
                tabelaTransacoes.addCell(t.getDescricao());
                tabelaTransacoes.addCell(t.getCategoria().toString());
                tabelaTransacoes.addCell(currencyFormat.format(t.getValor()));
            }
            document.add(tabelaTransacoes);

        } catch (DocumentException e) {
            throw new IOException("Erro ao gerar PDF: " + e.getMessage());
        } finally {
            document.close();
        }
    }

    private void adicionarCabecalho(PdfPTable tabela, String... colunas) {
        Font fonteHeader = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.WHITE);
        for (String col : colunas) {
            PdfPCell cell = new PdfPCell(new Phrase(col, fonteHeader));
            cell.setBackgroundColor(Color.GRAY);
            cell.setPadding(5);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            tabela.addCell(cell);
        }
    }
}
