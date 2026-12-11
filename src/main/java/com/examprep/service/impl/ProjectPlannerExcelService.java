package com.examprep.service.impl;

import com.examprep.exception.BadRequestException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.apache.poi.ooxml.POIXMLException;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.ZoneOffset;
import java.util.*;

@Service
public class ProjectPlannerExcelService {

    private static final String TEMPLATE_RESOURCE = "templates/project-planner-template.xlsx";
    private static final int MAX_FILE_BYTES = 10 * 1024 * 1024;
    private static final int MAX_RECORDS = 2000;
    private static final String XLSX_CONTENT_TYPE =
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    private static final List<String> REQUIRED_SHEETS = List.of(
            "Tổng quan", "Mục tiêu", "Tính năng", "Task theo tuần", "Kế hoạch tuần",
            "Rủi ro", "Nhật ký tuần", "Tài nguyên", "Dropdown options"
    );

    private static final List<Field> OBJECTIVE_FIELDS = List.of(
            text("code", "Mã"), text("title", "Mục tiêu"), text("measure", "Kết quả cần đạt (cách đo)"),
            text("priority", "Ưu tiên"), date("dueDate", "Hạn"), text("status", "Trạng thái"),
            text("notes", "Ghi chú")
    );
    private static final List<Field> FEATURE_FIELDS = List.of(
            text("code", "Mã"), text("title", "Tên tính năng"), text("module", "Module"),
            text("objectiveCode", "Mục tiêu"), text("priority", "Ưu tiên"), text("status", "Trạng thái"),
            number("plannedWeek", "Tuần dự kiến xong"), text("description", "Mô tả / User story"),
            text("acceptanceCriteria", "Tiêu chí nghiệm thu")
    );
    private static final List<Field> TASK_FIELDS = List.of(
            text("code", "Mã task"), number("week", "Tuần"), text("title", "Công việc"),
            date("dueDate", "Hạn hoàn thành"), text("status", "Trạng thái"), text("priority", "Ưu tiên"),
            text("featureCode", "Mã tính năng"), number("estimatedHours", "Giờ ước tính"),
            number("actualHours", "Giờ thực tế"), text("note", "Ghi chú / Link PR")
    );
    private static final List<Field> WEEK_PLAN_FIELDS = List.of(
            number("week", "Tuần"), date("startDate", "Từ ngày", true), date("endDate", "Đến ngày", true),
            text("goal", "Mục tiêu tuần"), text("milestone", "Milestone / Demo"),
            text("blockers", "Vướng mắc & tự nhận xét")
    );
    private static final List<Field> RISK_FIELDS = List.of(
            text("code", "Mã"), text("title", "Rủi ro / vấn đề"), text("severity", "Mức độ"),
            text("status", "Trạng thái"), date("dueDate", "Hạn xử lý"), text("mitigation", "Phương án xử lý"),
            date("recordedAt", "Ngày ghi nhận")
    );
    private static final List<Field> LOG_FIELDS = List.of(
            date("date", "Ngày"), number("week", "Tuần"), text("type", "Loại ghi chú"),
            text("content", "Nội dung / việc đã làm"), text("lesson", "Bài học & việc cần làm tiếp"),
            text("reference", "Link tham khảo")
    );
    private static final List<Field> RESOURCE_FIELDS = List.of(
            text("name", "Tên tài nguyên"), text("type", "Loại"), text("url", "Link"),
            date("updatedAt", "Cập nhật lần cuối"), text("description", "Mô tả")
    );

    private final ObjectMapper objectMapper;
    private final DataFormatter dataFormatter = new DataFormatter(Locale.forLanguageTag("vi-VN"));

