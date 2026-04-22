package com.example.demo.demos.web.model;

import java.util.List;

/**
 * SellerSprite API 响应模型
 */
public class SellerSpriteResponse {

    private Integer code;           // 响应代码
    private String message;         // 响应消息
    private DataWrapper data;       // 数据包装器

    public static class DataWrapper {
        private List<CompetitorProduct> list;  // 商品列表
        private Integer total;                  // 总数
        private Integer page;                   // 当前页
        private Integer pageSize;               // 每页数量

        public List<CompetitorProduct> getList() {
            return list;
        }

        public void setList(List<CompetitorProduct> list) {
            this.list = list;
        }

        public Integer getTotal() {
            return total;
        }

        public void setTotal(Integer total) {
            this.total = total;
        }

        public Integer getPage() {
            return page;
        }

        public void setPage(Integer page) {
            this.page = page;
        }

        public Integer getPageSize() {
            return pageSize;
        }

        public void setPageSize(Integer pageSize) {
            this.pageSize = pageSize;
        }
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public DataWrapper getData() {
        return data;
    }

    public void setData(DataWrapper data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "SellerSpriteResponse{" +
                "code=" + code +
                ", message='" + message + '\'' +
                ", data=" + data +
                '}';
    }
}
