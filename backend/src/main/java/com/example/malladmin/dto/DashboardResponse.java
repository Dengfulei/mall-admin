package com.example.malladmin.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
public class DashboardResponse {
    private long totalGoods;
    private long onSaleGoods;
    private long lowStockGoods;
    private long totalBuyers;
    private long todayOrders;
    private long pendingShipmentOrders;
    private BigDecimal todaySales;
    private List<Map<String, Object>> categoryDistribution;
    private List<Map<String, Object>> orderTrend;
}
