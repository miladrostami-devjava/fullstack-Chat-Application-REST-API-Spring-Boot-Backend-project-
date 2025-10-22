package com.onlinechat.service.auditlog;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.onlinechat.domain.dto.auditlog.AuditLogResponse;
import com.onlinechat.domain.model.auditlog.AuditLog;
import com.onlinechat.repository.auditlog.AuditLogRepository;
import io.micrometer.core.instrument.MultiGauge;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.chrono.ChronoLocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper; // Jackson برای تبدیل به JSON


    public void logChange(String entityType, UUID entityId, String action, Object oldValue, Object newValue, String performedBy) {
        try {
            String oldJson = oldValue != null ? objectMapper.writeValueAsString(oldValue) : null;
            String newJson = newValue != null ? objectMapper.writeValueAsString(newValue) : null;

            Instant nowInstant = Instant.now();
            LocalDateTime timestamp = LocalDateTime.ofInstant(nowInstant, ZoneId.systemDefault());


            AuditLog log = AuditLog.builder()
                    .entityType(entityType)
                    .entityId(entityId)
                    .action(action)
                    .performedBy(performedBy)
                    .oldValue(oldJson)
                    .newValue(newJson)
                  //  .timestamp(LocalDateTime.from(Instant.now()))
                    .timestamp(timestamp)
                    .build();

            auditLogRepository.save(log);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error serializing audit log", e);
        }
    }

    public List<AuditLog> getAuditLogs(String entityType, UUID entityId) {
        return auditLogRepository.findByEntityTypeAndEntityId(entityType, entityId);
    }




/*    public List<AuditLogResponse> getFilteredLogs(String entityName, String actionType, String username,
                                                  LocalDateTime fromDate, LocalDateTime toDate) {

        *//*return auditLogRepository.findAll().stream()
                .filter(log -> entityName == null || log.getEntityName().equalsIgnoreCase(entityName))
                .filter(log -> actionType == null || log.getActionType().equalsIgnoreCase(actionType))
                .filter(log -> username == null || log.getChangedBy().equalsIgnoreCase(username))
                .filter(log -> fromDate == null || log.getChangedAt().isAfter(fromDate))
                .filter(log -> toDate == null || log.getChangedAt().isBefore(toDate))
                .map(this::toResponse)
                .toList();*//*


        return auditLogRepository.findAll().stream()
                .filter(log -> entityType == null || log.getEntityType().equalsIgnoreCase(entityType))
                .filter(log -> action == null || log.getAction().equalsIgnoreCase(action))
                .filter(log -> performedBy == null || log.getPerformedBy().equalsIgnoreCase(performedBy))
                .filter(log -> fromDate == null || log.getTimestamp().isAfter(fromDate.atZone(java.time.ZoneId.systemDefault()).toInstant()))
                .filter(log -> toDate == null || log.getTimestamp().isBefore(toDate.atZone(java.time.ZoneId.systemDefault()).toInstant()))
                .map(this::toResponse)
                .toList();


    }*/


    public List<AuditLogResponse> getFilteredLogs(String entityType, String action, String performedBy,
                                                  LocalDateTime fromDate, LocalDateTime toDate) {
        ZoneId zone = ZoneId.systemDefault();

        return auditLogRepository.findAll().stream()
                .filter(log -> entityType == null || log.getEntityType().equalsIgnoreCase(entityType))
                .filter(log -> action == null || log.getAction().equalsIgnoreCase(action))
                .filter(log -> performedBy == null || log.getPerformedBy().equalsIgnoreCase(performedBy))
//                .filter(log -> fromDate == null || log.getTimestamp()
//                        .isAfter(ChronoLocalDateTime.from(fromDate.atZone(java.time.ZoneId.systemDefault()).toInstant())))
//                .filter(log -> toDate == null || log.getTimestamp()
//                        .isBefore(ChronoLocalDateTime.from(toDate.atZone(java.time.ZoneId.systemDefault()).toInstant())))
                .filter(auditLog -> fromDate != null || auditLog.getTimestamp().isAfter(fromDate))
                .filter(auditLog -> toDate != null || auditLog.getTimestamp().isBefore(toDate))
                .map(this::toResponse)
                .toList();
    }




    public byte[] exportToExcel(String entityName, String actionType, String username,
                                LocalDateTime fromDate, LocalDateTime toDate) throws IOException {

        List<AuditLogResponse> logs = getFilteredLogs(entityName, actionType, username, fromDate, toDate);

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Audit Logs");

            Row header = sheet.createRow(0);
            String[] columns = {"Entity", "Entity ID", "Action", "Changed By", "Changed At", "Old Value", "New Value"};
            for (int i = 0; i < columns.length; i++) {
                header.createCell(i).setCellValue(columns[i]);
            }

            int rowIdx = 1;
            for (AuditLogResponse log : logs) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(log.getEntityName());
                row.createCell(1).setCellValue(String.valueOf(log.getEntityId()));
                row.createCell(2).setCellValue(log.getActionType());
                row.createCell(3).setCellValue(log.getChangedBy());
                row.createCell(4).setCellValue(String.valueOf(log.getChangedAt()));
                row.createCell(5).setCellValue(String.valueOf(log.getOldValue()));
                row.createCell(6).setCellValue(String.valueOf(log.getNewValue()));
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        }
    }

    public byte[] exportToPdf(String entityName, String actionType, String username,
                              LocalDateTime fromDate, LocalDateTime toDate) throws IOException, DocumentException {

        List<AuditLogResponse> logs = getFilteredLogs(entityName, actionType, username, fromDate, toDate);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        Document document = new Document();
        PdfWriter.getInstance(document, out);
        document.open();
        document.add(new Paragraph("Audit Logs Report"));
        document.add(new Paragraph("Generated at: " + LocalDateTime.now()));
        document.add(Chunk.NEWLINE);

        PdfPTable table = new PdfPTable(7);
        table.addCell("Entity");
        table.addCell("Entity ID");
        table.addCell("Action");
        table.addCell("Changed By");
        table.addCell("Changed At");
        table.addCell("Old Value");
        table.addCell("New Value");

        for (AuditLogResponse log : logs) {
            table.addCell(log.getEntityName());
            table.addCell(String.valueOf(log.getEntityId()));
            table.addCell(log.getActionType());
            table.addCell(log.getChangedBy());
            table.addCell(String.valueOf(log.getChangedAt()));
            table.addCell(String.valueOf(log.getOldValue()));
            table.addCell(String.valueOf(log.getNewValue()));
        }

        document.add(table);
        document.close();
        return out.toByteArray();
    }

   /* private AuditLogResponse toResponse(AuditLog log) {
        return new AuditLogResponse(
                log.getId(),
                log.getEntityName(),
                log.getEntityId(),
                log.getActionType(),
                log.getChangedBy(),
                log.getChangedAt(),
                log.getOldValue(),
                log.getNewValue()
        );
    }*/

    private AuditLogResponse toResponse(AuditLog log) {
        return new AuditLogResponse(
                log.getId(),
                log.getEntityType(),
                log.getEntityId(),
                log.getAction(),
                log.getPerformedBy(),
                log.getTimestamp(),
                log.getOldValue(),
                log.getNewValue()
        );
    }


}
