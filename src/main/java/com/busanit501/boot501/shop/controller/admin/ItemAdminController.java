package com.busanit501.boot501.shop.controller.admin;

import com.busanit501.boot501.shop.dto.ItemFormDto;
import com.busanit501.boot501.shop.dto.ItemSearchDto;
import com.busanit501.boot501.shop.entity.Item;
import com.busanit501.boot501.shop.service.ItemService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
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

@Controller
@RequestMapping("/admin/item")
@RequiredArgsConstructor
@Log4j2
public class ItemAdminController {

    private final ItemService itemService;

    // 상품 등록 페이지
    @GetMapping("/new")
    public String itemForm(Model model) {
        model.addAttribute("itemFormDto", new ItemFormDto());
        return "admin/item/itemForm";
    }

    // 상품 등록 처리
    @PostMapping("/new")
    public String itemNew(@Valid @ModelAttribute("itemFormDto") ItemFormDto itemFormDto,
                          BindingResult bindingResult,
                          @RequestParam("itemImgFile") List<MultipartFile> itemImgFileList,
                          Model model) {

        if (bindingResult.hasErrors()) {
            log.warn("상품 등록 유효성 에러 발생");
            return "admin/item/itemForm";
        }

        try {
            itemService.saveItem(itemFormDto, itemImgFileList);
        } catch (Exception e) {
            log.error("상품 등록 중 오류 발생: {}", e.getMessage(), e);
            model.addAttribute("errorMessage", "상품 등록 중 오류가 발생했습니다.");
            return "admin/item/itemForm";
        }

        return "redirect:/admin/item/list";
    }

    // 상품 목록 페이지 (페이징)
    @GetMapping({"/list", "/list/{page}"})
    public String itemList(@PathVariable("page") Optional<Integer> page, Model model) {

        int pageNum = page.orElse(0);
        Pageable pageable = PageRequest.of(pageNum, 10);

        // 검색조건은 일단 비워서 전체 조회 (기존 구조 최대한 유지)
        ItemSearchDto searchDto = new ItemSearchDto();

        Page<Item> items = itemService.getAdminItemPage(searchDto, pageable);
        model.addAttribute("items", items);
        model.addAttribute("maxPage", 5);

        return "admin/item/itemList";
    }

    // 상품 수정 페이지
    @GetMapping("/{id}/edit")
    public String editItem(@PathVariable("id") Long id, Model model) {
        try {
            ItemFormDto itemFormDto = itemService.getItemDtl(id);
            model.addAttribute("itemFormDto", itemFormDto);
        } catch (EntityNotFoundException e) {
            model.addAttribute("errorMessage", "존재하지 않는 상품입니다.");
            model.addAttribute("itemFormDto", new ItemFormDto());
        }
        return "admin/item/itemForm";
    }

    // 상품 수정 처리
    @PostMapping("/{id}/edit")
    public String updateItem(@Valid @ModelAttribute("itemFormDto") ItemFormDto itemFormDto,
                             BindingResult bindingResult,
                             @RequestParam("itemImgFile") List<MultipartFile> itemImgFileList,
                             Model model) {

        if (bindingResult.hasErrors()) {
            return "admin/item/itemForm";
        }

        try {
            itemService.updateItem(itemFormDto, itemImgFileList);
        } catch (Exception e) {
            model.addAttribute("errorMessage", "상품 수정 중 오류가 발생했습니다.");
            return "admin/item/itemForm";
        }

        return "redirect:/admin/item/list";
    }

    // 상품 삭제
    @PostMapping("/{id}/delete")
    public String deleteItem(@PathVariable("id") Long id, Model model) {
        try {
            itemService.deleteItem(id);
        } catch (IllegalStateException e) {
            // FK 제약 등으로 삭제 불가 시 메시지 표시 후 리스트로
            model.addAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            model.addAttribute("errorMessage", "상품 삭제 중 오류가 발생했습니다.");
        }
        return "redirect:/admin/item/list";
    }
}
