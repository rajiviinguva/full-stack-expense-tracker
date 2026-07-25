package com.expensetracker.dto;

import java.math.BigDecimal;
import java.util.List;

public class ExpenseSummaryDTO {

    private BigDecimal totalForPeriod;
    private List<CategoryTotalDTO> byCategory;
    private List<MonthTotalDTO> byMonth;

    public ExpenseSummaryDTO() {
    }

    public ExpenseSummaryDTO(BigDecimal totalForPeriod, List<CategoryTotalDTO> byCategory, List<MonthTotalDTO> byMonth) {
        this.totalForPeriod = totalForPeriod;
        this.byCategory = byCategory;
        this.byMonth = byMonth;
    }

    public BigDecimal getTotalForPeriod() {
        return totalForPeriod;
    }

    public void setTotalForPeriod(BigDecimal totalForPeriod) {
        this.totalForPeriod = totalForPeriod;
    }

    public List<CategoryTotalDTO> getByCategory() {
        return byCategory;
    }

    public void setByCategory(List<CategoryTotalDTO> byCategory) {
        this.byCategory = byCategory;
    }

    public List<MonthTotalDTO> getByMonth() {
        return byMonth;
    }

    public void setByMonth(List<MonthTotalDTO> byMonth) {
        this.byMonth = byMonth;
    }

    public static class CategoryTotalDTO {
        private String categoryName;
        private String colorHex;
        private BigDecimal total;

        public CategoryTotalDTO() {
        }

        public CategoryTotalDTO(String categoryName, String colorHex, BigDecimal total) {
            this.categoryName = categoryName;
            this.colorHex = colorHex;
            this.total = total;
        }

        public String getCategoryName() {
            return categoryName;
        }

        public void setCategoryName(String categoryName) {
            this.categoryName = categoryName;
        }

        public String getColorHex() {
            return colorHex;
        }

        public void setColorHex(String colorHex) {
            this.colorHex = colorHex;
        }

        public BigDecimal getTotal() {
            return total;
        }

        public void setTotal(BigDecimal total) {
            this.total = total;
        }
    }

    public static class MonthTotalDTO {
        private String month;
        private BigDecimal total;

        public MonthTotalDTO() {
        }

        public MonthTotalDTO(String month, BigDecimal total) {
            this.month = month;
            this.total = total;
        }

        public String getMonth() {
            return month;
        }

        public void setMonth(String month) {
            this.month = month;
        }

        public BigDecimal getTotal() {
            return total;
        }

        public void setTotal(BigDecimal total) {
            this.total = total;
        }
    }
}
