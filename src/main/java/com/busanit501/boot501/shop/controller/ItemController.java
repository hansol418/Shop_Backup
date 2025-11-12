// src/main/java/com/busanit501/boot501/shop/controller/ItemController.java
package com.busanit501.boot501.shop.controller;

import com.busanit501.boot501.shop.dto.ItemFormDto;
import com.busanit501.boot501.shop.dto.ItemSearchDto;
import com.busanit501.boot501.shop.entity.Item;
import com.busanit501.boot501.shop.service.ItemService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

//@Controller
//@RequiredArgsConstructor
//public class ItemController {
//
//    private final ItemService itemService;
//
//    // ADMIN: 신규 폼
//    @GetMapping("/admin/item/new")
//    public String itemForm(Model model){
//        model.addAttribute("itemFormDto", new ItemFormDto());
//        return "shop/item/itemForm";
//    }
//
//    // ADMIN: 등록
//    @PostMapping("/admin/item/new")
//    public String itemNew(@Valid ItemFormDto dto,
//                          BindingResult bindingResult,
//                          Model model,
//                          @RequestParam("itemImgFile") List<MultipartFile> imgFiles){
//
//        if(bindingResult.hasErrors()){
//            return "shop/item/itemForm";
//        }
//        if(imgFiles.isEmpty() || imgFiles.get(0).isEmpty()){
//            model.addAttribute("errorMessage", "첫번째 상품 이미지는 필수 입력 값 입니다.");
//            return "shop/item/itemForm";
//        }
//
//        try {
//            itemService.saveItem(dto, imgFiles);
//        } catch (Exception e){
//            model.addAttribute("errorMessage", "상품 등록 중 에러가 발생하였습니다.");
//            return "shop/item/itemForm";
//        }
//        return "redirect:/";
//    }
//
//    // ADMIN: 수정 폼
//    @GetMapping("/admin/item/{itemId}")
//    public String itemDtlAdmin(@PathVariable Long itemId, Model model){
//        try {
//            ItemFormDto dto = itemService.getItemDtl(itemId);
//            model.addAttribute("itemFormDto", dto);
//        } catch(EntityNotFoundException e){
//            model.addAttribute("errorMessage", "존재하지 않는 상품 입니다.");
//            model.addAttribute("itemFormDto", new ItemFormDto());
//            return "shop/item/itemForm";
//        }
//        return "shop/item/itemForm";
//    }
//
//    // ADMIN: 수정
//    @PostMapping("/admin/item/{itemId}")
//    public String itemUpdate(@Valid ItemFormDto dto,
//                             BindingResult bindingResult,
//                             @RequestParam("itemImgFile") List<MultipartFile> imgFiles,
//                             Model model){
//        if(bindingResult.hasErrors()){
//            return "shop/item/itemForm";
//        }
//        if(imgFiles.isEmpty() || imgFiles.get(0).isEmpty()){
//            model.addAttribute("errorMessage", "첫번째 상품 이미지는 필수 입력 값 입니다.");
//            return "shop/item/itemForm";
//        }
//
//        try {
//            itemService.updateItem(dto, imgFiles);
//        } catch (Exception e){
//            model.addAttribute("errorMessage", "상품 수정 중 에러가 발생하였습니다.");
//            return "shop/item/itemForm";
//        }
//        return "redirect:/";
//    }
//
//    // ADMIN: 목록(검색/페이징)
//    @GetMapping({"/admin/items", "/admin/items/{page}"})
//    public String itemManage(ItemSearchDto dto,
//                             @PathVariable("page") Optional<Integer> page,
//                             Model model){
//        Pageable pageable = PageRequest.of(page.orElse(0), 3);
//        Page<Item> items = itemService.getAdminItemPage(dto, pageable);
//
//        model.addAttribute("items", items);
//        model.addAttribute("itemSearchDto", dto);
//        model.addAttribute("maxPage", 5);
//        return "shop/item/itemMng";
//    }
//
//    // USER: 상세
//    @GetMapping("/item/{itemId}")
//    public String itemDtlUser(Model model, @PathVariable Long itemId){
//        ItemFormDto dto = itemService.getItemDtl(itemId);
//        model.addAttribute("item", dto); // 기존 뷰 호환 위해 유지
//        return "shop/item/itemDtl";
//    }
//}
