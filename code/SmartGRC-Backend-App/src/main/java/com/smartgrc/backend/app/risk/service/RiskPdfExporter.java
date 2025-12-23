package com.smartgrc.backend.app.risk.service;

import com.lowagie.text.Document;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.smartgrc.backend.app.risk.dto.RiskReportRow;
import com.smartgrc.backend.app.risk.dto.RiskReportRowView;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.stream.Stream;

@Component
public class RiskPdfExporter {

    public byte[] export(List<RiskReportRowView> rows) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Document doc = new Document(PageSize.A4.rotate());
            PdfWriter.getInstance(doc, out);

            doc.open();
            doc.add(new Paragraph("Enterprise Risk Register"));

            PdfPTable table = new PdfPTable(10);
            table.setWidthPercentage(100);

            Stream.of("Code", "Title", "Category", "Status", "L", "I", "Inh", "Res", "Rating", "Owner")
                    .forEach(h -> table.addCell(new PdfPCell(new Phrase(h))));

            for (RiskReportRowView r : rows) {
                table.addCell(nvl(r.getCode()));
                table.addCell(nvl(r.getTitle()));
                table.addCell(nvl(r.getCategory()));
                table.addCell(r.getStatus().toString());
                table.addCell(nvlNum(String.valueOf(r.getLikelihood())));
                table.addCell(nvlNum(String.valueOf(r.getImpact())));
                table.addCell(nvlNum(String.valueOf(r.getInherentScore())));
                table.addCell(nvlNum(String.valueOf(r.getResidualScore())));
                table.addCell(nvl(r.getResidualScore().toString()));
                table.addCell(nvl(r.getOwner()));
            }

            doc.add(table);
            doc.close();

            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate PDF", e);
        }
    }

    private String nvl(String s) {
        return s == null ? "" : s;
    }

    private String nvlNum(String n) {
        return n == null ? "" : String.valueOf(n);
    }
}
