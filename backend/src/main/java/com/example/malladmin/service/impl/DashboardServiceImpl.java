package com.example.malladmin.service.impl;

import com.example.malladmin.dto.DashboardResponse;
import com.example.malladmin.repository.BuyerRepository;
import com.example.malladmin.entity.Category;
import com.example.malladmin.entity.Order;
import com.example.malladmin.enums.GoodsStatus;
import com.example.malladmin.enums.OrderDeliveryStatus;
import com.example.malladmin.repository.CategoryRepository;
import com.example.malladmin.repository.GoodsRepository;
import com.example.malladmin.repository.OrderRepository;
import com.example.malladmin.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final GoodsRepository goodsRepository;
    private final OrderRepository orderRepository;
    private final CategoryRepository categoryRepository;
    private final BuyerRepository buyerRepository;

    @Override
    public DashboardResponse getOverview() {
        LocalDate today = LocalDate.now();
        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = today.plusDays(1).atStartOfDay();
        List<Order> todayOrders = orderRepository.findByOrderTimeBetweenOrderByOrderTimeAsc(start, end);
        BigDecimal todaySales = todayOrders.stream()
                .map(Order::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<Map<String, Object>> categoryDistribution = new ArrayList<>();
        for (Category category : categoryRepository.findAllByOrderByLevelAscSortOrderAscIdAsc()) {
            if (category.getLevel() == 1) {
                Map<String, Object> item = new HashMap<>();
                item.put("name", category.getName());
                item.put("value", goodsRepository.findByCategoryIdAndDeletedFalse(category.getId()).size());
                categoryDistribution.add(item);
            }
        }

        List<Map<String, Object>> orderTrend = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            List<Order> orders = orderRepository.findByOrderTimeBetweenOrderByOrderTimeAsc(date.atStartOfDay(), date.plusDays(1).atStartOfDay());
            Map<String, Object> item = new HashMap<>();
            item.put("date", date.toString());
            item.put("orders", orders.size());
            item.put("amount", orders.stream().map(Order::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add));
            orderTrend.add(item);
        }

        return new DashboardResponse(
                goodsRepository.countByDeletedFalse(),
                goodsRepository.countByDeletedFalseAndStatus(GoodsStatus.ON_SALE),
                goodsRepository.countByDeletedFalseAndStockLessThanEqual(10),
                buyerRepository.count(),
                todayOrders.size(),
                orderRepository.countByDeliveryStatus(OrderDeliveryStatus.PENDING),
                todaySales,
                categoryDistribution,
                orderTrend
        );
    }
}
