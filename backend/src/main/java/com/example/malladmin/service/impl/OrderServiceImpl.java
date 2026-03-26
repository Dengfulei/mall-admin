package com.example.malladmin.service.impl;

import com.example.malladmin.common.PageResponse;
import com.example.malladmin.dto.OrderShipmentRequest;
import com.example.malladmin.entity.Order;
import com.example.malladmin.enums.OperationType;
import com.example.malladmin.enums.OrderDeliveryStatus;
import com.example.malladmin.enums.OrderPaymentStatus;
import com.example.malladmin.exception.BusinessException;
import com.example.malladmin.repository.OrderRepository;
import com.example.malladmin.security.AuthContext;
import com.example.malladmin.service.OperationLogService;
import com.example.malladmin.service.OrderService;
import com.example.malladmin.util.SortUtils;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OperationLogService operationLogService;

    @Override
    public PageResponse<Order> page(String orderNo, OrderPaymentStatus paymentStatus, OrderDeliveryStatus deliveryStatus, int page, int size, String sortBy, String sortDirection) {
        Page<Order> result = orderRepository.findAll((root, query, cb) -> {
            ArrayList<Predicate> predicates = new ArrayList<>();
            if (orderNo != null && !orderNo.isBlank()) {
                predicates.add(cb.like(root.get("orderNo"), "%" + orderNo.trim() + "%"));
            }
            if (paymentStatus != null) {
                predicates.add(cb.equal(root.get("paymentStatus"), paymentStatus));
            }
            if (deliveryStatus != null) {
                predicates.add(cb.equal(root.get("deliveryStatus"), deliveryStatus));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        }, PageRequest.of(
                Math.max(page - 1, 0),
                size,
                SortUtils.buildSort(sortBy, sortDirection, "orderTime", Set.of("orderTime", "amount", "goodsCount", "createdAt"))
        ));
        return new PageResponse<>(result.getContent(), result.getTotalElements(), page, size);
    }

    @Override
    public Order detail(Long id) {
        return orderRepository.findById(id).orElseThrow(() -> new BusinessException("订单不存在"));
    }

    @Override
    public Order ship(Long id, OrderShipmentRequest request) {
        Order order = detail(id);
        if (order.getDeliveryStatus() != OrderDeliveryStatus.PENDING || order.getPaymentStatus() != OrderPaymentStatus.PAID) {
            throw new BusinessException("当前订单状态不可发货");
        }
        order.setDeliveryStatus(OrderDeliveryStatus.SHIPPED);
        order.setLogisticsCompany(request.getLogisticsCompany());
        order.setLogisticsNo(request.getLogisticsNo());
        order.setShippedTime(LocalDateTime.now());
        Order saved = orderRepository.save(order);
        operationLogService.log(AuthContext.getUser().getUsername(), OperationType.ORDER_SHIP, "订单发货:" + order.getOrderNo(), null);
        return saved;
    }
}
