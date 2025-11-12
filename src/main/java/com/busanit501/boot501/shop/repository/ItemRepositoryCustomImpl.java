// src/main/java/com/busanit501/boot501/shop/repository/ItemRepositoryCustomImpl.java
package com.busanit501.boot501.shop.repository;

import com.busanit501.boot501.shop.constant.ItemSellStatus;
import com.busanit501.boot501.shop.dto.ItemSearchDto;
import com.busanit501.boot501.shop.dto.MainItemDto;
import com.busanit501.boot501.shop.dto.QMainItemDto;
import com.busanit501.boot501.shop.entity.Item;
import com.busanit501.boot501.shop.entity.QItem;
import com.busanit501.boot501.shop.entity.QItemImg;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.Wildcard;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

public class ItemRepositoryCustomImpl implements ItemRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    public ItemRepositoryCustomImpl(EntityManager em){
        this.queryFactory = new JPAQueryFactory(em);
    }

    private BooleanExpression searchSellStatusEq(ItemSellStatus status){
        return status == null ? null : QItem.item.itemSellStatus.eq(status);
    }

    private BooleanExpression regDtsAfter(String searchDateType){
        LocalDateTime dt = LocalDateTime.now();
        if (!StringUtils.hasText(searchDateType) || "all".equals(searchDateType)) {
            return null;
        } else if ("1d".equals(searchDateType)) {
            dt = dt.minusDays(1);
        } else if ("1w".equals(searchDateType)) {
            dt = dt.minusWeeks(1);
        } else if ("1m".equals(searchDateType)) {
            dt = dt.minusMonths(1);
        } else if ("6m".equals(searchDateType)) {
            dt = dt.minusMonths(6);
        }
        return QItem.item.regTime.after(dt);
    }

    private BooleanExpression searchByLike(String searchBy, String query){
        if ("itemNm".equals(searchBy) && StringUtils.hasText(query)) {
            return QItem.item.itemNm.like("%" + query + "%");
        } else if ("createdBy".equals(searchBy) && StringUtils.hasText(query)) {
            return QItem.item.createdBy.like("%" + query + "%");
        }
        return null;
    }

    @Override
    public Page<Item> getAdminItemPage(ItemSearchDto dto, Pageable pageable) {

        List<Item> content = queryFactory
                .selectFrom(QItem.item)
                .where(
                        regDtsAfter(dto.getSearchDateType()),
                        searchSellStatusEq(dto.getSearchSellStatus()),
                        searchByLike(dto.getSearchBy(), dto.getSearchQuery())
                )
                .orderBy(QItem.item.id.desc())
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        Long total = queryFactory
                .select(Wildcard.count)
                .from(QItem.item)
                .where(
                        regDtsAfter(dto.getSearchDateType()),
                        searchSellStatusEq(dto.getSearchSellStatus()),
                        searchByLike(dto.getSearchBy(), dto.getSearchQuery())
                )
                .fetchOne();

        return new PageImpl<>(content, pageable, total == null ? 0 : total);
    }

    private BooleanExpression itemNmLike(String q){
        return StringUtils.hasText(q) ? QItem.item.itemNm.like("%" + q + "%") : null;
    }

    @Override
    public Page<MainItemDto> getMainItemPage(ItemSearchDto dto, Pageable pageable) {
        QItem item = QItem.item;
        QItemImg itemImg = QItemImg.itemImg;

        // ✅ 사용자 노출 조건(최소): 판매중 + 재고 > 0
        BooleanExpression userVisible = item.itemSellStatus.eq(ItemSellStatus.SELL)
                .and(item.stockNumber.gt(0));

        List<MainItemDto> content = queryFactory
                .select(new QMainItemDto(
                        item.id, item.itemNm, item.itemDetail, itemImg.imgUrl, item.price
                ))
                .from(itemImg)
                .join(itemImg.item, item)
                .where(itemImg.repimgYn.eq("Y"), userVisible, itemNmLike(dto.getSearchQuery()))
                .orderBy(item.id.desc())
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        Long total = queryFactory
                .select(Wildcard.count)
                .from(itemImg)
                .join(itemImg.item, item)
                .where(itemImg.repimgYn.eq("Y"), userVisible, itemNmLike(dto.getSearchQuery()))
                .fetchOne();

        return new PageImpl<>(content, pageable, total == null ? 0 : total);
    }
}
