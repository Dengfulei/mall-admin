package com.example.malladmin.repository;

import com.example.malladmin.entity.Buyer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface BuyerRepository extends JpaRepository<Buyer, Long>, JpaSpecificationExecutor<Buyer> {
    Optional<Buyer> findByPhone(String phone);

    Integer queryTotalOrderCountById(Long id);
}
