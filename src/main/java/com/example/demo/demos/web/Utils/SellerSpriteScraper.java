package com.example.demo.demos.web.Utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * SellerSprite 数据爬虫 - Java 8 兼容版本
 * 使用 HttpURLConnection 实现
 */
public class SellerSpriteScraper {

    private static final Logger logger = LoggerFactory.getLogger(SellerSpriteScraper.class);

    private static final String BASE_URL = "https://www.sellersprite.com";
    private final ObjectMapper objectMapper;
    private String authToken;
    private Map<String, String> cookies;

    public SellerSpriteScraper() {
        this.objectMapper = new ObjectMapper();
        this.cookies = new HashMap<>();
    }

    /**
     * 设置认证令牌
     */
    public void setAuthToken(String token) {
        this.authToken = token;
    }

    /**
     * 设置 Cookie
     */
    public void setCookies(Map<String, String> cookies) {
        this.cookies = cookies;
    }

    /**
     * 爬取竞争对手数据
     *
     * @param market 市场代码（IN=印度, US=美国）
     * @param page 页码（从1开始）
     * @param size 每页数量
     * @return JSON响应数据
     */
    public JsonNode scrapeCompetitorData(String market, int page, int size) throws IOException {
        String urlString = buildUrl(market, page, size);
        logger.info("开始爬取数据: {}", urlString);

        URL url = new URL(urlString);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();

        try {
            // 设置请求方法和超时
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(30000);
            connection.setReadTimeout(30000);

            // 设置请求头
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36");
            connection.setRequestProperty("Accept", "application/json, text/plain, */*");
            connection.setRequestProperty("Accept-Language", "zh-CN,zh;q=0.9,en;q=0.8");
            connection.setRequestProperty("Referer", "https://www.sellersprite.com/");
            connection.setRequestProperty("Origin", "https://www.sellersprite.com");

            // 添加认证令牌
            if (authToken != null && !authToken.isEmpty()) {
                connection.setRequestProperty("Authorization", "Bearer " + authToken);
            }

            // 添加 Cookie
            if (!cookies.isEmpty()) {
                connection.setRequestProperty("Cookie", buildCookieHeader());
            }

            // 发送请求
            int responseCode = connection.getResponseCode();
            logger.info("响应状态码: {}", responseCode);

            if (responseCode == HttpURLConnection.HTTP_OK) {
                // 读取响应
                BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), "UTF-8")
                );
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                // 解析 JSON
                JsonNode jsonNode = objectMapper.readTree(response.toString());
                logger.info("数据爬取成功");
                return jsonNode;

            } else if (responseCode == HttpURLConnection.HTTP_UNAUTHORIZED ||
                       responseCode == HttpURLConnection.HTTP_FORBIDDEN) {
                logger.error("认证失败: 状态码 {}", responseCode);
                throw new IOException("认证失败，请检查登录状态。状态码: " + responseCode);

            } else {
                // 读取错误响应
                BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getErrorStream(), "UTF-8")
                );
                StringBuilder errorResponse = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    errorResponse.append(line);
                }
                reader.close();

                logger.error("请求失败: 状态码={}, 响应={}", responseCode, errorResponse);
                throw new IOException("请求失败，状态码: " + responseCode);
            }

        } finally {
            connection.disconnect();
        }
    }

    /**
     * 构建请求 URL
     */
    private String buildUrl(String market, int page, int size) {
        try {
            return String.format(
                "%s/v3/competitor-lookup?market=%s&monthName=bsr_sales_nearly&asins=[]&page=%d&nodeIdPaths=[]&symbolFlag=true&size=%d&order[field]=amz_unit&order[desc]=true&lowPrice=N",
                BASE_URL,
                URLEncoder.encode(market, "UTF-8"),
                page,
                size
            );
        } catch (Exception e) {
            throw new RuntimeException("URL 构建失败", e);
        }
    }

    /**
     * 构建 Cookie 请求头
     */
    private String buildCookieHeader() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : cookies.entrySet()) {
            if (sb.length() > 0) {
                sb.append("; ");
            }
            sb.append(entry.getKey()).append("=").append(entry.getValue());
        }
        return sb.toString();
    }

    /**
     * 解析竞争对手列表
     *
     * @param jsonNode JSON响应
     * @return 解析后的数据列表
     */
    public List<Map<String, Object>> parseCompetitorList(JsonNode jsonNode) {
        List<Map<String, Object>> results = new ArrayList<>();

        try {
            // 打印完整的 JSON 结构用于调试
            logger.info("JSON 响应结构: {}", jsonNode.toPrettyString());

            // 检查响应结构
            if (!jsonNode.has("data")) {
                logger.warn("响应中没有 data 字段，实际字段: {}", jsonNode.fieldNames());
                // 尝试直接解析根节点
                if (jsonNode.isArray()) {
                    logger.info("根节点是数组，尝试直接解析");
                    return parseArrayNode(jsonNode);
                }
                return results;
            }

            JsonNode dataNode = jsonNode.path("data");

            // 检查 data 字段的结构
            if (dataNode.has("list")) {
                JsonNode listNode = dataNode.path("list");
                if (listNode.isArray()) {
                    return parseArrayNode(listNode);
                }
            } else if (dataNode.isArray()) {
                // data 本身就是数组
                return parseArrayNode(dataNode);
            }

            logger.warn("无法找到数组数据，data 节点结构: {}", dataNode.toString());

        } catch (Exception e) {
            logger.error("解析数据时出错", e);
        }

        return results;
    }

    /**
     * 解析数组节点
     */
    private List<Map<String, Object>> parseArrayNode(JsonNode arrayNode) {
        List<Map<String, Object>> results = new ArrayList<>();

        // 遍历每个商品
        for (JsonNode item : arrayNode) {
            Map<String, Object> competitor = new HashMap<>();

            // 提取所有字段（动态解析）
            item.fields().forEachRemaining(entry -> {
                String key = entry.getKey();
                JsonNode value = entry.getValue();

                if (value.isNumber()) {
                    if (value.isInt() || value.isLong()) {
                        competitor.put(key, value.asInt());
                    } else {
                        competitor.put(key, value.asDouble());
                    }
                } else if (value.isTextual()) {
                    competitor.put(key, value.asText());
                } else if (value.isBoolean()) {
                    competitor.put(key, value.asBoolean());
                } else {
                    competitor.put(key, value.toString());
                }
            });

            // 额外处理常用字段映射
            if (!competitor.containsKey("sales") && competitor.containsKey("amz_unit")) {
                competitor.put("sales", competitor.get("amz_unit"));
            }

            results.add(competitor);
        }

        logger.info("成功解析 {} 条商品数据", results.size());
        return results;
    }

    /**
     * 安全获取文本值
     */
    private String getTextValue(JsonNode node, String fieldName) {
        return node.has(fieldName) && !node.get(fieldName).isNull()
            ? node.get(fieldName).asText()
            : "";
    }

    /**
     * 安全获取整数值
     */
    private int getIntValue(JsonNode node, String fieldName) {
        return node.has(fieldName) && !node.get(fieldName).isNull()
            ? node.get(fieldName).asInt()
            : 0;
    }

    /**
     * 安全获取浮点数值
     */
    private double getDoubleValue(JsonNode node, String fieldName) {
        return node.has(fieldName) && !node.get(fieldName).isNull()
            ? node.get(fieldName).asDouble()
            : 0.0;
    }

    /**
     * 批量爬取多页数据
     *
     * @param market 市场代码
     * @param startPage 起始页
     * @param endPage 结束页
     * @param pageSize 每页数量
     * @return 所有数据
     */
    public List<Map<String, Object>> scrapeMultiplePages(String market, int startPage, int endPage, int pageSize) {
        List<Map<String, Object>> allData = new ArrayList<>();

        for (int page = startPage; page <= endPage; page++) {
            try {
                logger.info("正在爬取第 {} 页", page);

                JsonNode jsonData = scrapeCompetitorData(market, page, pageSize);
                List<Map<String, Object>> pageData = parseCompetitorList(jsonData);
                allData.addAll(pageData);

                // 避免请求过快，延迟1-2秒
                Thread.sleep(1500);

            } catch (Exception e) {
                logger.error("爬取第 {} 页失败", page, e);
            }
        }

        logger.info("总共爬取 {} 条数据", allData.size());
        return allData;
    }

    /**
     * 辅助方法：显示字段
     */
    private static void displayField(Map<String, Object> data, String fieldName, String displayName) {
        if (data.containsKey(fieldName) && data.get(fieldName) != null) {
            System.out.println("  " + displayName + ": " + data.get(fieldName));
        }
    }

    /**
     * 示例使用方法
     */
    public static void main(String[] args) {
        SellerSpriteScraper scraper = new SellerSpriteScraper();

        try {
            // 方式1: 如果网站需要登录，需要先手动登录获取Cookie
            // 打开浏览器 F12 -> Network -> 找到请求 -> 复制 Cookie
            Map<String, String> cookies = new HashMap<>();
            // cookies.put("session", "your_session_value");
            // cookies.put("token", "your_token_value");
            // scraper.setCookies(cookies);

            // 方式2: 如果有 API Token
            // scraper.setAuthToken("your_api_token");

            System.out.println("=== 开始爬取 SellerSprite 数据 ===\n");

            // 爬取单页数据：印度市场，第1页，60条数据
            JsonNode data = scraper.scrapeCompetitorData("IN", 1, 60);

            // 打印原始JSON（可选）
            System.out.println("原始响应:\n" + data.toPrettyString());
            System.out.println("\n" + new String(new char[80]).replace('\0', '=') + "\n");

            // 解析数据
            List<Map<String, Object>> competitors = scraper.parseCompetitorList(data);

            // 打印解析结果
            System.out.println("解析后的数据:\n");
            if (competitors.isEmpty()) {
                System.out.println("未解析到任何数据！请检查上面的日志信息。");
            } else {
                System.out.println("成功解析 " + competitors.size() + " 条数据\n");

                // 显示第一条数据的所有字段（用于调试）
                if (!competitors.isEmpty()) {
                    System.out.println("第一条数据包含的字段:");
                    Map<String, Object> first = competitors.get(0);
                    for (String key : first.keySet()) {
                        System.out.println("  - " + key + ": " + first.get(key));
                    }
                    System.out.println();
                }

                // 打印前5条数据
                int limit = Math.min(5, competitors.size());
                for (int i = 0; i < limit; i++) {
                    Map<String, Object> competitor = competitors.get(i);
                    System.out.printf("--- 数据 %d ---\n", i + 1);

                    // 智能显示常用字段
                    displayField(competitor, "asin", "ASIN");
                    displayField(competitor, "title", "标题");
                    displayField(competitor, "brand", "品牌");
                    displayField(competitor, "price", "价格");
                    displayField(competitor, "sales", "销量");
                    displayField(competitor, "amz_unit", "销量(amz_unit)");
                    displayField(competitor, "revenue", "收入");
                    displayField(competitor, "rating", "评分");
                    displayField(competitor, "reviews", "评论数");
                    displayField(competitor, "bsr", "BSR排名");

                    System.out.println();
                }

                if (competitors.size() > 5) {
                    System.out.println("... 还有 " + (competitors.size() - 5) + " 条数据未显示");
                }
            }

            // 示例：批量爬取多页
            // List<Map<String, Object>> allData = scraper.scrapeMultiplePages("IN", 1, 3, 60);
            // System.out.println("总共爬取: " + allData.size() + " 条数据");

        } catch (IOException e) {
            logger.error("爬取失败", e);
            System.err.println("错误: " + e.getMessage());
            System.err.println("\n注意: 如果返回401/403错误，说明需要登录。请:");
            System.err.println("1. 在浏览器登录 sellersprite.com");
            System.err.println("2. 打开开发者工具 (F12)");
            System.err.println("3. 在 Network 标签找到请求，复制 Cookie");
            System.err.println("4. 使用 scraper.setCookies() 设置Cookie");
        }
    }
}
