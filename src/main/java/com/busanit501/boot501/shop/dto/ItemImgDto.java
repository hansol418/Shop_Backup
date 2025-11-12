// src/main/java/com/busanit501/boot501/shop/dto/ItemImgDto.java
package com.busanit501.boot501.shop.dto;

import com.busanit501.boot501.shop.entity.ItemImg;
import lombok.Getter;
import lombok.Setter;
import org.modelmapper.ModelMapper;

@Getter @Setter
public class ItemImgDto {
    private Long id;
    private String imgName;
    private String oriImgName;
    private String imgUrl;
    private String repimgYn; // ← 엔티티 필드명과 맞춤

    private static final ModelMapper modelMapper = new ModelMapper();

    public static ItemImgDto of(ItemImg itemImg) {
        return modelMapper.map(itemImg, ItemImgDto.class);
    }
}
