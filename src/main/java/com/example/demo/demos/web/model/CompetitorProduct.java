package com.example.demo.demos.web.model;

/**
 * 竞争对手商品数据模型
 */
public class CompetitorProduct {

    private String asin;           // Amazon 商品唯一标识
    private String title;          // 商品标题
    private String brand;          // 品牌
    private Double price;          // 价格
    private Integer sales;         // 月销量
    private Double revenue;        // 月收入
    private Double rating;         // 评分
    private Integer reviews;       // 评论数
    private Integer bsr;           // Best Seller Rank 排名
    private String category;       // 类目
    private String imageUrl;       // 图片URL
    private String market;         // 市场（US, IN等）

    public CompetitorProduct() {
    }

    // Getter 和 Setter 方法

    public String getAsin() {
        return asin;
    }

    public void setAsin(String asin) {
        this.asin = asin;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Integer getSales() {
        return sales;
    }

    public void setSales(Integer sales) {
        this.sales = sales;
    }

    public Double getRevenue() {
        return revenue;
    }

    public void setRevenue(Double revenue) {
        this.revenue = revenue;
    }

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public Integer getReviews() {
        return reviews;
    }

    public void setReviews(Integer reviews) {
        this.reviews = reviews;
    }

    public Integer getBsr() {
        return bsr;
    }

    public void setBsr(Integer bsr) {
        this.bsr = bsr;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getMarket() {
        return market;
    }

    public void setMarket(String market) {
        this.market = market;
    }

    @Override
    public String toString() {
        return "CompetitorProduct{" +
                "asin='" + asin + '\'' +
                ", title='" + title + '\'' +
                ", brand='" + brand + '\'' +
                ", price=" + price +
                ", sales=" + sales +
                ", revenue=" + revenue +
                ", rating=" + rating +
                ", reviews=" + reviews +
                ", bsr=" + bsr +
                ", category='" + category + '\'' +
                ", market='" + market + '\'' +
                '}';
    }
}
