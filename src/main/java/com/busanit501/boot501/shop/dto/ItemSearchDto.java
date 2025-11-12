// src/main/java/com/busanit501/boot501/shop/dto/ItemSearchDto.java
package com.busanit501.boot501.shop.dto;

import com.busanit501.boot501.shop.constant.ItemSellStatus;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class ItemSearchDto {
    private String searchDateType;         // all, 1d, 1w, 1m, 6m
    private ItemSellStatus searchSellStatus;
    private String searchBy;               // itemNm, createdBy
    private String searchQuery = "";
}
