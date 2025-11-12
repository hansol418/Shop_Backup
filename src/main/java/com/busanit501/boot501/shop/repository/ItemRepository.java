// src/main/java/com/busanit501/boot501/shop/repository/ItemRepository.java
package com.busanit501.boot501.shop.repository;

import com.busanit501.boot501.shop.entity.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

public interface ItemRepository extends JpaRepository<Item, Long>,
        QuerydslPredicateExecutor<Item>, ItemRepositoryCustom {
}
