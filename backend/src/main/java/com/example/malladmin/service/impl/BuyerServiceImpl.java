package com.example.malladmin.service.impl;

import com.example.malladmin.common.PageResponse;
import com.example.malladmin.dto.BuyerPurchasedGoodsResponse;
import com.example.malladmin.entity.Buyer;
import com.example.malladmin.exception.BusinessException;
import com.example.malladmin.repository.BuyerRepository;
import com.example.malladmin.repository.OrderItemRepository;
import com.example.malladmin.service.BuyerService;
import com.example.malladmin.util.SortUtils;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class BuyerServiceImpl implements BuyerService {

    private final BuyerRepository buyerRepository;
    private final OrderItemRepository orderItemRepository;

    @Override
    public PageResponse<Buyer> page(String keyword, int page, int size, String sortBy, String sortDirection) {
        Page<Buyer> result = buyerRepository.findAll((root, query, cb) -> {
            ArrayList<Predicate> predicates = new ArrayList<>();
            if (keyword != null && !keyword.isBlank()) {
                String likeKeyword = "%" + keyword.trim() + "%";
                predicates.add(cb.or(
                        cb.like(root.get("name"), likeKeyword),
                        cb.like(root.get("phone"), likeKeyword)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        }, PageRequest.of(
                Math.max(page - 1, 0),
                size,
                SortUtils.buildSort(
                        sortBy,
                        sortDirection,
                        "lastOrderTime",
                        Set.of("createdAt", "lastOrderTime", "totalOrderCount", "totalOrderAmount", "name")
                )
        ));
        return new PageResponse<>(result.getContent(), result.getTotalElements(), page, size);
    }

    @Override
    public Buyer findByPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            throw new BusinessException("手机号不能为空");
        }
        return buyerRepository.findByPhone(phone.trim())
                .orElseThrow(() -> new BusinessException("买家不存在"));
    }

    @Override
    public Buyer findById(Long id) {
        return  buyerRepository.findById(id).orElseThrow(() -> new BusinessException("买家不存在"));
    }

    @Override
    public List<BuyerPurchasedGoodsResponse> purchasedGoods(Long buyerId) {
        findById(buyerId);
        return orderItemRepository.findPurchasedGoodsByBuyerId(buyerId);
    }

    @Override
    public Integer totalOrderCount(Long id) {
        Buyer buyer = findById(id);
        return buyer.getTotalOrderCount();
    }
}
