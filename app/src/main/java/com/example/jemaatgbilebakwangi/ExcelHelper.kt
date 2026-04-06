package com.example.jemaatgbilebakwangi

import android.content.Context
import android.os.Environment
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.File
import java.io.FileOutputStream

object ExcelHelper {

    fun exportToExcel(context: Context, data: List<Triple<String, String, String>>): String {

        val workbook = XSSFWorkbook()
        val sheet = workbook.createSheet("Kehadiran")

        // Header
        val header = sheet.createRow(0)
        header.createCell(0).setCellValue("ID Jemaat")
        header.createCell(1).setCellValue("Tanggal")
        header.createCell(2).setCellValue("Jam")

        // Data
        for ((index, item) in data.withIndex()) {
            val row = sheet.createRow(index + 1)
            row.createCell(0).setCellValue(item.first)
            row.createCell(1).setCellValue(item.second)
            row.createCell(2).setCellValue(item.third)
        }

        val fileName = "Kehadiran_${System.currentTimeMillis()}.xlsx"

        val file = File(
            context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS),
            fileName
        )

        val outputStream = FileOutputStream(file)
        workbook.write(outputStream)
        workbook.close()
        outputStream.close()

        return file.absolutePath
    }
}