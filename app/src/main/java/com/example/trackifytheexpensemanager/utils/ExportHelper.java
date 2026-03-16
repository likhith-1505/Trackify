package com.example.trackifytheexpensemanager.utils;

import android.content.Context;
import android.os.Environment;
import android.widget.Toast;

import com.example.trackifytheexpensemanager.data.model.TransactionWithCategory;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * ExportHelper - Excel export utility using Apache POI
 * 
 * Features:
 * - Exports transactions to Excel (.xlsx)
 * - Professional formatting with headers
 * - Saves to Downloads directory
 * - Indian Rupee formatting
 * 
 * @author Trackify Team
 */
public class ExportHelper {

    private static final String SHEET_NAME = "Expenses";
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault());

    /**
     * Export transactions to Excel file
     * 
     * @param context Application context
     * @param transactions List of transactions to export
     * @return File path if successful, null otherwise
     */
    public static String exportToExcel(Context context, List<TransactionWithCategory> transactions) {
        try {
            // Create workbook
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet(SHEET_NAME);

            // Create header style
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle dataStyle = createDataStyle(workbook);
            CellStyle amountStyle = createAmountStyle(workbook);

            // Create header row
            Row headerRow = sheet.createRow(0);
            String[] headers = {"Date", "Category", "Type", "Note", "Amount (₹)", "Payment Method"};
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Fill data rows
            int rowNum = 1;
            for (TransactionWithCategory txn : transactions) {
                Row row = sheet.createRow(rowNum++);

                // Date
                Cell dateCell = row.createCell(0);
                dateCell.setCellValue(dateFormat.format(new Date(txn.getTransaction().getDate())));
                dateCell.setCellStyle(dataStyle);

                // Category
                Cell categoryCell = row.createCell(1);
                categoryCell.setCellValue(txn.getCategoryName());
                categoryCell.setCellStyle(dataStyle);

                // Type
                Cell typeCell = row.createCell(2);
                typeCell.setCellValue(txn.getTransaction().getType());
                typeCell.setCellStyle(dataStyle);

                // Note
                Cell noteCell = row.createCell(3);
                String note = txn.getTransaction().getNote();
                noteCell.setCellValue(note != null ? note : "-");
                noteCell.setCellStyle(dataStyle);

                // Amount
                Cell amountCell = row.createCell(4);
                amountCell.setCellValue(txn.getTransaction().getAmount());
                amountCell.setCellStyle(amountStyle);

                // Payment Method
                Cell paymentCell = row.createCell(5);
                String payment = txn.getTransaction().getPaymentMethod();
                paymentCell.setCellValue(payment != null ? payment : "-");
                paymentCell.setCellStyle(dataStyle);
            }

            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
                // Add some extra width for better readability
                sheet.setColumnWidth(i, sheet.getColumnWidth(i) + 1000);
            }

            // Save file to Downloads directory
            String fileName = "Trackify_Expenses_" + 
                new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date()) + ".xlsx";
            
            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            File file = new File(downloadsDir, fileName);

            FileOutputStream outputStream = new FileOutputStream(file);
            workbook.write(outputStream);
            outputStream.close();
            workbook.close();

            return file.getAbsolutePath();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Create header cell style (bold, colored background)
     */
    private static CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        
        // Font
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        font.setFontHeightInPoints((short) 12);
        style.setFont(font);
        
        // Background color (Dark gray)
        style.setFillForegroundColor(IndexedColors.GREY_80_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        
        // Borders
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        
        // Alignment
        style.setAlignment(HorizontalAlignment.CENTER);
        
        return style;
    }

    /**
     * Create data cell style
     */
    private static CellStyle createDataStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        
        // Borders
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        
        // Border colors (light gray)
        style.setBottomBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setTopBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setLeftBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setRightBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
        
        return style;
    }

    /**
     * Create amount cell style (right-aligned, number format)
     */
    private static CellStyle createAmountStyle(Workbook workbook) {
        CellStyle style = createDataStyle(workbook);
        
        // Right align for numbers
        style.setAlignment(HorizontalAlignment.RIGHT);
        
        // Number format (Indian format with 2 decimals)
        style.setDataFormat(workbook.createDataFormat().getFormat("#,##0.00"));
        
        return style;
    }

    /**
     * Show toast notification about export result
     */
    public static void showExportResult(Context context, String filePath) {
        if (filePath != null) {
            Toast.makeText(context, 
                "Exported successfully!\nSaved to: " + filePath, 
                Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(context, 
                "Export failed. Please check storage permissions.", 
                Toast.LENGTH_SHORT).show();
        }
    }
}
