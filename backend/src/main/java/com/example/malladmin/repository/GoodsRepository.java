package com.example.malladmin.repository;

import com.example.malladmin.entity.Goods;
import com.example.malladmin.enums.GoodsStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface GoodsRepository extends JpaRepository<Goods, Long>, JpaSpecificationExecutor<Goods> {
    long countByDeletedFalse();
    long countByDeletedFalseAndStatus(GoodsStatus status);
    long countByDeletedFalseAndStockLessThanEqual(Integer warningStock);
    List<Goods> findByCategoryIdAndDeletedFalse(Long categoryId);
    Page<Goods> findAllByDeletedFalse(Pageable pageable);
}
