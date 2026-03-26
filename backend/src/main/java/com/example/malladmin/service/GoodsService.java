package com.example.malladmin.service;

import com.example.malladmin.common.PageResponse;
import com.example.malladmin.dto.GoodsRequest;
import com.example.malladmin.dto.GoodsReviewRequest;
import com.example.malladmin.entity.Goods;
import com.example.malladmin.enums.GoodsStatus;

public interface GoodsService {
    PageResponse<Goods> page(String keyword, Long categoryId, GoodsStatus status, int page, int size, String sortBy, String sortDirection);
    Goods create(GoodsRequest request);
    Goods update(Long id, GoodsRequest request);
    void delete(Long id);
    Goods review(Long id, GoodsReviewRequest request);
    Goods toggleStatus(Long id);
}
