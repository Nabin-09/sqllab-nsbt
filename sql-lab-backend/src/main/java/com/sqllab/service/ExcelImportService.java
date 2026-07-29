package com.sqllab.service;

import com.sqllab.entity.AppUser;
import com.sqllab.entity.Batch;
import com.sqllab.entity.StudentProfile;
import com.sqllab.entity.UserRole;
import com.sqllab.exception.AppException;
import com.sqllab.repository.BatchRepository;
import com.sqllab.repository.StudentProfileRepository;
import com.sqllab.repository.UserRepository;
import com.sqllab.security.AuthContext;
import com.sqllab.security.PasswordUtil;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.*;

@Service
public class ExcelImportService {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final BatchRepository batchRepository;

    public ExcelImportService(UserRepository userRepository,
                              StudentProfileRepository studentProfileRepository,
                              BatchRepository batchRepository) {
        this.userRepository = userRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.batchRepository = batchRepository;
    }

    public record FailedRow(int rowNum, String reason) {}
    public record ImportResult(int successCount, List<FailedRow> failedRows) {}

    @Transactional
    @CacheEvict(value = "students", allEntries = true)
    public ImportResult importStudentsFromExcel(InputStream inputStream, Long batchId) {
        AuthContext.requireInstructor();

        Batch batch = null;
        if (batchId != null) {
            batch = batchRepository.findById(batchId)
                    .orElseThrow(() -> new AppException("Batch not found with id: " + batchId));
        }

        List<FailedRow> failedRows = new ArrayList<>();
        int successCount = 0;

        try (Workbook workbook = new XSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null) {
                throw new AppException("Excel file contains no sheets.");
            }

            Iterator<Row> rowIterator = sheet.iterator();
            // Skip header row if present
            if (rowIterator.hasNext()) {
                rowIterator.next();
            }

            int rowNum = 1;
            List<StudentProfile> profilesToSave = new ArrayList<>();

            while (rowIterator.hasNext()) {
                rowNum++;
                Row row = rowIterator.next();
                
                String name = getCellValue(row.getCell(0));
                String email = getCellValue(row.getCell(1));
                String rollNo = getCellValue(row.getCell(2));

                if (name == null || name.isBlank() || email == null || email.isBlank()) {
                    failedRows.add(new FailedRow(rowNum, "Name and Email are required."));
                    continue;
                }

                if (userRepository.existsByEmail(email)) {
                    failedRows.add(new FailedRow(rowNum, "Email '" + email + "' already exists."));
                    continue;
                }

                String defaultPassword = PasswordUtil.hashPassword("student123");
                AppUser user = new AppUser(name.trim(), email.trim().toLowerCase(), defaultPassword, UserRole.STUDENT);
                userRepository.save(user);

                StudentProfile profile = new StudentProfile(user, batch, rollNo != null ? rollNo.trim() : null);
                profilesToSave.add(profile);
                successCount++;

                // Batch insert in chunks of 50
                if (profilesToSave.size() >= 50) {
                    studentProfileRepository.saveAll(profilesToSave);
                    profilesToSave.clear();
                }
            }

            if (!profilesToSave.isEmpty()) {
                studentProfileRepository.saveAll(profilesToSave);
            }

        } catch (Exception e) {
            throw new AppException("Error parsing Excel file: " + e.getMessage(), e);
        }

        return new ImportResult(successCount, failedRows);
    }

    private String getCellValue(Cell cell) {
        if (cell == null) return null;
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> String.valueOf((long) cell.getNumericCellValue());
            default -> null;
        };
    }
}
