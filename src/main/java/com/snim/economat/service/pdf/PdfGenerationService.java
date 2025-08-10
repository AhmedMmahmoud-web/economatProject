package com.snim.economat.service.pdf;

import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.snim.economat.service.dto.CommandeDTO;
import com.snim.economat.service.dto.LigneCommandeDTO;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import org.springframework.stereotype.Service;

@Service
public class PdfGenerationService {

    public byte[] generateCommandePdf(CommandeDTO commande) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(baos);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf, PageSize.A4);
        document.setMargins(50, 36, 36, 36);

        // Fonts
        PdfFont fontBold = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
        PdfFont fontNormal = PdfFontFactory.createFont(StandardFonts.HELVETICA);

        // En-tête
        Paragraph title = new Paragraph("BON DE COMMANDE")
            .setFont(fontBold)
            .setFontSize(18)
            .setTextAlignment(TextAlignment.CENTER)
            .setMarginBottom(20);
        document.add(title);

        // Informations de la commande
        Table infoTable = new Table(2);
        infoTable.setWidth(UnitValue.createPercentValue(100));
        
        addInfoRow(infoTable, "N° Commande:", commande.getNumeroCommande(), fontBold, fontNormal);
        addInfoRow(infoTable, "Date:", commande.getDateCommande().toString(), fontBold, fontNormal);
        
        if (commande.getEmployee() != null) {
            addInfoRow(infoTable, "Employé:", 
                commande.getEmployee().getPrenom() + " " + commande.getEmployee().getNom(), 
                fontBold, fontNormal);
            addInfoRow(infoTable, "Matricule:", 
                commande.getEmployee().getMatricule(), 
                fontBold, fontNormal);
        }
        
        document.add(infoTable);
        document.add(new Paragraph("\n"));

        // Détails de la commande
        Paragraph detailsTitle = new Paragraph("Détails de la commande")
            .setFont(fontBold)
            .setFontSize(14)
            .setMarginBottom(10);
        document.add(detailsTitle);

        // Tableau des produits
        float[] columnWidths = {300f, 100f, 100f, 100f};
        Table table = new Table(columnWidths);
        table.setWidth(UnitValue.createPercentValue(100));
        table.setMarginBottom(20);

        // En-têtes du tableau
        addTableHeader(table, "Produit", fontBold);
        addTableHeader(table, "Quantité", fontBold);
        addTableHeader(table, "Prix unitaire", fontBold);
        addTableHeader(table, "Total", fontBold);

        // Lignes des produits
        if (commande.getLignes() != null) {
            for (LigneCommandeDTO ligne : commande.getLignes()) {
                String nomProduit = ligne.getProduit() != null ? ligne.getProduit().getNom() : "Produit inconnu";
                addTableRow(table, nomProduit, fontNormal);
                addTableRow(table, String.valueOf(ligne.getQuantite()), fontNormal);
                addTableRow(table, String.format("%,.2f FCFA", ligne.getPrixUnitaire()), fontNormal);
                addTableRow(table, String.format("%,.2f FCFA", ligne.getMontantLigne()), fontNormal);
            }
        }

        // Ligne du total
        addTableFooter(table, "TOTAL", String.format("%,.2f FCFA", commande.getMontantTotal()), fontBold, 4);

        document.add(table);

        // Pied de page
        Paragraph footer = new Paragraph("Merci pour votre confiance!")
            .setFont(fontNormal)
            .setFontSize(10)
            .setTextAlignment(TextAlignment.CENTER)
            .setMarginTop(30);
        document.add(footer);

        document.close();
        return baos.toByteArray();
    }

    private void addInfoRow(Table table, String label, Object value, PdfFont fontBold, PdfFont fontNormal) {
        table.addCell(new Cell().add(new Paragraph(label).setFont(fontBold)).setBorder(Border.NO_BORDER));
        String valueStr = value != null ? value.toString() : "";
        table.addCell(new Cell().add(new Paragraph(valueStr).setFont(fontNormal)).setBorder(Border.NO_BORDER));
    }

    private void addTableHeader(Table table, String header, PdfFont font) {
        table.addHeaderCell(
            new Cell()
                .add(new Paragraph(header).setFont(font).setFontSize(10))
                .setBackgroundColor(ColorConstants.LIGHT_GRAY)
                .setTextAlignment(TextAlignment.CENTER)
                .setPadding(5)
        );
    }

    private void addTableRow(Table table, String content, PdfFont font) {
        table.addCell(
            new Cell()
                .add(new Paragraph(content).setFont(font).setFontSize(10))
                .setPadding(5)
                .setTextAlignment(content.matches(".*\\d+.*") ? TextAlignment.RIGHT : TextAlignment.LEFT)
        );
    }

    private void addTableFooter(Table table, String label, String value, PdfFont font, int colSpan) {
        table.addCell(
            new Cell(1, colSpan - 1)
                .add(new Paragraph(label).setFont(font).setFontSize(10))
                .setTextAlignment(TextAlignment.RIGHT)
                .setBorder(Border.NO_BORDER)
        );
        
        table.addCell(
            new Cell()
                .add(new Paragraph(value).setFont(font).setFontSize(10))
                .setTextAlignment(TextAlignment.RIGHT)
                .setBackgroundColor(ColorConstants.LIGHT_GRAY)
        );
    }
}
