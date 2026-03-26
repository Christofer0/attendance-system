package com.attendance.system.service;

import com.attendance.system.dto.response.report.DailyAttendanceRow;
import com.attendance.system.dto.response.report.MonthlySummaryResponse;
import com.attendance.system.exception.ResourceNotFoundException;
import com.attendance.system.model.entities.Attendance;
import com.attendance.system.model.entities.Company;
import com.attendance.system.model.entities.Employee;
import com.attendance.system.model.enums.AttendanceStatus;
import com.attendance.system.repository.AttendanceRepository;
import com.attendance.system.repository.CompanyRepository;
import com.attendance.system.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final AttendanceRepository attendanceRepository;
    private final CompanyRepository    companyRepository;
    private final EmployeeRepository   employeeRepository;

    // ── Summary ───────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<MonthlySummaryResponse> getMonthlySummary(UUID companyId, int year, int month) {
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate   = startDate.withDayOfMonth(startDate.lengthOfMonth());
        String monthLabel   = YearMonth.of(year, month).format(DateTimeFormatter.ofPattern("yyyy-MM"));

        List<Attendance> attendances = attendanceRepository.findByCompanyAndDateRange(companyId, startDate, endDate);
        Map<UUID, List<Attendance>> byEmployee = attendances.stream()
                .collect(Collectors.groupingBy(a -> a.getEmployee().getId()));

        List<Employee> allEmployees = employeeRepository.findAllActiveWithDetails(companyId);

        return allEmployees.stream()
                .sorted(Comparator.comparing(Employee::getFullName))
                .map(e -> buildSummary(e, byEmployee.getOrDefault(e.getId(), List.of()), monthLabel))
                .toList();
    }

    @Transactional(readOnly = true)
    public MonthlySummaryResponse getEmployeeMonthly(UUID employeeId, int year, int month) {
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate   = startDate.withDayOfMonth(startDate.lengthOfMonth());
        String monthLabel   = YearMonth.of(year, month).format(DateTimeFormatter.ofPattern("yyyy-MM"));

        Employee employee = employeeRepository.findByIdWithDetails(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Karyawan tidak ditemukan"));

        List<Attendance> attendances = attendanceRepository
                .findByEmployeeIdAndAttendanceDateBetweenOrderByAttendanceDateAsc(employeeId, startDate, endDate);

        return buildSummary(employee, attendances, monthLabel);
    }

    public String getCompanySlug(UUID companyId) {
        return companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company tidak ditemukan"))
                .getSlug();
    }

    // ── Excel Export ──────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public byte[] exportMonthlyExcel(UUID companyId, int year, int month) throws Exception {
        LocalDate startDate = LocalDate.of(year, month, 1);
        int daysInMonth     = startDate.lengthOfMonth();

        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company tidak ditemukan"));

        List<DailyAttendanceRow> rows = buildDailyRows(companyId, year, month);

        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Absensi");

            // Column widths
            sheet.setColumnWidth(0, 1500);
            sheet.setColumnWidth(1, 4000);
            sheet.setColumnWidth(2, 7000);
            sheet.setColumnWidth(3, 5000);
            for (int d = 0; d < daysInMonth; d++) sheet.setColumnWidth(4 + d, 1200);
            for (int r = 0; r < 6; r++) sheet.setColumnWidth(4 + daysInMonth + r, 1500);

            int totalCols = 4 + daysInMonth + 6;

            // Styles
            XSSFCellStyle styleTitle   = titleStyle(wb);
            XSSFCellStyle styleHeader  = headerStyle(wb, "D3D3D3", true);
            XSSFCellStyle styleHdrWknd = headerStyle(wb, "BBDEFB", true);
            XSSFCellStyle styleV       = dataStyle(wb, "FFFFFF", "000000");
            XSSFCellStyle styleA       = dataStyle(wb, "FF4444", "FFFFFF");
            XSSFCellStyle styleS       = dataStyle(wb, "4CAF50", "FFFFFF");
            XSSFCellStyle styleI       = dataStyle(wb, "FFC107", "000000");
            XSSFCellStyle styleC       = dataStyle(wb, "FFC107", "000000");
            XSSFCellStyle styleEmpty   = dataStyle(wb, "F5F5F5", "000000");
            XSSFCellStyle styleFooter  = headerStyle(wb, "D3D3D3", false);

            // ROW 0 — Title
            Row titleRow = sheet.createRow(0);
            titleRow.setHeightInPoints(24);
            Cell titleCell = titleRow.createCell(0);
            String monthName = YearMonth.of(year, month).format(DateTimeFormatter.ofPattern("MMMM yyyy", new Locale("id")));
            titleCell.setCellValue("LAPORAN ABSENSI BULANAN - " + company.getName().toUpperCase() + " - " + monthName.toUpperCase());
            titleCell.setCellStyle(styleTitle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, totalCols - 1));

            // ROW 1 — Empty
            sheet.createRow(1);

            // ROW 2 — Header
            Row headerRow = sheet.createRow(2);
            setCell(headerRow, 0, "No", styleHeader);
            setCell(headerRow, 1, "NIK", styleHeader);
            setCell(headerRow, 2, "Nama Karyawan", styleHeader);
            setCell(headerRow, 3, "Departemen", styleHeader);
            for (int d = 1; d <= daysInMonth; d++) {
                LocalDate date = LocalDate.of(year, month, d);
                boolean weekend = date.getDayOfWeek() == DayOfWeek.SATURDAY || date.getDayOfWeek() == DayOfWeek.SUNDAY;
                setCell(headerRow, 3 + d, String.valueOf(d), weekend ? styleHdrWknd : styleHeader);
            }
            String[] recapHeaders = {"V", "A", "S", "I", "C", "Total Jam"};
            for (int i = 0; i < recapHeaders.length; i++)
                setCell(headerRow, 4 + daysInMonth + i, recapHeaders[i], styleHeader);

            // ROW 3+ — Data
            int rowNum = 3;
            int[] grandTotal = new int[5];
            for (DailyAttendanceRow row : rows) {
                Row dataRow = sheet.createRow(rowNum++);
                setCell(dataRow, 0, rowNum - 3, styleV);
                setCell(dataRow, 1, row.getEmployeeNumber(), styleV);
                setCell(dataRow, 2, row.getFullName(), styleV);
                setCell(dataRow, 3, row.getDepartmentName() != null ? row.getDepartmentName() : "-", styleV);

                for (int d = 1; d <= daysInMonth; d++) {
                    LocalDate date = LocalDate.of(year, month, d);
                    AttendanceStatus status = row.getDailyStatus().get(date);
                    if (status == null) {
                        setCell(dataRow, 3 + d, "", styleEmpty);
                    } else {
                        XSSFCellStyle st = switch (status) {
                            case V -> styleV;
                            case A -> styleA;
                            case S -> styleS;
                            case I -> styleI;
                            case C -> styleC;
                        };
                        setCell(dataRow, 3 + d, status.name(), st);
                    }
                }
                int[] totals = {row.getTotalV(), row.getTotalA(), row.getTotalS(), row.getTotalI(), row.getTotalC()};
                for (int i = 0; i < 5; i++) {
                    setCell(dataRow, 4 + daysInMonth + i, totals[i], styleV);
                    grandTotal[i] += totals[i];
                }
                setCell(dataRow, 4 + daysInMonth + 5,
                        row.getTotalWorkHours() != null ? row.getTotalWorkHours().doubleValue() : 0.0, styleV);
            }

            // Footer
            Row footerRow = sheet.createRow(rowNum);
            setCell(footerRow, 0, "TOTAL", styleFooter);
            setCell(footerRow, 1, "", styleFooter);
            setCell(footerRow, 2, "", styleFooter);
            setCell(footerRow, 3, "", styleFooter);
            for (int d = 0; d < daysInMonth; d++) setCell(footerRow, 4 + d, "", styleFooter);
            for (int i = 0; i < 5; i++) setCell(footerRow, 4 + daysInMonth + i, grandTotal[i], styleFooter);
            setCell(footerRow, 4 + daysInMonth + 5, "", styleFooter);

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            wb.write(bos);
            return bos.toByteArray();
        }
    }

    // ── CSV Export ────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public byte[] exportMonthlyCsv(UUID companyId, int year, int month) {
        LocalDate startDate = LocalDate.of(year, month, 1);
        int daysInMonth     = startDate.lengthOfMonth();
        List<DailyAttendanceRow> rows = buildDailyRows(companyId, year, month);

        StringBuilder sb = new StringBuilder();
        // Header
        sb.append("No,NIK,Nama,Departemen");
        for (int d = 1; d <= daysInMonth; d++) sb.append(",").append(d);
        sb.append(",V,A,S,I,C,Total Jam\n");

        // Data
        int no = 1;
        for (DailyAttendanceRow row : rows) {
            sb.append(no++).append(",")
              .append(row.getEmployeeNumber()).append(",")
              .append(escapeCsv(row.getFullName())).append(",")
              .append(escapeCsv(row.getDepartmentName() != null ? row.getDepartmentName() : ""));
            for (int d = 1; d <= daysInMonth; d++) {
                AttendanceStatus status = row.getDailyStatus().get(LocalDate.of(year, month, d));
                sb.append(",").append(status != null ? status.name() : "");
            }
            sb.append(",").append(row.getTotalV())
              .append(",").append(row.getTotalA())
              .append(",").append(row.getTotalS())
              .append(",").append(row.getTotalI())
              .append(",").append(row.getTotalC())
              .append(",").append(row.getTotalWorkHours() != null ? row.getTotalWorkHours() : "0")
              .append("\n");
        }

        return ("\uFEFF" + sb).getBytes(StandardCharsets.UTF_8);
    }

    // ── Private Helpers ───────────────────────────────────────────────────────

    private List<DailyAttendanceRow> buildDailyRows(UUID companyId, int year, int month) {
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate   = startDate.withDayOfMonth(startDate.lengthOfMonth());

        List<Attendance> attendances = attendanceRepository.findByCompanyAndDateRange(companyId, startDate, endDate);
        Map<UUID, List<Attendance>> byEmployee = attendances.stream()
                .collect(Collectors.groupingBy(a -> a.getEmployee().getId()));

        List<Employee> allEmployees = employeeRepository.findAllActiveWithDetails(companyId);

        return allEmployees.stream()
                .sorted(Comparator.comparing(Employee::getFullName))
                .map(e -> {
                    List<Attendance> empAtt = byEmployee.getOrDefault(e.getId(), List.of());
                    Map<LocalDate, AttendanceStatus> dailyStatus = empAtt.stream()
                            .collect(Collectors.toMap(Attendance::getAttendanceDate, Attendance::getStatus));

                    int v = 0, a = 0, s = 0, i = 0, c = 0;
                    BigDecimal hours = BigDecimal.ZERO;
                    for (Attendance att : empAtt) {
                        switch (att.getStatus()) {
                            case V -> v++;
                            case A -> a++;
                            case S -> s++;
                            case I -> i++;
                            case C -> c++;
                        }
                        if (att.getTotalWorkHours() != null) hours = hours.add(att.getTotalWorkHours());
                    }

                    return DailyAttendanceRow.builder()
                            .employeeId(e.getId())
                            .employeeNumber(e.getEmployeeNumber())
                            .fullName(e.getFullName())
                            .departmentName(e.getDepartment() != null ? e.getDepartment().getName() : null)
                            .dailyStatus(dailyStatus)
                            .totalV(v).totalA(a).totalS(s).totalI(i).totalC(c)
                            .totalWorkHours(hours)
                            .build();
                })
                .toList();
    }

    private MonthlySummaryResponse buildSummary(Employee e, List<Attendance> attendances, String monthLabel) {
        int v = 0, a = 0, s = 0, i = 0, c = 0;
        BigDecimal hours = BigDecimal.ZERO;
        for (Attendance att : attendances) {
            switch (att.getStatus()) {
                case V -> v++;
                case A -> a++;
                case S -> s++;
                case I -> i++;
                case C -> c++;
            }
            if (att.getTotalWorkHours() != null) hours = hours.add(att.getTotalWorkHours());
        }
        return MonthlySummaryResponse.builder()
                .employeeId(e.getId())
                .employeeNumber(e.getEmployeeNumber())
                .fullName(e.getFullName())
                .departmentName(e.getDepartment() != null ? e.getDepartment().getName() : null)
                .month(monthLabel)
                .totalV(v).totalA(a).totalS(s).totalI(i).totalC(c)
                .totalWorkHours(hours)
                .build();
    }

    // ── POI Helpers ───────────────────────────────────────────────────────────

    private void setCell(Row row, int col, Object value, CellStyle style) {
        Cell cell = row.createCell(col);
        if (value instanceof String s)       cell.setCellValue(s);
        else if (value instanceof Integer n) cell.setCellValue(n);
        else if (value instanceof Double d)  cell.setCellValue(d);
        cell.setCellStyle(style);
    }

    private XSSFCellStyle titleStyle(XSSFWorkbook wb) {
        XSSFCellStyle style = wb.createCellStyle();
        XSSFFont font = wb.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 14);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }

    private XSSFCellStyle headerStyle(XSSFWorkbook wb, String hexBg, boolean center) {
        XSSFCellStyle style = wb.createCellStyle();
        style.setFillForegroundColor(new XSSFColor(hexToBytes(hexBg), null));
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        XSSFFont font = wb.createFont();
        font.setBold(true);
        style.setFont(font);
        if (center) style.setAlignment(HorizontalAlignment.CENTER);
        setBorder(style);
        return style;
    }

    private XSSFCellStyle dataStyle(XSSFWorkbook wb, String hexBg, String hexFg) {
        XSSFCellStyle style = wb.createCellStyle();
        style.setFillForegroundColor(new XSSFColor(hexToBytes(hexBg), null));
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        XSSFFont font = wb.createFont();
        font.setColor(new XSSFColor(hexToBytes(hexFg), null));
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        setBorder(style);
        return style;
    }

    private void setBorder(XSSFCellStyle style) {
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
    }

    private byte[] hexToBytes(String hex) {
        return new byte[]{
                (byte) Integer.parseInt(hex.substring(0, 2), 16),
                (byte) Integer.parseInt(hex.substring(2, 4), 16),
                (byte) Integer.parseInt(hex.substring(4, 6), 16)
        };
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n"))
            return "\"" + value.replace("\"", "\"\"") + "\"";
        return value;
    }
}
