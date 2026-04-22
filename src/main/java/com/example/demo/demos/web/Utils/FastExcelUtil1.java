package com.example.demo.demos.web.Utils;

//import com.github.pjfanning.xlsx.StreamingReader;
import org.apache.poi.ss.usermodel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.util.*;
import java.util.function.Consumer;

/**
 * FastExcel 工具类 - 基于 xlsx-streamer 实现高效 Excel 处理
 */
public class FastExcelUtil1 {
    private static final Logger logger = LoggerFactory.getLogger(FastExcelUtil1.class);
    private static final int DEFAULT_ROW_CACHE_SIZE = 100;
    private static final int DEFAULT_BUFFER_SIZE = 4096;

    /**
     * 私有构造函数，防止实例化
     */
    private FastExcelUtil1() {}

    /**
     * 读取 Excel 文件（适用于大数据量）
     * @param filePath 文件路径
     * @param sheetIndex 工作表索引
     * @param rowProcessor 行处理器
     */
    public static void readExcel(String filePath, int sheetIndex, Consumer<List<Object>> rowProcessor) {
        try (InputStream is = new FileInputStream(filePath)) {
            //readExcel(is, sheetIndex, DEFAULT_ROW_CACHE_SIZE, DEFAULT_BUFFER_SIZE, rowProcessor);
        } catch (IOException e) {
            logger.error("读取 Excel 文件失败", e);
            throw new RuntimeException("读取 Excel 文件失败", e);
        }
    }

    /**
     * 读取 Excel 文件（适用于大数据量）
     * @param inputStream 输入流
     * @param sheetIndex 工作表索引
     * @param rowCacheSize 行缓存大小
     * @param bufferSize 缓冲区大小
     * @param rowProcessor 行处理器
     */
//    public static void readExcel(InputStream inputStream, int sheetIndex, int rowCacheSize, int bufferSize,
//                                 Consumer<List<Object>> rowProcessor) {
//        try (Workbook workbook = StreamingReader.builder()
//                .rowCacheSize(rowCacheSize)
//                .bufferSize(bufferSize)
//                .open(inputStream)) {
//
//            Sheet sheet = workbook.getSheetAt(sheetIndex);
//            Iterator<Row> rowIterator = sheet.iterator();
//
//            // 跳过表头（如果需要）
//            if (sheet.getFirstRowNum() == 0 && rowIterator.hasNext()) {
//                rowIterator.next(); // 跳过表头行
//            }
//
//            while (rowIterator.hasNext()) {
//                Row row = rowIterator.next();
//                List<Object> rowData = new ArrayList<>();
//
//                for (int i = 0; i <= row.getLastCellNum(); i++) {
//                    Cell cell = row.getCell(i, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
//                    rowData.add(getCellValue(cell));
//                }
//
//                rowProcessor.accept(rowData);
//            }
//        } catch (Exception e) {
//            logger.error("解析 Excel 文件失败", e);
//            throw new RuntimeException("解析 Excel 文件失败", e);
//        }
//    }

    /**
     * 获取单元格值
     * @param cell 单元格
     * @return 单元格值
     */
    private static Object getCellValue(Cell cell) {
        if (cell == null) {
            return null;
        }

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue();
                } else {
                    return cell.getNumericCellValue();
                }
            case BOOLEAN:
                return cell.getBooleanCellValue();
            case FORMULA:
                return cell.getCellFormula();
            default:
                return null;
        }
    }

    /**
     * 写入 Excel 文件（适用于大数据量）
     * @param filePath 文件路径
     * @param sheetName 工作表名称
     * @param headers 表头
     * @param dataProvider 数据提供者
     */
    public static void writeExcel(String filePath, String sheetName, List<String> headers,
                                  DataProvider<List<Object>> dataProvider) {
        try (OutputStream os = new FileOutputStream(filePath)) {
            writeExcel(os, sheetName, headers, dataProvider);
        } catch (IOException e) {
            logger.error("写入 Excel 文件失败", e);
            throw new RuntimeException("写入 Excel 文件失败", e);
        }
    }

    /**
     * 写入 Excel 文件（适用于大数据量）
     * @param outputStream 输出流
     * @param sheetName 工作表名称
     * @param headers 表头
     * @param dataProvider 数据提供者
     */
    public static void writeExcel(OutputStream outputStream, String sheetName, List<String> headers,
                                  DataProvider<List<Object>> dataProvider) {
        try (Workbook workbook = new org.apache.poi.xssf.streaming.SXSSFWorkbook(100)) {
            Sheet sheet = workbook.createSheet(sheetName);

            // 创建表头行
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.size(); i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers.get(i));
            }

            // 写入数据
            int rowNum = 1;
            List<List<Object>> batchData;

            while ((batchData = Collections.singletonList(dataProvider.provide())) != null && !batchData.isEmpty()) {
                for (List<Object> rowData : batchData) {
                    Row row = sheet.createRow(rowNum++);
                    for (int i = 0; i < rowData.size(); i++) {
                        Cell cell = row.createCell(i);
                        Object value = rowData.get(i);

                        if (value == null) {
                            cell.setCellType(CellType.BLANK);
                        } else if (value instanceof String) {
                            cell.setCellValue((String) value);
                        } else if (value instanceof Number) {
                            cell.setCellValue(((Number) value).doubleValue());
                        } else if (value instanceof Boolean) {
                            cell.setCellValue((Boolean) value);
                        } else if (value instanceof Date) {
                            cell.setCellValue((Date) value);
                        } else {
                            cell.setCellValue(value.toString());
                        }
                    }
                }
            }

            workbook.write(outputStream);
        } catch (Exception e) {
            logger.error("写入 Excel 文件失败", e);
            throw new RuntimeException("写入 Excel 文件失败", e);
        }
    }

    /**
     * 数据提供者接口
     * @param <T> 数据类型
     */
    @FunctionalInterface
    public interface DataProvider<T> {
        /**
         * 提供一批数据
         * @return 数据列表
         */
        T provide();
    }
}