    public ProjectPlannerExcelService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public JsonNode importWorkbook(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Vui lòng chọn file Excel để nhập");
        }
        if (file.getSize() > MAX_FILE_BYTES) {
            throw new BadRequestException("File Excel không được vượt quá 10MB");
        }
        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase(Locale.ROOT).endsWith(".xlsx")) {
            throw new BadRequestException("Chỉ hỗ trợ file Excel .xlsx");
        }

        try (InputStream input = file.getInputStream(); XSSFWorkbook workbook = new XSSFWorkbook(input)) {
            requireTemplateSheets(workbook);

            ObjectNode workspace = objectMapper.createObjectNode();
            ObjectNode project = workspace.putObject("project");
            readProjectInfo(workbook.getSheet("Tổng quan"), project);

            ArrayNode objectives = readRecords(workbook.getSheet("Mục tiêu"), "objectives", OBJECTIVE_FIELDS, "code");
            ArrayNode features = readRecords(workbook.getSheet("Tính năng"), "features", FEATURE_FIELDS, "code");
            ArrayNode tasks = readRecords(workbook.getSheet("Task theo tuần"), "tasks", TASK_FIELDS, "code");
            ArrayNode weekPlans = readRecords(workbook.getSheet("Kế hoạch tuần"), "weekPlans", WEEK_PLAN_FIELDS, "week");
            ArrayNode risks = readRecords(workbook.getSheet("Rủi ro"), "risks", RISK_FIELDS, "code");
            ArrayNode weeklyLogs = readRecords(workbook.getSheet("Nhật ký tuần"), "weeklyLogs", LOG_FIELDS, "date");
            ArrayNode resources = readRecords(workbook.getSheet("Tài nguyên"), "resources", RESOURCE_FIELDS, "name");

            int recordCount = objectives.size() + features.size() + tasks.size() + weekPlans.size()
                    + risks.size() + weeklyLogs.size() + resources.size();
            if (recordCount > MAX_RECORDS) {
                throw new BadRequestException("File Excel không được chứa quá 2000 dòng dữ liệu");
            }
            deriveWeekDates(weekPlans, project.path("startDate").asText());

            workspace.set("objectives", objectives);
            workspace.set("features", features);
            workspace.set("tasks", tasks);
            workspace.set("weekPlans", weekPlans);
            workspace.set("risks", risks);
            workspace.set("weeklyLogs", weeklyLogs);
            workspace.set("resources", resources);
            return workspace;
        } catch (IOException | POIXMLException exception) {
            throw new BadRequestException("Không đọc được file Excel. Hãy dùng đúng template .xlsx");
        }
    }

    public byte[] exportWorkbook(JsonNode workspace) {
        ClassPathResource template = new ClassPathResource(TEMPLATE_RESOURCE);
        if (!template.exists()) {
            throw new IllegalStateException("Không tìm thấy template Excel được đóng gói trong ứng dụng");
        }

        try (InputStream input = template.getInputStream();
             XSSFWorkbook workbook = new XSSFWorkbook(input);
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            clearProjectInfo(workbook.getSheet("Tổng quan"));
            clearDataRows(workbook, "Mục tiêu");
            clearDataRows(workbook, "Tính năng");
            clearDataRows(workbook, "Task theo tuần");
            clearDataRows(workbook, "Kế hoạch tuần");
            clearDataRows(workbook, "Rủi ro");
            clearDataRows(workbook, "Nhật ký tuần");
            clearDataRows(workbook, "Tài nguyên");

            writeProjectInfo(workbook.getSheet("Tổng quan"), workspace.path("project"));
            writeRecords(workbook, "Mục tiêu", workspace.path("objectives"), OBJECTIVE_FIELDS);
            writeRecords(workbook, "Tính năng", workspace.path("features"), FEATURE_FIELDS);
            writeRecords(workbook, "Task theo tuần", workspace.path("tasks"), TASK_FIELDS);
            writeRecords(workbook, "Kế hoạch tuần", workspace.path("weekPlans"), WEEK_PLAN_FIELDS);
            writeRecords(workbook, "Rủi ro", workspace.path("risks"), RISK_FIELDS);
            writeRecords(workbook, "Nhật ký tuần", workspace.path("weeklyLogs"), LOG_FIELDS);
            writeRecords(workbook, "Tài nguyên", workspace.path("resources"), RESOURCE_FIELDS);
            workbook.setForceFormulaRecalculation(true);
            workbook.write(output);
            return output.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("Không thể tạo file Excel", exception);
        }
    }

    private void requireTemplateSheets(Workbook workbook) {
        for (String name : REQUIRED_SHEETS) {
            if (workbook.getSheet(name) == null) {
                throw new BadRequestException("File Excel thiếu sheet \"" + name + "\"");
            }
        }
    }

    private void readProjectInfo(Sheet sheet, ObjectNode project) {
        putProjectValue(sheet, project, "name", "Tên dự án");
        putProjectValue(sheet, project, "domain", "Lĩnh vực");
        putProjectValue(sheet, project, "executor", "Người thực hiện");
        putProjectValue(sheet, project, "guide", "Người hướng dẫn / góp ý (nếu có)");
        putProjectValue(sheet, project, "mainGoal", "Mục tiêu chính");
        putProjectValue(sheet, project, "startDate", "Ngày bắt đầu (thứ Hai của Tuần 1)");
        putProjectValue(sheet, project, "projectWeeks", "Số tuần dự án");
        putProjectValue(sheet, project, "weeklyHours", "Số giờ dành cho dự án mỗi tuần");
        putProjectValue(sheet, project, "links", "Repo / Figma / tài liệu");
    }

    private void putProjectValue(Sheet sheet, ObjectNode project, String key, String label) {
        for (Row row : sheet) {
            if (label.equals(text(row.getCell(1)))) {
                project.put(key, text(row.getCell(2)));
                return;
            }
        }
        throw new BadRequestException("Không tìm thấy trường \"" + label + "\" trong sheet Tổng quan");
    }

    private ArrayNode readRecords(Sheet sheet, String section, List<Field> fields, String primaryKey) {
        Map<String, Integer> columns = headerColumns(sheet);
        for (Field field : fields) {
            if (!columns.containsKey(field.header())) {
                throw new BadRequestException("Sheet \"" + sheet.getSheetName() + "\" thiếu cột \"" + field.header() + "\"");
            }
        }

        ArrayNode records = objectMapper.createArrayNode();
        int primaryColumn = columns.get(fields.stream()
                .filter(field -> field.key().equals(primaryKey))
                .findFirst()
                .orElseThrow()
                .header());
        for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            String primaryValue = row == null ? "" : text(row.getCell(primaryColumn));
            if (primaryValue.isBlank()) continue;
            if (records.size() >= MAX_RECORDS) {
                throw new BadRequestException("File Excel không được chứa quá 2000 dòng trong một sheet");
            }

            ObjectNode record = objectMapper.createObjectNode();
            record.put("id", section + "-" + (rowIndex + 1));
            for (Field field : fields) {
                String value = text(row.getCell(columns.get(field.header())));
                record.put(field.key(), value);
            }
            records.add(record);
        }
        return records;
    }

    private Map<String, Integer> headerColumns(Sheet sheet) {
        Row header = sheet.getRow(0);
        if (header == null) {
            throw new BadRequestException("Sheet \"" + sheet.getSheetName() + "\" không có hàng tiêu đề");
        }
        Map<String, Integer> columns = new HashMap<>();
        for (Cell cell : header) {
            columns.put(text(cell), cell.getColumnIndex());
        }
        return columns;
    }

    private String text(Cell cell) {
        if (cell == null || cell.getCellType() == CellType.BLANK || cell.getCellType() == CellType.FORMULA) {
            return "";
        }
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            return cell.getLocalDateTimeCellValue().toLocalDate().toString();
        }
        return dataFormatter.formatCellValue(cell).trim();
    }

    private void deriveWeekDates(ArrayNode weekPlans, String projectStartDate) {
        if (projectStartDate.isBlank()) return;
        LocalDate start;
        try {
            start = LocalDate.parse(projectStartDate);
        } catch (DateTimeParseException exception) {
            throw new BadRequestException("Ngày bắt đầu dự án trong Excel không hợp lệ");
        }
        for (JsonNode node : weekPlans) {
            int week;
            try {
                week = Integer.parseInt(node.path("week").asText());
            } catch (NumberFormatException exception) {
                throw new BadRequestException("Tuần trong sheet Kế hoạch tuần phải là số nguyên");
            }
            if (week < 1) {
                throw new BadRequestException("Tuần trong sheet Kế hoạch tuần phải lớn hơn 0");
            }
            LocalDate weekStart = start.plusWeeks(week - 1L);
            ((ObjectNode) node).put("startDate", weekStart.toString());
            ((ObjectNode) node).put("endDate", weekStart.plusDays(6).toString());
        }
    }

    private void clearProjectInfo(Sheet sheet) {
        for (int rowIndex = 0; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            if (row == null) continue;
            String label = text(row.getCell(1));
            if (List.of(
                    "Tên dự án", "Lĩnh vực", "Người thực hiện", "Người hướng dẫn / góp ý (nếu có)",
                    "Mục tiêu chính", "Ngày bắt đầu (thứ Hai của Tuần 1)", "Số tuần dự án",
                    "Số giờ dành cho dự án mỗi tuần", "Repo / Figma / tài liệu"
            ).contains(label)) {
                setBlank(row, 2);
            }
        }
    }

    private void writeProjectInfo(Sheet sheet, JsonNode project) {
        writeProjectField(sheet, "Tên dự án", project.path("name").asText(), Kind.TEXT);
        writeProjectField(sheet, "Lĩnh vực", project.path("domain").asText(), Kind.TEXT);
        writeProjectField(sheet, "Người thực hiện", project.path("executor").asText(), Kind.TEXT);
        writeProjectField(sheet, "Người hướng dẫn / góp ý (nếu có)", project.path("guide").asText(), Kind.TEXT);
        writeProjectField(sheet, "Mục tiêu chính", project.path("mainGoal").asText(), Kind.TEXT);
        writeProjectField(sheet, "Ngày bắt đầu (thứ Hai của Tuần 1)", project.path("startDate").asText(), Kind.DATE);
        writeProjectField(sheet, "Số tuần dự án", project.path("projectWeeks").asText(), Kind.NUMBER);
        writeProjectField(sheet, "Số giờ dành cho dự án mỗi tuần", project.path("weeklyHours").asText(), Kind.NUMBER);
        writeProjectField(sheet, "Repo / Figma / tài liệu", project.path("links").asText(), Kind.TEXT);
    }

    private void writeProjectField(Sheet sheet, String label, String value, Kind kind) {
        for (Row row : sheet) {
            if (label.equals(text(row.getCell(1)))) {
                setValue(row, 2, value, kind);
                return;
            }
        }
        throw new IllegalStateException("Không tìm thấy trường \"" + label + "\" trong template Excel");
    }

    private void clearDataRows(Workbook workbook, String sheetName) {
        Sheet sheet = workbook.getSheet(sheetName);
        for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            if (row == null) continue;
            for (Cell cell : row) cell.setBlank();
        }
    }

    private void writeRecords(Workbook workbook, String sheetName, JsonNode records, List<Field> fields) {
        if (!records.isArray()) {
            throw new BadRequestException("Dữ liệu sheet \"" + sheetName + "\" không hợp lệ");
        }
        Sheet sheet = workbook.getSheet(sheetName);
        int formulaLastRow = Math.max(sheet.getLastRowNum(), records.size() + 1);
        for (int index = 0; index < records.size(); index++) {
            JsonNode record = records.get(index);
            if (!record.isObject() || !record.path("id").isTextual()) {
                throw new BadRequestException("Dữ liệu sheet \"" + sheetName + "\" không hợp lệ");
            }
            Row row = ensureStyledRow(sheet, index + 1);
            for (Field field : fields) {
                if (!field.derived()) {
                    setValue(row, headerColumn(sheet, field.header()), record.path(field.key()).asText(""), field.kind());
                }
            }
        }

        for (int rowIndex = 1; rowIndex <= formulaLastRow; rowIndex++) {
            int excelRow = rowIndex + 1;
            switch (sheetName) {
                case "Mục tiêu" -> {
                    setFormula(sheet, rowIndex, 6, "=IF($A" + excelRow + "=\"\",\"\",COUNTIF('Tính năng'!$D$2:$D$1048576,$A" + excelRow + "))");
                    setFormula(sheet, rowIndex, 7, "=IF($A" + excelRow + "=\"\",\"\",COUNTIFS('Tính năng'!$D$2:$D$1048576,$A" + excelRow + ",'Tính năng'!$F$2:$F$1048576,\"Hoàn thành\"))");
                    setFormula(sheet, rowIndex, 8, "=IF(OR($A" + excelRow + "=\"\",G" + excelRow + "=0),\"\",H" + excelRow + "/G" + excelRow + ")");
                }
                case "Tính năng" -> {
                    setFormula(sheet, rowIndex, 7, "=IF($A" + excelRow + "=\"\",\"\",COUNTIF('Task theo tuần'!$G$2:$G$1048576,$A" + excelRow + "))");
                    setFormula(sheet, rowIndex, 8, "=IF($A" + excelRow + "=\"\",\"\",COUNTIFS('Task theo tuần'!$G$2:$G$1048576,$A" + excelRow + ",'Task theo tuần'!$E$2:$E$1048576,\"Hoàn thành\"))");
                    setFormula(sheet, rowIndex, 9, "=IF(OR($A" + excelRow + "=\"\",H" + excelRow + "=0),\"\",I" + excelRow + "/H" + excelRow + ")");
                }
                case "Task theo tuần" ->
                        setFormula(sheet, rowIndex, 9, "=IF(AND($A" + excelRow + "<>\"\",$D" + excelRow + "<>\"\",$E" + excelRow + "<>\"Hoàn thành\",$D" + excelRow + "<TODAY()),\"Quá hạn\",\"\")");
                case "Kế hoạch tuần" -> {
                    setFormula(sheet, rowIndex, 1, "=IF($A" + excelRow + "=\"\",\"\",'Tổng quan'!$C$11+7*($A" + excelRow + "-1))");
                    setFormula(sheet, rowIndex, 2, "=IF($A" + excelRow + "=\"\",\"\",B" + excelRow + "+6)");
                    setFormula(sheet, rowIndex, 4, "=IF($A" + excelRow + "=\"\",\"\",COUNTIF('Task theo tuần'!$B$2:$B$1048576,$A" + excelRow + "))");
                    setFormula(sheet, rowIndex, 5, "=IF($A" + excelRow + "=\"\",\"\",COUNTIFS('Task theo tuần'!$B$2:$B$1048576,$A" + excelRow + ",'Task theo tuần'!$E$2:$E$1048576,\"Hoàn thành\"))");
                    setFormula(sheet, rowIndex, 6, "=IF(OR($A" + excelRow + "=\"\",E" + excelRow + "=0),\"\",F" + excelRow + "/E" + excelRow + ")");
                    setFormula(sheet, rowIndex, 7, "=IF($A" + excelRow + "=\"\",\"\",COUNTIFS('Task theo tuần'!$B$2:$B$1048576,$A" + excelRow + ",'Task theo tuần'!$J$2:$J$1048576,\"Quá hạn\"))");
                    setFormula(sheet, rowIndex, 8, "=IF($A" + excelRow + "=\"\",\"\",SUMIFS('Task theo tuần'!$H$2:$H$1048576,'Task theo tuần'!$B$2:$B$1048576,$A" + excelRow + "))");
                    setFormula(sheet, rowIndex, 9, "=IF($A" + excelRow + "=\"\",\"\",SUMIFS('Task theo tuần'!$I$2:$I$1048576,'Task theo tuần'!$B$2:$B$1048576,$A" + excelRow + "))");
                    setFormula(sheet, rowIndex, 10, "=IF($A" + excelRow + "=\"\",\"\",IF(I" + excelRow + ">'Tổng quan'!$C$14,\"Quá tải\",\"\"))");
                }
                default -> { }
            }
        }
    }

    private Row ensureStyledRow(Sheet sheet, int rowIndex) {
        Row row = sheet.getRow(rowIndex);
        if (row != null) return row;
        row = sheet.createRow(rowIndex);
        Row templateRow = sheet.getRow(1);
        if (templateRow != null) {
            row.setHeight(templateRow.getHeight());
            for (int column = 0; column < templateRow.getLastCellNum(); column++) {
                Cell source = templateRow.getCell(column);
                if (source != null) row.createCell(column).setCellStyle(source.getCellStyle());
            }
        }
        return row;
    }

    private int headerColumn(Sheet sheet, String headerName) {
        Row header = sheet.getRow(0);
        for (Cell cell : header) {
            if (headerName.equals(text(cell))) return cell.getColumnIndex();
        }
        throw new IllegalStateException("Không tìm thấy cột \"" + headerName + "\" trong template Excel");
    }

    private void setValue(Row row, int column, String value, Kind kind) {
        Cell cell = row.getCell(column);
        if (cell == null) cell = row.createCell(column);
        if (value == null || value.isBlank()) {
            cell.setBlank();
            return;
        }
        switch (kind) {
            case TEXT -> cell.setCellValue(value);
            case NUMBER -> {
                try {
                    double number = Double.parseDouble(value);
                    if (!Double.isFinite(number)) throw new NumberFormatException();
                    cell.setCellValue(number);
                } catch (NumberFormatException exception) {
                    throw new BadRequestException("Giá trị \"" + value + "\" phải là số");
                }
            }
            case DATE -> {
                try {
                    cell.setCellValue(Date.from(LocalDate.parse(value).atStartOfDay().toInstant(ZoneOffset.UTC)));
                } catch (DateTimeParseException exception) {
                    throw new BadRequestException("Ngày \"" + value + "\" không hợp lệ (dùng YYYY-MM-DD)");
                }
            }
        }
    }

    private void setFormula(Sheet sheet, int rowIndex, int column, String formula) {
        Row row = ensureStyledRow(sheet, rowIndex);
        Cell cell = row.getCell(column);
        if (cell == null) cell = row.createCell(column);
        cell.setCellFormula(formula.startsWith("=") ? formula.substring(1) : formula);
    }

    private void setBlank(Row row, int column) {
        Cell cell = row.getCell(column);
        if (cell == null) cell = row.createCell(column);
        cell.setBlank();
    }

    private static Field text(String key, String header) {
        return new Field(key, header, Kind.TEXT, false);
    }

    private static Field date(String key, String header) {
        return new Field(key, header, Kind.DATE, false);
    }

    private static Field date(String key, String header, boolean derived) {
        return new Field(key, header, Kind.DATE, derived);
    }

    private static Field number(String key, String header) {
        return new Field(key, header, Kind.NUMBER, false);
    }

    private enum Kind { TEXT, NUMBER, DATE }
    private record Field(String key, String header, Kind kind, boolean derived) {}
}
