package com.smartgrc.backend.app.risk.service;

import com.smartgrc.backend.app.risk.dto.RiskReportRowView;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.util.List;

@Component
public class RiskExcelExporter {

    public byte[] export(List<RiskReportRowView> rows) {
        try (XSSFWorkbook wb = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = wb.createSheet("Risk Register");

            int i = 0;
            Row header = sheet.createRow(i++);
            header.createCell(0).setCellValue("Code");
            header.createCell(1).setCellValue("Title");
            header.createCell(2).setCellValue("Category");
            header.createCell(3).setCellValue("Status");
            header.createCell(4).setCellValue("Likelihood");
            header.createCell(5).setCellValue("Impact");
            header.createCell(6).setCellValue("Inherent Score");
            header.createCell(7).setCellValue("Residual Score");
            header.createCell(8).setCellValue("Owner");

            for (RiskReportRowView r : rows) {
                Row row = sheet.createRow(i++);
                row.createCell(0).setCellValue(nvl(r.getCode()));
                row.createCell(1).setCellValue(nvl(r.getTitle()));
                row.createCell(2).setCellValue(nvl(r.getCategory()));
                row.createCell(3).setCellValue(String.valueOf(r.getStatus()));
                row.createCell(4).setCellValue(String.valueOf(r.getLikelihood()));
                row.createCell(5).setCellValue(String.valueOf(r.getImpact()));
                row.createCell(6).setCellValue(r.getInherentScore() == null ? "" : r.getInherentScore().toPlainString());
                row.createCell(7).setCellValue(r.getResidualScore() == null ? "" : r.getResidualScore().toPlainString());
                row.createCell(8).setCellValue(nvl(r.getOwner()));
            }

            wb.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to export risk register excel", e);
        }
    }

    private String nvl(String s) {
        return s == null ? "" : s;
    }
}
