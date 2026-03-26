package com.example.malladmin.repository;

import com.example.malladmin.dto.BuyerPurchasedGoodsResponse;
import com.example.malladmin.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    @Query("""
            select new com.example.malladmin.dto.BuyerPurchasedGoodsResponse(
                b.id,
                b.name,
                o.orderNo,
                coalesce(g.name, oi.goodsName),
                oi.quantity,
                oi.price,
                oi.lineAmount,
                o.orderTime,
                o.paymentStatus,
                o.deliveryStatus
            )
            from OrderItem oi
            join oi.order o
            join o.buyer b
            left join oi.goods g
            where b.id = :buyerId
            order by o.orderTime desc, oi.id desc
            """)
    List<BuyerPurchasedGoodsResponse> findPurchasedGoodsByBuyerId(Long buyerId);
}
