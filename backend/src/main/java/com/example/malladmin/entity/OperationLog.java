package com.example.malladmin.entity;

import com.example.malladmin.enums.OperationType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "operation_logs")
public class OperationLog extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 64)
    private String username;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 64)
    private OperationType operationType;

    @Column(nullable = false, length = 255)
    private String action;

    @Column(length = 255)
    private String ipAddress;
}
