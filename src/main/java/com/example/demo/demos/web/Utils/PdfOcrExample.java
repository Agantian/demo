package com.example.demo.demos.web.Utils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;



public class PdfOcrExample {
    // 豆包API的基本信息
    private static final String API_BASE_URL = "https://api.doubao.com";
    private static final String API_KEY = "your_api_key_here"; // 替换为你的API密钥

    public static void main(String[] args) {
        try {
            // 调用PDF识别方法
            String pdfFilePath = "example.pdf";
            String resultJson = recognizePdf(pdfFilePath, true);

            /*// 解析并打印结果
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            Map<?, ?> resultMap = gson.fromJson(resultJson, Map.class);*/
            Map<?, ?> resultMap = new HashMap<>();


            System.out.println("识别完成，共处理 " + resultMap.get("pages") + " 页");

            // 输出第一页的文本内容
            List<?> pages = (List<?>) resultMap.get("pages");
            if (pages != null && !pages.isEmpty()) {
                Map<?, ?> firstPage = (Map<?, ?>) pages.get(0);
                System.out.println("\n第一页文本内容:");
                System.out.println(firstPage.get("text"));
            }

            // 输出识别出的表格
            List<?> tables = (List<?>) resultMap.get("tables");
            if (tables != null && !tables.isEmpty()) {
                System.out.println("\n识别出的表格:");
                for (int i = 0; i < tables.size(); i++) {
                    Map<?, ?> table = (Map<?, ?>) tables.get(i);
                    List<?> tableData = (List<?>) table.get("data");
                    System.out.println("表格 " + (i + 1) + ":");
                    for (Object row : tableData) {
                        List<?> rowData = (List<?>) row;
                        for (Object cell : rowData) {
                            System.out.print(cell + "\t");
                        }
                        System.out.println();
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("处理过程中发生错误: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 调用豆包API识别PDF文件内容
     *
     * @param pdfFilePath  PDF文件路径
     * @param ocrEnabled   是否启用OCR识别（针对扫描版PDF）
     * @return             API返回的识别结果JSON字符串
     * @throws IOException 异常
     */
    public static String recognizePdf(String pdfFilePath, boolean ocrEnabled) throws IOException {
        // 读取PDF文件并转换为Base64编码
        File file = new File(pdfFilePath);
        byte[] fileContent = new byte[(int) file.length()];
        try (FileInputStream fis = new FileInputStream(file)) {
            fis.read(fileContent);
        }
        String pdfBase64 = Base64.getEncoder().encodeToString(fileContent);

        // 构建请求JSON
        String requestJson = String.format(
                "{\"pdf_data\":\"%s\",\"enable_ocr\":%b,\"extract_tables\":true,\"max_pages\":10}",
                pdfBase64, ocrEnabled
        );

        // 发送HTTP请求
        URL url = new URL(API_BASE_URL + "/document/recognize");
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setRequestProperty("Authorization", "Bearer " + API_KEY);
        connection.setDoOutput(true);

        // 写入请求体
        try (java.io.OutputStream os = connection.getOutputStream()) {
            byte[] input = requestJson.getBytes("utf-8");
            os.write(input, 0, input.length);
        }

        // 读取响应
        int responseCode = connection.getResponseCode();
        if (responseCode == HttpURLConnection.HTTP_OK) {
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), "utf-8"))) {
                StringBuilder response = new StringBuilder();
                String responseLine;
                while ((responseLine = br.readLine()) != null) {
                    response.append(responseLine.trim());
                }
                return response.toString();
            }
        } else {
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(connection.getErrorStream(), "utf-8"))) {
                StringBuilder response = new StringBuilder();
                String responseLine;
                while ((responseLine = br.readLine()) != null) {
                    response.append(responseLine.trim());
                }
                throw new IOException("API请求失败: " + responseCode + ", " + response.toString());
            }
        }
    }
}