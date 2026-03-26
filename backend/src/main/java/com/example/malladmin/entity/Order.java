package com.example.malladmin.entity;

import com.example.malladmin.enums.OrderDeliveryStatus;
import com.example.malladmin.enums.OrderPaymentStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "orders")
public class Order extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String orderNo;

    // 订单关联买家主表，便于后续按买家维度做统计分析。
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "buyer_id")
    private Buyer buyer;

    @Column(nullable = false, length = 64)
    private String buyerName;

    @Column(nullable = false, length = 32)
    private String buyerPhone;

    @Column(nullable = false, length = 255)
    private String address;

    @Lob
    private String items;

    @OneToMany(mappedBy = "order", fetch = FetchType.LAZY)
    private List<OrderItem> orderItems;

    @Column(nullable = false)
    private Integer goodsCount;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private OrderPaymentStatus paymentStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private OrderDeliveryStatus deliveryStatus;

    private String logisticsCompany;

    private String logisticsNo;

    private LocalDateTime orderTime;

    private LocalDateTime shippedTime;
}
