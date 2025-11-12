// src/main/java/com/busanit501/boot501/shop/dto/ItemDto.java
package com.busanit501.boot501.shop.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter @Setter
public class ItemDto {
    private Long id;
    private String itemNm;
    private Integer price;
    private String itemDetail;
    private String sellStatCd; // 단순 뷰용
    private LocalDateTime regTime;
    private LocalDateTime updateTime;
}
