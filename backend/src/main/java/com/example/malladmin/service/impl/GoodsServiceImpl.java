package com.example.malladmin.service.impl;

import com.example.malladmin.common.PageResponse;
import com.example.malladmin.dto.GoodsRequest;
import com.example.malladmin.dto.GoodsReviewRequest;
import com.example.malladmin.entity.Goods;
import com.example.malladmin.enums.GoodsStatus;
import com.example.malladmin.enums.OperationType;
import com.example.malladmin.exception.BusinessException;
import com.example.malladmin.repository.CategoryRepository;
import com.example.malladmin.repository.GoodsRepository;
import com.example.malladmin.security.AuthContext;
import com.example.malladmin.service.GoodsService;
import com.example.malladmin.service.OperationLogService;
import com.example.malladmin.util.SortUtils;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class GoodsServiceImpl implements GoodsService {

    // 这里是一个典型业务 Service：负责把筛选条件、校验规则、日志记录串起来。
    private final GoodsRepository goodsRepository;
    private final CategoryRepository categoryRepository;
    private final OperationLogService operationLogService;

    @Override
    public PageResponse<Goods> page(String keyword, Long categoryId, GoodsStatus status, int page, int size, String sortBy, String sortDirection) {
        Page<Goods> result = goodsRepository.findAll((root, query, cb) -> {
            ArrayList<Predicate> predicates = new ArrayList<>();
            // 逻辑删除的数据默认不出现在列表里。
            predicates.add(cb.isFalse(root.get("deleted")));
            if (keyword != null && !keyword.isBlank()) {
                predicates.add(cb.like(root.get("name"), "%" + keyword.trim() + "%"));
            }
            if (categoryId != null) {
                predicates.add(cb.equal(root.get("categoryId"), categoryId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        }, PageRequest.of(
                Math.max(page - 1, 0),
                size,
                SortUtils.buildSort(sortBy, sortDirection, "createdAt", Set.of("id", "name", "salePrice", "stock", "createdAt", "status"))
        ));
        return new PageResponse<>(result.getContent(), result.getTotalElements(), page, size);
    }

    @Override
    public Goods create(GoodsRequest request) {
        // 创建和修改前都先校验分类是否真实存在。
        validateCategory(request.getCategoryId());
        Goods goods = new Goods();
        fill(goods, request);
        Goods saved = goodsRepository.save(goods);
        operationLogService.log(AuthContext.getUser().getUsername(), OperationType.GOODS_CREATE, "创建商品:" + saved.getName(), null);
        return saved;
    }

    @Override
    public Goods update(Long id, GoodsRequest request) {
        validateCategory(request.getCategoryId());
        Goods goods = getById(id);
        fill(goods, request);
        Goods saved = goodsRepository.save(goods);
        operationLogService.log(AuthContext.getUser().getUsername(), OperationType.GOODS_UPDATE, "更新商品:" + saved.getName(), null);
        return saved;
    }

    @Override
    public void delete(Long id) {
        Goods goods = getById(id);
        // 商品删除采用逻辑删除，保留历史数据，避免直接物理删除。
        goods.setDeleted(true);
        goods.setStatus(GoodsStatus.DELETED);
        goodsRepository.save(goods);
        operationLogService.log(AuthContext.getUser().getUsername(), OperationType.GOODS_DELETE, "删除商品:" + goods.getName(), null);
    }

    @Override
    public Goods review(Long id, GoodsReviewRequest request) {
        Goods goods = getById(id);
        if (Boolean.TRUE.equals(request.getApproved())) {
            goods.setStatus(GoodsStatus.ON_SALE);
            goods.setRejectReason(null);
        } else {
            goods.setStatus(GoodsStatus.REJECTED);
            goods.setRejectReason(Optional.ofNullable(request.getRejectReason()).orElse("审核未通过"));
        }
        Goods saved = goodsRepository.save(goods);
        operationLogService.log(AuthContext.getUser().getUsername(), OperationType.GOODS_REVIEW, "审核商品:" + goods.getName(), null);
        return saved;
    }

    @Override
    public Goods toggleStatus(Long id) {
        Goods goods = getById(id);
        goods.setStatus(goods.getStatus() == GoodsStatus.ON_SALE ? GoodsStatus.OFF_SALE : GoodsStatus.ON_SALE);
        Goods saved = goodsRepository.save(goods);
        operationLogService.log(AuthContext.getUser().getUsername(), OperationType.GOODS_UPDATE, "切换商品状态:" + goods.getName(), null);
        return saved;
    }

    private Goods getById(Long id) {
        return goodsRepository.findById(id)
                .filter(goods -> !goods.getDeleted())
                .orElseThrow(() -> new BusinessException("商品不存在"));
    }

    private void validateCategory(Long categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new BusinessException("商品分类不存在");
        }
    }

    private void fill(Goods goods, GoodsRequest request) {
        // fill 方法专门负责把 DTO 中的字段同步到实体，避免创建和更新重复写赋值代码。
        goods.setName(request.getName());
        goods.setMainImage(request.getMainImage());
        goods.setGalleryImages(request.getGalleryImages());
        goods.setDescription(request.getDescription());
        goods.setSalePrice(request.getSalePrice());
        goods.setMarketPrice(request.getMarketPrice());
        goods.setStock(request.getStock());
        goods.setWarningStock(Optional.ofNullable(request.getWarningStock()).orElse(0));
        goods.setCategoryId(request.getCategoryId());
        goods.setAttributes(request.getAttributes());
        goods.setTags(request.getTags());
        goods.setPublishTime(request.getPublishTime());
        goods.setStatus(Optional.ofNullable(request.getStatus()).orElse(GoodsStatus.PENDING_REVIEW));
        goods.setDeleted(false);
    }
}
