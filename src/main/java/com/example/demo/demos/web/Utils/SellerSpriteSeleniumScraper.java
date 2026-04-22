package com.example.demo.demos.web.Utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.openqa.selenium.By;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.*;

/**
 * SellerSprite 爬虫 - Selenium 版本
 * 适用于需要浏览器登录或执行JavaScript的场景
 */
public class SellerSpriteSeleniumScraper {

    private static final Logger logger = LoggerFactory.getLogger(SellerSpriteSeleniumScraper.class);

    private static final String BASE_URL = "https://www.sellersprite.com";
    private WebDriver driver;
    private ObjectMapper objectMapper;
    private boolean isLoggedIn = false;

    static {
        // 设置 ChromeDriver 路径
        System.setProperty("webdriver.chrome.driver",
            "D:/code/java/demo/chrome/chromedriver/chromedriver.exe");
    }

    public SellerSpriteSeleniumScraper() {
        this.objectMapper = new ObjectMapper();
    }

    /**
     * 初始化浏览器
     *
     * @param headless 是否使用无头模式
     */
    public void initBrowser(boolean headless) {
        ChromeOptions options = new ChromeOptions();

        if (headless) {
            options.addArguments("--headless");  // 无头模式
        }

        options.addArguments("--start-maximized");
        options.addArguments("--disable-blink-features=AutomationControlled");  // 防检测
        options.addArguments("--user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
        options.addArguments("--disable-gpu");
        options.addArguments("--no-sandbox");

        // 禁用自动化标志
        options.setExperimentalOption("excludeSwitches", Collections.singletonList("enable-automation"));
        options.setExperimentalOption("useAutomationExtension", false);

        this.driver = new ChromeDriver(options);
        logger.info("浏览器初始化完成 (headless={})", headless);
    }

    /**
     * 手动登录（打开登录页面，等待用户手动登录）
     *
     * @param waitSeconds 等待登录的最长时间（秒）
     */
    public void loginManually(int waitSeconds) throws InterruptedException {
        if (driver == null) {
            initBrowser(false);  // 非无头模式，方便用户登录
        }

        logger.info("打开登录页面，请在 {} 秒内完成登录...", waitSeconds);
        driver.get(BASE_URL + "/cn/w/user/login");

        // 等待用户登录
        WebDriverWait wait = new WebDriverWait(driver, waitSeconds);

        try {
            // 等待登录后跳转（URL 不再包含 login）
            wait.until(driver -> !driver.getCurrentUrl().contains("/login"));
            isLoggedIn = true;
            logger.info("登录成功！当前URL: {}", driver.getCurrentUrl());
        } catch (Exception e) {
            logger.warn("未检测到登录完成，可能仍在登录页。当前URL: {}", driver.getCurrentUrl());
        }
    }

    /**
     * 使用保存的 Cookie 登录
     *
     * @param cookies Cookie Map
     */
    public void loginWithCookies(Map<String, String> cookies) {
        if (driver == null) {
            initBrowser(true);  // 使用无头模式
        }

        driver.get(BASE_URL);

        // 添加 Cookie
        for (Map.Entry<String, String> entry : cookies.entrySet()) {
            Cookie cookie = new Cookie(entry.getKey(), entry.getValue());
            driver.manage().addCookie(cookie);
        }

        // 刷新页面使 Cookie 生效
        driver.navigate().refresh();
        isLoggedIn = true;
        logger.info("使用 Cookie 登录完成");
    }

    /**
     * 获取当前浏览器的所有 Cookie（用于保存登录状态）
     */
    public Map<String, String> getCookies() {
        Map<String, String> cookieMap = new HashMap<>();
        Set<Cookie> cookies = driver.manage().getCookies();

        for (Cookie cookie : cookies) {
            cookieMap.put(cookie.getName(), cookie.getValue());
        }

        logger.info("获取到 {} 个 Cookie", cookieMap.size());
        return cookieMap;
    }

    /**
     * 爬取竞争对手数据
     *
     * @param market 市场代码
     * @param page 页码
     * @param size 每页数量
     * @return JSON 数据
     */
    public JsonNode scrapeCompetitorData(String market, int page, int size) throws IOException, InterruptedException {
        if (driver == null) {
            throw new IllegalStateException("浏览器未初始化，请先调用 initBrowser()");
        }

        String url = buildUrl(market, page, size);
        logger.info("访问URL: {}", url);

        driver.get(url);

        // 等待页面加载完成
        Thread.sleep(3000);

        // 检查是否需要登录
        String currentUrl = driver.getCurrentUrl();
        if (currentUrl.contains("login")) {
            logger.error("需要登录才能访问，请先调用 loginManually() 或 loginWithCookies()");
            throw new IOException("需要登录才能访问数据");
        }

        // 获取页面源码（可能是JSON响应或HTML）
        String pageSource = driver.getPageSource();

        // 尝试解析为JSON
        try {
            // 如果是API端点直接返回JSON
            if (pageSource.startsWith("{") || pageSource.startsWith("[")) {
                return objectMapper.readTree(pageSource);
            }

            // 如果是HTML页面，提取其中的JSON数据
            // 有些网站会在<pre>标签中显示JSON
            if (pageSource.contains("<pre>")) {
                int start = pageSource.indexOf("<pre>") + 5;
                int end = pageSource.indexOf("</pre>");
                String jsonString = pageSource.substring(start, end);
                return objectMapper.readTree(jsonString);
            }

            logger.error("无法从页面中提取JSON数据");
            throw new IOException("页面格式不是预期的JSON格式");

        } catch (Exception e) {
            logger.error("解析JSON失败", e);
            throw new IOException("解析响应数据失败", e);
        }
    }

    /**
     * 构建请求URL
     */
    private String buildUrl(String market, int page, int size) {
        return String.format(
            "%s/v3/competitor-lookup?market=%s&monthName=bsr_sales_nearly&asins=[]&page=%d&nodeIdPaths=[]&symbolFlag=true&size=%d&order[field]=amz_unit&order[desc]=true&lowPrice=N",
            BASE_URL, market, page, size
        );
    }

    /**
     * 解析竞争对手列表
     */
    public List<Map<String, Object>> parseCompetitorList(JsonNode jsonNode) {
        List<Map<String, Object>> results = new ArrayList<>();

        try {
            JsonNode dataNode = jsonNode.path("data").path("list");

            if (dataNode.isArray()) {
                for (JsonNode item : dataNode) {
                    Map<String, Object> competitor = new HashMap<>();

                    competitor.put("asin", item.path("asin").asText(""));
                    competitor.put("title", item.path("title").asText(""));
                    competitor.put("brand", item.path("brand").asText(""));
                    competitor.put("price", item.path("price").asDouble(0.0));
                    competitor.put("sales", item.path("amz_unit").asInt(0));
                    competitor.put("revenue", item.path("revenue").asDouble(0.0));
                    competitor.put("rating", item.path("rating").asDouble(0.0));
                    competitor.put("reviews", item.path("reviews").asInt(0));
                    competitor.put("bsr", item.path("bsr").asInt(0));

                    results.add(competitor);
                }
            }

            logger.info("解析到 {} 条数据", results.size());
        } catch (Exception e) {
            logger.error("解析数据失败", e);
        }

        return results;
    }

    /**
     * 关闭浏览器
     */
    public void close() {
        if (driver != null) {
            driver.quit();
            logger.info("浏览器已关闭");
        }
    }

    /**
     * 示例1: 手动登录方式
     */
    public static void exampleManualLogin() {
        SellerSpriteSeleniumScraper scraper = new SellerSpriteSeleniumScraper();

        try {
            // 初始化浏览器（非无头模式）
            scraper.initBrowser(false);

            // 打开登录页面，等待60秒让用户手动登录
            scraper.loginManually(60);

            // 登录后保存Cookie（下次可直接使用）
            Map<String, String> cookies = scraper.getCookies();
            System.out.println("已保存的 Cookie: " + cookies);

            // 爬取数据
            JsonNode data = scraper.scrapeCompetitorData("IN", 1, 10);
            System.out.println("响应数据: " + data.toPrettyString());

            // 解析数据
            List<Map<String, Object>> competitors = scraper.parseCompetitorList(data);
            for (Map<String, Object> c : competitors) {
                System.out.printf("ASIN: %s, 销量: %d\n", c.get("asin"), c.get("sales"));
            }

        } catch (Exception e) {
            logger.error("执行失败", e);
        } finally {
            scraper.close();
        }
    }

    /**
     * 示例2: 使用保存的Cookie登录
     */
    public static void exampleCookieLogin() {
        SellerSpriteSeleniumScraper scraper = new SellerSpriteSeleniumScraper();

        try {
            // 使用之前保存的Cookie
            Map<String, String> savedCookies = new HashMap<>();
            savedCookies.put("session", "your_session_value");
            savedCookies.put("token", "your_token_value");

            scraper.loginWithCookies(savedCookies);

            // 爬取数据
            JsonNode data = scraper.scrapeCompetitorData("IN", 1, 10);
            List<Map<String, Object>> competitors = scraper.parseCompetitorList(data);

            System.out.println("爬取到 " + competitors.size() + " 条数据");

        } catch (Exception e) {
            logger.error("执行失败", e);
        } finally {
            scraper.close();
        }
    }

    /**
     * 主方法
     */
    public static void main(String[] args) {
        System.out.println("=== SellerSprite Selenium 爬虫 ===\n");
        System.out.println("使用方式:");
        System.out.println("1. exampleManualLogin() - 手动登录方式（首次使用）");
        System.out.println("2. exampleCookieLogin() - 使用保存的Cookie登录\n");

        // 运行示例
        exampleManualLogin();
    }
}
