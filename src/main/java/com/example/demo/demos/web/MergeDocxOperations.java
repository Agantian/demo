package com.example.demo.demos.web;


import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.xwpf.usermodel.*;
import org.docx4j.Docx4J;
import org.docx4j.convert.out.FOSettings;
import org.docx4j.fonts.IdentityPlusMapper;
import org.docx4j.fonts.PhysicalFont;
import org.docx4j.fonts.PhysicalFonts;
import org.docx4j.openpackaging.exceptions.Docx4JException;
import org.docx4j.openpackaging.packages.WordprocessingMLPackage;
import org.openxmlformats.schemas.drawingml.x2006.main.CTBlip;
import org.openxmlformats.schemas.drawingml.x2006.main.CTBlipFillProperties;
import org.openxmlformats.schemas.drawingml.x2006.picture.CTPicture;

import java.io.*;
import java.util.List;

public class MergeDocxOperations {
    public static void main22(String[] args) {
        String inputFilePath = "C:\\test\\fabric.docx";
        String outputFilePath = "C:\\test\\output22.pdf";
        String oldImageName = "image10.jpeg";
        String newImagePath = "C:\\test\\2.png";

        try (FileInputStream fis = new FileInputStream(inputFilePath);
             XWPFDocument document = new XWPFDocument(fis);
             FileOutputStream fos = new FileOutputStream(outputFilePath)) {
            // 替换文本
            replaceTextInDocument(document, "Report123", "jun.20 2025");
            // 替换图片
            replaceImageInDocument(document, oldImageName, newImagePath);

            // 保存修改后的文档
            document.write(fos);
            System.out.println("文档保存完成: " + outputFilePath);

        } catch (IOException | InvalidFormatException e) {
            System.err.println("处理文档时出错: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void main1(String[] args) {
        String inputFilePath = "C:\\test\\fabric.docx";
        String outputFilePath = "C:\\test\\output22.pdf";
        String oldImageName = "image10.jpeg";
        String newImagePath = "C:\\test\\2.png";

        // 临时DOCX文件路径（用于保存修改后的内容）
        String tempDocxPath = "C:\\test\\temp_modified.docx";

        try (FileInputStream fis = new FileInputStream(inputFilePath);
             XWPFDocument document = new XWPFDocument(fis);
             FileOutputStream tempFos = new FileOutputStream(tempDocxPath)) {

            // 1. 替换文本和图片
            replaceTextInDocument(document, "Report123", "jun.20 2025");
            replaceImageInDocument(document, oldImageName, newImagePath);

            // 2. 保存修改后的临时DOCX
            document.write(tempFos);
            System.out.println("临时文档保存完成: " + tempDocxPath);

            // 3. 将临时DOCX转换为PDF
            convertDocxToPdf(tempDocxPath, outputFilePath);
            System.out.println("PDF生成完成: " + outputFilePath);

        } catch (IOException | InvalidFormatException | Docx4JException e) {
            System.err.println("处理文档时出错: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            // 4. 删除临时文件（可选）
            /*java.io.File tempFile = new java.io.File(tempDocxPath);
            if (tempFile.exists()) {
                tempFile.delete();
            }*/
        }
    }

    public static void main(String[] args) {
        String inputFilePath = "C:\\test\\fabric.docx";
        String outputFilePath = "C:\\test\\output22.pdf";
        String oldImageName = "image10.jpeg";
        String newImagePath = "C:\\test\\2.png";

        // 临时DOCX文件路径（用于保存修改后的内容）
        String tempDocxPath = "C:\\test\\temp_modified.docx";

        try {
            convertDocxToPdf(tempDocxPath, outputFilePath);
            System.out.println("PDF生成完成: " + outputFilePath);
        } catch (IOException | InvalidFormatException | Docx4JException e) {
            System.err.println("处理文档时出错: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            // 4. 删除临时文件（可选）
            /*java.io.File tempFile = new java.io.File(tempDocxPath);
            if (tempFile.exists()) {
                tempFile.delete();
            }*/
        }
    }

    public static void convertDocxToPdf(String docxPath, String pdfPath) throws Exception {
       /* // 加载 Word 文件
        WordprocessingMLPackage wordMLPackage = WordprocessingMLPackage.load(new File(docxPath));
        // 创建 PDF 输出流
        FileOutputStream os = new FileOutputStream(pdfPath);

        // 转换为 PDF
        Docx4J.toPDF(wordMLPackage, os);

        // 关闭流
        os.close();*/

        // 加载 Word 文档
        WordprocessingMLPackage wordMLPackage = WordprocessingMLPackage.load(new File(docxPath));

        // 配置字体映射（解决中文乱码和格式变形）
        IdentityPlusMapper fontMapper = new IdentityPlusMapper();
        // 注册系统字体目录（根据系统调整路径）
        //PhysicalFonts.addPhysicalFonts("C:/Windows/Fonts/"); // Windows
        // PhysicalFonts.addPhysicalFonts("/usr/share/fonts/"); // Linux
        // PhysicalFonts.addPhysicalFonts("/Library/Fonts/"); // Mac

        // 手动映射常用中文字体（确保文档中使用的字体已安装）
        PhysicalFont simsun = PhysicalFonts.get("SimSun"); // 宋体
        if (simsun != null) {
            fontMapper.put("宋体", simsun);
            fontMapper.put("SimSun", simsun);
        }
        PhysicalFont microsoftYaHei = PhysicalFonts.get("Microsoft YaHei"); // 微软雅黑
        if (microsoftYaHei != null) {
            fontMapper.put("微软雅黑", microsoftYaHei);
            fontMapper.put("Microsoft YaHei", microsoftYaHei);
        }
        wordMLPackage.setFontMapper(fontMapper);

        // 配置 PDF 转换参数
        FOSettings foSettings = Docx4J.createFOSettings();
        foSettings.setWmlPackage(wordMLPackage);
        foSettings.setApacheFopMime("application/pdf"); // 指定输出为 PDF
        //foSettings.setTableColumnsAdaptive(true); // 自适应表格列宽，减少变形
        //foSettings.getProperties().put(AbstractFOExporter.PROPERTY_TABLE_COLUMNS_ADAPTIVE, true);

        // 执行转换（8.3.10版本使用正确的方法调用）
        try (FileOutputStream os = new FileOutputStream(pdfPath)) {
            // 8.3.x版本使用此方法传入FOSettings
            //Docx4J.toPDF(foSettings, os);

            //Docx4J.toPDF(wordMLPackage, os, Docx4J., foSettings);
        } finally {
            if (wordMLPackage != null) {

            }
        }

    }



    // DOCX转PDF方法
    /*private static void convertDocxToPdf(String inputDocxPath, String outputPdfPath)
            throws Docx4JException, IOException {

        // 使用 File 而不是 InputStream
        File docxFile = new File(inputDocxPath);

        // 添加额外的异常处理
        try {
            WordprocessingMLPackage wordMLPackage = WordprocessingMLPackage.load(docxFile);
            OutputStream outputStream = new FileOutputStream(outputPdfPath);
            Docx4J.toPDF(wordMLPackage, outputStream);

        } catch (Docx4JException e) {
            // 尝试备选加载方法
            try (InputStream is = new FileInputStream(docxFile)) {
                WordprocessingMLPackage wordMLPackage = WordprocessingMLPackage.load(is);
                OutputStream outputStream = new FileOutputStream(outputPdfPath);
                Docx4J.toPDF(wordMLPackage, outputStream);
            }
        }
    }*/



    public static void replaceTextInDocument(XWPFDocument document, String reportNo, String date) {
      //2025-06-20 转成 Jun.20,2025
        date = date.replace("-", ".");
        date = date.replaceFirst("(\\d{4})\\.(\\d{2})\\.(\\d{2})", "$2.$3,$1");
        System.out.println("转换后的日期: " + date);
        // 遍历所有段落
        for (XWPFParagraph paragraph : document.getParagraphs()) {
            // 遍历段落中的所有 Run
            for (XWPFRun run : paragraph.getRuns()) {
                String text = run.getText(0);
                if (text != null && text.contains("#R#")) {
                    System.out.println("找到文本： " + text);
                    text = text.replace("#R#", reportNo);
                    run.setText(text, 0);
                }
                if (text != null && text.contains("#D#")) {
                    text = text.replace("#D#", date);
                    run.setText(text, 0);
                }
            }
        }
    }

    public static void replaceImageInDocument(XWPFDocument document, String oldImageName, String newImagePath) throws IOException, InvalidFormatException {
        // 获取文档中所有图片
        List<XWPFPictureData> allPictures = document.getAllPictures();
        System.out.println("文档中找到的图片数量: " + allPictures.size());

        // 打印所有图片信息用于调试
        for (XWPFPictureData picture : allPictures) {
            System.out.println("图片名称: " + picture.getFileName() +
                    ", 类型: " + picture.getPictureType() +
                    ", 大小: " + picture.getData().length + " bytes");
        }

        // 查找并替换特定图片
        boolean found = false;
        for (XWPFPictureData picture : allPictures) {
            String pictureName = picture.getFileName();

            if (oldImageName.equals(pictureName)) {
                System.out.println("\n找到匹配图片: " + pictureName);
                found = true;

                // 读取新图片数据
                byte[] newImageData = null;
                if(newImagePath.startsWith("http://") || newImagePath.startsWith("https://")) {
                    newImageData = readNewImageNew(newImagePath);
                }else {
                    newImageData = readNewImage(newImagePath);
                }
                System.out.println("新图片大小: " + newImageData.length + " bytes");

                // 替换图片数据
                replaceImageData(document, picture, newImageData);
                break;
            }
        }

        if (!found) {
            System.out.println("未找到名为 " + oldImageName + " 的图片");
        }
    }

    private static byte[] readNewImage(String imagePath) throws IOException {
        try (FileInputStream fis = new FileInputStream(imagePath)) {
            byte[] buffer = new byte[fis.available()];
            fis.read(buffer);
            return buffer;
        }
    }

    private static byte[] readNewImageNew(String url) throws IOException {
        // 创建 URL 对象
        java.net.URL imageUrl = new java.net.URL(url);
        java.net.HttpURLConnection connection = null;
        java.io.InputStream inputStream = null;
        java.io.ByteArrayOutputStream outputStream = null;
        try {
            // 打开 HTTP 连接
            connection = (java.net.HttpURLConnection) imageUrl.openConnection();
            connection.setRequestMethod("GET");
            // 获取输入流
            inputStream = connection.getInputStream();
            // 使用 ByteArrayOutputStream 存储图片数据
            outputStream = new java.io.ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            // 将输出流中的数据转换为字节数组
            return outputStream.toByteArray();
        } finally {
            // 手动关闭资源
            if (outputStream != null) {
                try {
                    outputStream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private static void replaceImageData(XWPFDocument document, XWPFPictureData oldPicture,
                                         byte[] newImageData) throws InvalidFormatException {
        // 获取旧图片的关系ID
        String relationId = document.getRelationId(oldPicture);
        System.out.println("旧图片关系ID: " + relationId);

        // 添加新图片并获取新关系ID
        String newRelationId = document.addPictureData(newImageData, XWPFDocument.PICTURE_TYPE_PNG);
        System.out.println("新图片关系ID: " + newRelationId);

        // 1. 检查普通段落中的图片
        checkParagraphsForImages(document, relationId, newRelationId);

        // 2. 检查表格中的图片
        checkTablesForImages(document, relationId, newRelationId);

        // 3. 检查页眉中的图片
        checkHeadersForImages(document, relationId, newRelationId);

        // 4. 检查页脚中的图片
        checkFootersForImages(document, relationId, newRelationId);
    }

    private static void checkParagraphsForImages(XWPFDocument document, String oldRelationId, String newRelationId) {
        System.out.println("\n检查段落中的图片引用...");
        for (XWPFParagraph paragraph : document.getParagraphs()) {
            checkRunsForImages(paragraph.getRuns(), oldRelationId, newRelationId);
        }
    }

    private static void checkTablesForImages(XWPFDocument document, String oldRelationId, String newRelationId) {
        System.out.println("\n检查表格中的图片引用...");
        for (XWPFTable table : document.getTables()) {
            for (XWPFTableRow row : table.getRows()) {
                for (XWPFTableCell cell : row.getTableCells()) {
                    for (XWPFParagraph paragraph : cell.getParagraphs()) {
                        checkRunsForImages(paragraph.getRuns(), oldRelationId, newRelationId);
                    }
                }
            }
        }
    }

    private static void checkHeadersForImages(XWPFDocument document, String oldRelationId, String newRelationId) {
        System.out.println("\n检查页眉中的图片引用...");
        for (XWPFHeader header : document.getHeaderList()) {
            for (XWPFParagraph paragraph : header.getParagraphs()) {
                checkRunsForImages(paragraph.getRuns(), oldRelationId, newRelationId);
            }
        }
    }

    private static void checkFootersForImages(XWPFDocument document, String oldRelationId, String newRelationId) {
        System.out.println("\n检查页脚中的图片引用...");
        for (XWPFFooter footer : document.getFooterList()) {
            for (XWPFParagraph paragraph : footer.getParagraphs()) {
                checkRunsForImages(paragraph.getRuns(), oldRelationId, newRelationId);
            }
        }
    }

    private static void checkRunsForImages(List<XWPFRun> runs, String oldRelationId, String newRelationId) {
        for (XWPFRun run : runs) {
            for (XWPFPicture picture : run.getEmbeddedPictures()) {
                CTPicture ctPicture = picture.getCTPicture();

                // 方法1：标准方式获取 BlipFill
                CTBlipFillProperties blipFill = null;
                if (ctPicture.getSpPr() != null) {
                    blipFill = ctPicture.getSpPr().getBlipFill();
                }

                // 方法2：备用方式获取 BlipFill (POI 4.1.0兼容)
                if (blipFill == null) {
                    System.out.println("标准方式获取BlipFill失败，尝试备用方式...");
                    // 使用POI 4.1.0兼容的方法遍历子元素
                    if (ctPicture.getSpPr() != null && ctPicture.getSpPr().isSetBlipFill()) {
                        blipFill = ctPicture.getSpPr().getBlipFill();
                    }
                }

                // 方法3：直接XML操作 (最后手段)
                if (blipFill == null) {
                    System.out.println("无法通过API获取BlipFill，尝试XML操作...");
                    try {
                        // 获取XML字符串表示
                        String xml = ctPicture.toString();
                        if (xml.contains("blipFill") && xml.contains(oldRelationId)) {
                            System.out.println("在XML中找到关系ID，直接替换...");
                            xml = xml.replace("r:embed=\"" + oldRelationId + "\"",
                                    "r:embed=\"" + newRelationId + "\"");
                            // 重新解析修改后的XML
                            CTPicture newPicture = CTPicture.Factory.parse(xml);
                            ctPicture.set(newPicture);
                            System.out.println("XML替换成功");
                            continue; // 已处理，跳过后续检查
                        }
                    } catch (Exception e) {
                        System.err.println("XML操作失败: " + e.getMessage());
                    }
                }

                // 正常处理流程
                if (blipFill != null) {
                    CTBlip blip = blipFill.getBlip();
                    if (blip != null) {
                        System.out.println("找到图片引用，当前关系ID: " + blip.getEmbed());
                        if (oldRelationId.equals(blip.getEmbed())) {
                            System.out.println("匹配到旧关系ID，准备替换...");
                            blip.setEmbed(newRelationId);
                            System.out.println("已更新引用到新关系ID: " + newRelationId);
                        }
                    }
                } else {
                    System.out.println("警告：无法获取图片的BlipFill属性");
                }
            }
        }
    }
}
