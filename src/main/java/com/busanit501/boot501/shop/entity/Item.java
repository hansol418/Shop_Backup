// src/main/java/com/busanit501/boot501/shop/entity/Item.java
package com.busanit501.boot501.shop.entity;

import com.busanit501.boot501.shop.constant.ItemSellStatus;
import com.busanit501.boot501.shop.dto.ItemFormDto;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name="item")
@Getter @Setter
@ToString(exclude = "itemDetail") // LOB 과다로그 방지
public class Item extends BaseEntity {

    @Id
    @Column(name="item_id")
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;       // 상품 코드

    @Column(nullable = false, length = 50)
    @NotBlank
    private String itemNm; // 상품명

    @Column(name="price", nullable = false)
    @Min(0)
    private int price; // 가격

    @Column(nullable = false)
    @Min(0)
    private int stockNumber; // 재고수량

    @Lob
    @Column(nullable = false)
    private String itemDetail; // 상품 상세 설명

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ItemSellStatus itemSellStatus = ItemSellStatus.SELL; // 기본 판매 상태

    public void updateItem(ItemFormDto dto){
        this.itemNm = dto.getItemNm();
        this.price = dto.getPrice();
        this.stockNumber = dto.getStockNumber();
        this.itemDetail = dto.getItemDetail();
        this.itemSellStatus = dto.getItemSellStatus();
    }

    public void removeStock(int count){
        int rest = this.stockNumber - count;
        if(rest < 0){
            throw new IllegalStateException("재고 부족 (현재 재고: " + this.stockNumber + ")");
        }
        this.stockNumber = rest;
        if(this.stockNumber == 0) this.itemSellStatus = ItemSellStatus.SOLD_OUT;
    }

    public void addStock(int count){
        this.stockNumber += count;
        if(this.stockNumber > 0 && this.itemSellStatus == ItemSellStatus.SOLD_OUT) {
            this.itemSellStatus = ItemSellStatus.SELL;
        }
    }
}
