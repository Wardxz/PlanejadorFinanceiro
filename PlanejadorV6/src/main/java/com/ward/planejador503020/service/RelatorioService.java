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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class RelatorioService {

    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Color COR_PRIMARIA = new Color(44, 62, 80);       // Azul Escuro
    private final Color COR_FUNDO_ZEBRA = new Color(240, 240, 240); // Cinza Claro
    private final Color COR_TEXTO_CABECALHO = Color.WHITE;

    public void gerarRelatorio(File arquivoDestino, List<Transacao> transacoes,
                               Map<Categoria, Map<String, Double>> resumo) throws IOException {
        Document document= new Document();

        try {
            PdfWriter.getInstance(document, new FileOutputStream(arquivoDestino));
            document.open();

            Font fonteTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, COR_PRIMARIA);
            Paragraph titulo = new Paragraph("Relatório Financeiro", fonteTitulo);
            titulo.setAlignment(Element.ALIGN_CENTER);
            document.add(titulo);

            Font fonteSub = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.gray);
            Paragraph dataGeração = new Paragraph("Gerado em: " + LocalDateTime.now().format(DateTimeFormatter
                    .ofPattern("dd/MM/yyyy HH:mm")), fonteSub);
           dataGeração.setAlignment(Element.ALIGN_CENTER);
           dataGeração.setSpacingAfter(30);
           document.add(dataGeração);

           adicionarSubtitulo(document, "Resumo do Período (Regra 50/30/20)");

            PdfPTable tableResumo = new PdfPTable(3);
            tableResumo.setWidthPercentage(100);
            tableResumo.setSpacingAfter(20);

            adicionarCabecalhoTabela(tableResumo, "Categoria", "Gasto Atual", "Limite Ideal");

            resumo.forEach((cat, dados) -> {
                if (cat != Categoria.RENDA) {
                    tableResumo.addCell(cat.getDescricao());
                    tableResumo.addCell(currencyFormat.format(dados.get("Gasto")));
                    tableResumo.addCell(currencyFormat.format(dados.get("Ideal")));
                }
            });
            document.add(tableResumo);

            PdfPTable tabelaTransacoes = new PdfPTable(new float[]{2f, 5f, 3f, 2.5f});
            tabelaTransacoes.setWidthPercentage(100);

            adicionarCabecalhoTabela(tabelaTransacoes, "Data", "Descrição", "Categoria", "Valor");

            boolean zebra = false;          // Controle para alternar cores
            for (Transacao t : transacoes) {
                Color corFundo = zebra ? COR_FUNDO_ZEBRA : Color.WHITE;

                adicionarCelulasColoridas(tabelaTransacoes, corFundo,
                        t.getData().format(dateFormatter), Element.ALIGN_CENTER,
                        t.getDescricao(), Element.ALIGN_LEFT,
                        t.getCategoria().toString(), Element.ALIGN_CENTER,
                        currencyFormat.format(t.getValor()), Element.ALIGN_RIGHT
                );
                zebra = !zebra;
            }
            document.add(tabelaTransacoes);

            document.add(new Paragraph("\n"));
            Paragraph footer = new Paragraph("Desenvolvido por Arthur Ward (arthurwarddev@gmail.com)",
                    FontFactory.getFont(FontFactory.HELVETICA, 8, Color.GRAY));
            footer.setAlignment(Element.ALIGN_RIGHT);
            document.add(footer);

        } catch (DocumentException e) {
            throw new IOException("Erro ao gerar PDF: " + e.getMessage());
        } finally {
            document.close();
        }
    }

    private void adicionarSubtitulo(Document doc, String texto) throws DocumentException {
        Font fonte = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, COR_PRIMARIA);
        Paragraph p = new Paragraph(texto, fonte);
        p.setSpacingBefore(10);
        p.setSpacingAfter(10);
        doc.add(p);
    }

    private void adicionarCabecalhoTabela(PdfPTable tabela, String... colunas) {
        Font fonteHeader = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, COR_TEXTO_CABECALHO);
        for (String col : colunas) {
            PdfPCell cell = new PdfPCell(new Phrase(col, fonteHeader));
            cell.setBackgroundColor(COR_PRIMARIA);
            cell.setPadding(8);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setBorderColor(Color.LIGHT_GRAY);
            tabela.addCell(cell);
        }
    }

    // Adiciona uma linha inteira de dados
    private void adicionarCelulas(PdfPTable tabela, Object... dadosEAlinhamentos) {
        adicionarCelulasColoridas(tabela, Color.WHITE, dadosEAlinhamentos);
    }

    // Lógica para adicionar células com cor de fundo e alinhamento específico
    private void adicionarCelulasColoridas(PdfPTable tabela, Color background, Object... dadosEAlinhamentos) {
        Font fonteDados = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);

        for (int i = 0; i < dadosEAlinhamentos.length; i += 2) {
            String texto = (String) dadosEAlinhamentos[i];
            int alinhamento = (Integer) dadosEAlinhamentos[i + 1];

            PdfPCell cell = new PdfPCell(new Phrase(texto, fonteDados));
            cell.setBackgroundColor(background);
            cell.setPadding(6);
            cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cell.setHorizontalAlignment(alinhamento);
            cell.setBorderColor(new Color(220, 220, 220));
            tabela.addCell(cell);
        }
    }
}
