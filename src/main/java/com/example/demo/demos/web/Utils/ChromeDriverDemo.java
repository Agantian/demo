package com.example.demo.demos.web.Utils;


import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.*;

public class ChromeDriverDemo {
    // 日志实例
    private static final Logger logger = LoggerFactory.getLogger(ChromeDriverDemo.class);

    // 1. 配置 ChromeDriver（使用 WebDriverManager 自动管理，无需手动下载）
/*    static {
        // 若未引入 WebDriverManager，注释此行，改用 System.setProperty 指定路径
        //io.github.bonigarcia.wdm.WebDriverManager.chromedriver().setup();
        //WebDriverManager.chromedriver().setup();
    }*/

    static {
        System.setProperty(
                "webdriver.chrome.driver",
                "D:/code/java/demo/chrome/chromedriver/chromedriver.exe"
        );
    }

    // 2. 线程池（核心线程数 2，最大线程数 4，避免并发过高）
    private static final ExecutorService executor = new ThreadPoolExecutor(
            2, 4, 60L, TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(10), // 任务队列大小
            new ThreadPoolExecutor.AbortPolicy() // 任务满时的拒绝策略
    );

    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();

/*    // 3. ThreadLocal 管理 WebDriver（每个线程独立实例，解决线程安全问题）
    private static final ThreadLocal<WebDriver> driverThreadLocal = ThreadLocal.withInitial(() -> {
        System.setProperty("webdriver.chrome.driver", "D:\\code\\java\\demo\\chrome\\chromedriver\\chromedriver.exe");
        ChromeOptions options = new ChromeOptions();
       // options.setExperimentalOption("keepAlive", true); // 保持浏览器不立即关闭
        options.addArguments("--start-maximized"); // 浏览器最大化
       //WebDriverManager.chromedriver().setup();
        return new ChromeDriver(options); // 初始化 Chrome 驱动
    });*/

    public static void main(String[] args) {
        try {
/*
            // 提交异步任务：获取 Chrome 窗口句柄
            Future<String> future = executor.submit(() -> {
                WebDriver driver = driverThreadLocal.get(); // 当前线程的 WebDriver
                driver.get("https://www.baidu.com"); // 打开百度首页
                logger.info("正在获取窗口句柄...");
                String windowHandle = driver.getWindowHandle(); // 获取窗口句柄
                logger.info("窗口句柄获取成功：{}", windowHandle);
                return windowHandle;
            });
*/

            Future<String> future = executor.submit(() -> {
                WebDriver driver = null;
                try {
                    ChromeOptions options = new ChromeOptions();
                    options.addArguments("--start-maximized");

                    driver = new ChromeDriver(options);
                    driverThreadLocal.set(driver);

                    driver.get("https://www.baidu.com1");
                    logger.info("正在获取窗口句柄...");
                    return driver.getWindowHandle();
                } finally {
                    if (driver != null) {
                        driver.close(); // 关闭当前窗口
                        driver.quit();   // 🔥 关键
                    }
                    driverThreadLocal.remove();
                }
            });


            // 主线程执行其他任务（不阻塞）
            logger.info("主线程执行其他业务逻辑...");
            TimeUnit.SECONDS.sleep(2); // 模拟其他操作

            // 超时获取异步结果（最多等 5 秒）
            String result = future.get(10, TimeUnit.SECONDS);
            logger.info("主线程获取到异步结果：窗口句柄 = {}", result);

        } catch (InterruptedException | ExecutionException | TimeoutException e) {
            logger.error("异步任务执行失败", e);
        } finally {
            logger.info("主线程执行其他业务逻辑...");
        }
    }
}