package com.example.malladmin.service;

import com.example.malladmin.common.PageResponse;
import com.example.malladmin.dto.BuyerPurchasedGoodsResponse;
import com.example.malladmin.entity.Buyer;

import java.util.List;

public interface BuyerService {
    PageResponse<Buyer> page(String keyword, int page, int size, String sortBy, String sortDirection);

    Buyer findByPhone(String phone);

    Buyer findById(Long id);

    List<BuyerPurchasedGoodsResponse> purchasedGoods(Long buyerId);

    Integer totalOrderCount(Long id) ;
}
