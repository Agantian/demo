# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Spring Boot 2.6.13 demo application (Java 8, Maven). Demonstrates document processing (Excel, DOCX-to-PDF), web scraping with Selenium/HTTP, database access with MyBatis, and basic REST endpoints. Port: 8080.

## Commands

```bash
mvn clean install          # build
mvn spring-boot:run        # run
mvn test                   # all tests
mvn test -Dtest=DemoApplicationTests  # single test class
mvn compile                # compile only
java -jar target/demo-0.0.1-SNAPSHOT.jar  # run JAR
```

## Architecture

### Package Layout
```
com.example.demo.demos.web/
  BasicController           # REST endpoints: /hello, /user, /save_user, /html
  LoginController           # Auth endpoints: /auth/login (GET/POST), MD5 password hashing
  PathVariableController    # Path variable + regex URL patterns
  MergeDocxOperations       # DOCX text/image replacement and PDF conversion
  DataStructure             # Standalone algorithm utility (not wired as a bean)
  User                      # Simple POJO for request binding
  entity/
    SysUser                 # DB entity mapped to sys_user table
  mapper/
    SysUserMapper           # MyBatis interface: findByUsername(String)
  model/
    CompetitorProduct       # Amazon competitor data model (ASIN, price, sales, BSR, etc.)
    SellerSpriteResponse    # Paginated API response wrapper
  Utils/
    FastExcelUtil           # Excel read/write with @MapperCell annotation mapping (Apache POI)
    FastExcelUtil1          # Streaming Excel variant (mostly commented-out scaffolding)
    MapperCell              # Annotation: @MapperCell(cellName, order) for Excel column binding
    ChromeDriverDemo        # ThreadLocal WebDriver + ThreadPoolExecutor async pattern
    SellerSpriteScraper     # HTTP-based scraper for sellersprite.com competitor API
    SellerSpriteSeleniumScraper  # Browser-based scraper with manual/cookie login
    PdfOcrExample           # PDF OCR via doubao API (incomplete scaffolding)
```

### Database

MySQL at `localhost:3306/test` (credentials in `application.properties`). MyBatis XML mappers live in `src/main/resources/mapper/`. `SysUserMapper.xml` uses `#{username}` parameterized queries. `application.properties` enables camelCase ↔ snake_case conversion automatically.

### Key Design Patterns

**Excel mapping**: POJOs annotated with `@MapperCell(cellName="Column Header", order=0)` are parsed/written by `FastExcelUtil`. Call `excel.setStartRow(1)` to skip headers, then `excel.parse(MyClass.class)`. Uses `getCellTypeEnum()` (deprecated in POI 5+ but present in 4.1.0).

**DOCX processing** (`MergeDocxOperations`): Uses two placeholder tokens — `#R#` (report name) and `#D#` (date) — for text replacement. Image replacement finds embedded images by filename across paragraphs, tables, headers, and footers. PDF conversion requires Windows system fonts SimSun/Microsoft YaHei for Chinese text. The Docx4j PDF export call is currently commented out — `main1()` shows the working pattern.

**Selenium scraping**: `ChromeDriverDemo` uses `ThreadLocal<WebDriver>` for thread safety. `SellerSpriteSeleniumScraper` supports headless/UI modes, manual login with configurable wait, and cookie-based re-login. Both files hardcode the ChromeDriver path — update if location differs:
```java
// ChromeDriverDemo.java:27 and SellerSpriteSeleniumScraper.java:33
System.setProperty("webdriver.chrome.driver", "D:/code/java/demo/chrome/chromedriver/chromedriver.exe");
```

**HTTP scraping** (`SellerSpriteScraper`): Java 8 `HttpURLConnection` against `https://www.sellersprite.com/v3/competitor-lookup`. Authenticates via Cookie header + Bearer token. Market codes: US, IN, UK, DE, FR, IT, ES, JP, CA.

### Dependencies
- Apache POI 4.1.0 — Excel + DOCX manipulation
- Docx4j 8.3.10 (core + JAXB + export-fo) — DOCX-to-PDF
- MyBatis Spring Boot 2.2.2 + MySQL Connector 8.0.33
- cn.idev.excel:fastexcel 1.2.0 — alternative Excel library
- Selenium + WebDriverManager 5.9.2 — browser automation
- com.microsoft.playwright 1.40.0 — declared in pom.xml, not yet used in code

### Hardcoded Paths to Update
- ChromeDriver: `D:/code/java/demo/chrome/chromedriver/chromedriver.exe`
- `MergeDocxOperations` test paths: `C:\test\fabric.docx`, `C:\test\output22.pdf`, `C:\test\2.png`
- `PdfOcrExample` API key: replace `your_api_key_here`
- Database credentials: `application.properties` (root/123456 on localhost)

### Scraper Reference
See `SELLERSPRITE_SCRAPER_GUIDE.md` (Chinese) for SellerSprite API usage details.
