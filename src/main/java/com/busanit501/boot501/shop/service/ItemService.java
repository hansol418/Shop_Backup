// src/main/java/com/busanit501/boot501/shop/service/ItemService.java
package com.busanit501.boot501.shop.service;

import com.busanit501.boot501.shop.dto.ItemFormDto;
import com.busanit501.boot501.shop.dto.ItemImgDto;
import com.busanit501.boot501.shop.dto.ItemSearchDto;
import com.busanit501.boot501.shop.dto.MainItemDto;
import com.busanit501.boot501.shop.entity.Item;
import com.busanit501.boot501.shop.entity.ItemImg;
import com.busanit501.boot501.shop.repository.ItemImgRepository;
import com.busanit501.boot501.shop.repository.ItemRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class ItemService {

    private final ItemRepository itemRepository;
    private final ItemImgService itemImgService;
    private final ItemImgRepository itemImgRepository;

    /** 관리자: 상품 등록 */
    public Long saveItem(ItemFormDto dto, List<MultipartFile> imgFiles) throws Exception{
        // 상품 저장
        Item item = dto.createItem();
        itemRepository.save(item);

        // 이미지 저장 (0번을 대표 Y로)
        for (int i = 0; i < imgFiles.size(); i++) {
            ItemImg img = new ItemImg();
            img.setItem(item);
            img.setRepimgYn(i == 0 ? "Y" : "N");
            itemImgService.saveItemImg(img, imgFiles.get(i));
        }
        return item.getId();
    }

    /** 관리자/사용자: 단건 상세 DTO (기존 컨트롤러가 사용하는 메서드) */
    @Transactional(readOnly = true)
    public ItemFormDto getItemDtl(Long itemId){
        List<ItemImg> imgList = itemImgRepository.findByItemIdOrderByIdAsc(itemId);
        List<ItemImgDto> imgDtoList = new ArrayList<>();
        for (ItemImg im : imgList) imgDtoList.add(ItemImgDto.of(im));

        Item item = itemRepository.findById(itemId).orElseThrow(EntityNotFoundException::new);
        ItemFormDto dto = ItemFormDto.of(item);
        dto.setItemImgDtoList(imgDtoList);
        return dto;
    }

    /** 관리자: 수정 */
    public Long updateItem(ItemFormDto dto, List<MultipartFile> imgFiles) throws Exception{
        Item item = itemRepository.findById(dto.getId()).orElseThrow(EntityNotFoundException::new);
        item.updateItem(dto);

        List<Long> imgIds = dto.getItemImgIds();
        // 기존 인덱스 매칭 가정 유지(최소 변경)
        for (int i = 0; i < imgFiles.size(); i++) {
            itemImgService.updateItemImg(imgIds.get(i), imgFiles.get(i));
        }
        return item.getId();
    }

    /** 관리자: 목록(검색/페이징) */
    @Transactional(readOnly = true)
    public Page<Item> getAdminItemPage(ItemSearchDto dto, Pageable pageable){
        return itemRepository.getAdminItemPage(dto, pageable);
    }

    /** 사용자: 메인/목록(검색/페이징) */
    @Transactional(readOnly = true)
    public Page<MainItemDto> getMainItemPage(ItemSearchDto dto, Pageable pageable){
        return itemRepository.getMainItemPage(dto, pageable);
    }

    /* =========================
       컨트롤러 호환용 래퍼 메서드
       (최소 변경으로 에러 제거)
       ========================= */

    /** 컨트롤러가 기대하는 이름: 전체 목록 */
    @Transactional(readOnly = true)
    public List<Item> getAllItems() {
        return itemRepository.findAll();
    }

    /** 컨트롤러가 기대하는 이름: 상세 */
    @Transactional(readOnly = true)
    public ItemFormDto getItemDetail(Long itemId) {
        return getItemDtl(itemId); // 기존 메서드 재사용
    }

    /** 컨트롤러가 기대하는 이름: 삭제 */
    public void deleteItem(Long itemId) {
        try {
            // 1) 이미지 파일/레코드 정리 (체크 예외 발생 가능)
            itemImgService.deleteItemImg(itemId);

            // 2) 아이템 삭제 (FK 제약 시 DataIntegrityViolationException)
            itemRepository.deleteById(itemId);

        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("해당 상품을 참조하는 장바구니/주문 데이터가 있어 삭제할 수 없습니다.", e);

        } catch (Exception e) { // deleteItemImg가 throws Exception 이므로 처리
            throw new IllegalStateException("상품 이미지 삭제 중 오류가 발생했습니다.", e);
        }
    }
}
