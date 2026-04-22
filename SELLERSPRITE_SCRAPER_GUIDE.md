# SellerSprite 爬虫使用指南

本项目提供了三种方式爬取 SellerSprite 网站数据，适用于不同场景。

## 📚 目录

- [文件说明](#文件说明)
- [快速开始](#快速开始)
- [方法对比](#方法对比)
- [详细使用](#详细使用)
- [常见问题](#常见问题)

---

## 文件说明

### 1. `SellerSpriteScraper.java` ⭐ 推荐
**Java 8 兼容版本，使用 HttpURLConnection**

- ✅ 兼容 Java 8
- ✅ 无需额外依赖
- ✅ 轻量级，性能好
- ⚠️ 需要手动处理 Cookie/Token

**适用场景**:
- API 接口爬取
- 已有认证信息（Cookie/Token）
- 生产环境批量爬取

### 2. `SellerSpriteSeleniumScraper.java`
**基于 Selenium 的浏览器自动化版本**

- ✅ 支持手动登录
- ✅ 可处理 JavaScript 渲染
- ✅ 可模拟用户操作
- ⚠️ 性能较慢
- ⚠️ 需要 ChromeDriver

**适用场景**:
- 网站需要登录
- 页面需要 JavaScript 渲染
- 需要模拟用户操作

---

## 快速开始

### 方式一：使用 SellerSpriteScraper（推荐）

```java
SellerSpriteScraper scraper = new SellerSpriteScraper();

try {
    // 1. 爬取单页数据
    JsonNode data = scraper.scrapeCompetitorData("IN", 1, 60);

    // 2. 解析数据
    List<Map<String, Object>> competitors = scraper.parseCompetitorList(data);

    // 3. 打印结果
    for (Map<String, Object> c : competitors) {
        System.out.printf("ASIN: %s, 销量: %d, 价格: $%.2f\n",
            c.get("asin"), c.get("sales"), c.get("price"));
    }

} catch (IOException e) {
    e.printStackTrace();
}
```

### 如果需要登录（401/403 错误）

**步骤1: 获取 Cookie**
1. 在浏览器打开 https://www.sellersprite.com/cn/w/user/login
2. 登录你的账号
3. 按 F12 打开开发者工具
4. 切换到 Network 标签
5. 刷新页面，找到任意请求
6. 复制请求头中的 Cookie 值

**步骤2: 设置 Cookie**
```java
SellerSpriteScraper scraper = new SellerSpriteScraper();

// 设置 Cookie
Map<String, String> cookies = new HashMap<>();
cookies.put("session", "你的session值");
cookies.put("token", "你的token值");
// 或者直接复制完整Cookie字符串，自己解析
scraper.setCookies(cookies);

// 然后正常爬取
JsonNode data = scraper.scrapeCompetitorData("IN", 1, 60);
```

---

## 方法对比

| 特性 | SellerSpriteScraper | Selenium版本 |
|------|---------------------|--------------|
| Java版本要求 | Java 8+ | Java 8+ |
| 性能 | ⭐⭐⭐⭐⭐ | ⭐⭐ |
| 易用性 | ⭐⭐⭐⭐ | ⭐⭐⭐ |
| 登录支持 | Cookie/Token | 手动登录 |
| JS渲染 | ❌ | ✅ |
| 额外依赖 | 无 | Selenium |
| 推荐度 | ⭐⭐⭐⭐⭐ | ⭐⭐⭐ |

---

## 详细使用

### 1. 基础爬取

```java
SellerSpriteScraper scraper = new SellerSpriteScraper();

// 爬取印度市场，第1页，60条数据
JsonNode data = scraper.scrapeCompetitorData("IN", 1, 60);

// 解析数据
List<Map<String, Object>> products = scraper.parseCompetitorList(data);

System.out.println("爬取到 " + products.size() + " 条数据");
```

### 2. 批量爬取多页

```java
SellerSpriteScraper scraper = new SellerSpriteScraper();

// 爬取第1-5页，每页60条
List<Map<String, Object>> allData = scraper.scrapeMultiplePages("IN", 1, 5, 60);

System.out.println("总共爬取: " + allData.size() + " 条数据");
```

### 3. 数据导出到 Excel

```java
SellerSpriteScraper scraper = new SellerSpriteScraper();

// 爬取数据
List<Map<String, Object>> products = scraper.scrapeMultiplePages("IN", 1, 3, 60);

// 使用现有的 FastExcelUtil 导出
// 需要先创建对应的 Java Bean 类
```

### 4. 使用 Selenium 手动登录

```java
SellerSpriteSeleniumScraper scraper = new SellerSpriteSeleniumScraper();

try {
    // 初始化浏览器（非无头模式）
    scraper.initBrowser(false);

    // 打开登录页面，等待60秒手动登录
    scraper.loginManually(60);

    // 登录后保存 Cookie（下次可直接使用）
    Map<String, String> cookies = scraper.getCookies();
    System.out.println("保存这些 Cookie 供下次使用: " + cookies);

    // 爬取数据
    JsonNode data = scraper.scrapeCompetitorData("IN", 1, 60);
    List<Map<String, Object>> products = scraper.parseCompetitorList(data);

    System.out.println("爬取成功: " + products.size() + " 条");

} finally {
    scraper.close();  // 关闭浏览器
}
```

### 5. 使用保存的 Cookie（Selenium）

```java
SellerSpriteSeleniumScraper scraper = new SellerSpriteSeleniumScraper();

try {
    // 使用之前保存的 Cookie
    Map<String, String> cookies = new HashMap<>();
    cookies.put("session", "your_saved_session");

    scraper.loginWithCookies(cookies);

    // 爬取数据（无头模式，更快）
    JsonNode data = scraper.scrapeCompetitorData("IN", 1, 60);

} finally {
    scraper.close();
}
```

---

## 市场代码

支持的市场代码：

| 代码 | 市场 |
|------|------|
| US | 美国 |
| IN | 印度 |
| UK | 英国 |
| DE | 德国 |
| FR | 法国 |
| IT | 意大利 |
| ES | 西班牙 |
| JP | 日本 |
| CA | 加拿大 |

---

## 数据字段说明

爬取到的每条数据包含以下字段：

| 字段 | 类型 | 说明 |
|------|------|------|
| asin | String | 商品唯一标识 |
| title | String | 商品标题 |
| brand | String | 品牌 |
| price | Double | 价格（美元） |
| sales | Integer | 月销量 |
| revenue | Double | 月收入（美元） |
| rating | Double | 评分（1-5） |
| reviews | Integer | 评论数 |
| bsr | Integer | 销售排名 |
| category | String | 类目 |
| imageUrl | String | 商品图片URL |

---

## 常见问题

### Q1: 返回 401 或 403 错误？
**A**: 网站需要登录认证。请按以下步骤操作：
1. 使用浏览器登录网站
2. 复制 Cookie
3. 使用 `scraper.setCookies()` 设置 Cookie
4. 重新运行

### Q2: ChromeDriver 路径错误？
**A**: 修改 `SellerSpriteSeleniumScraper.java` 第 26-28 行：
```java
System.setProperty("webdriver.chrome.driver",
    "你的ChromeDriver路径/chromedriver.exe");
```

### Q3: 数据解析失败？
**A**: API 响应格式可能变化，需要调整解析逻辑：
1. 打印原始 JSON: `System.out.println(data.toPrettyString())`
2. 查看实际字段名
3. 修改 `parseCompetitorList()` 方法中的字段映射

### Q4: 爬取速度太慢？
**A**:
- 使用 `SellerSpriteScraper`（非 Selenium 版本）
- 减少 `Thread.sleep()` 延迟
- 使用多线程并发爬取（注意请求频率限制）

### Q5: 如何避免被封？
**A**:
- 添加随机延迟：`Thread.sleep(1000 + new Random().nextInt(2000))`
- 使用代理IP轮换
- 设置合理的 User-Agent
- 控制请求频率

### Q6: 数据不完整？
**A**:
- 检查 API 返回的 `total` 字段
- 确认页码和 size 参数正确
- 某些数据可能需要高级会员权限

---

## 运行示例

### 编译项目
```bash
mvn clean compile
```

### 运行爬虫
```bash
# 方式1: 直接运行 main 方法
mvn exec:java -Dexec.mainClass="com.example.demo.demos.web.Utils.SellerSpriteScraper"

# 方式2: 在 IDE 中运行
# 打开 SellerSpriteScraper.java，右键 -> Run
```

---

## 注意事项

⚠️ **法律与道德**
- 确保遵守网站的服务条款
- 不要过度爬取造成服务器负担
- 尊重数据版权和隐私
- 仅用于个人学习和合法商业用途

⚠️ **技术注意**
- 定期检查 API 接口是否变化
- 保护好你的登录凭证
- 建议使用数据库存储爬取结果
- 添加异常处理和重试机制

---

## 技术支持

如有问题，请检查：
1. 日志输出（使用 SLF4J Logger）
2. 网络连接状态
3. Cookie 是否过期
4. API 接口是否变更

更多帮助请参考项目 README 或提交 Issue。
