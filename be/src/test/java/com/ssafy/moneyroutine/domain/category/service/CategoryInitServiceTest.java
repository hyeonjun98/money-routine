package com.ssafy.moneyroutine.domain.category.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.ssafy.moneyroutine.domain.category.entity.Category;
import com.ssafy.moneyroutine.domain.category.repository.CategoryRepository;
import com.ssafy.moneyroutine.global.ssafy.SsafyApiClient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CategoryInitServiceTest {

    @InjectMocks
    private CategoryInitService categoryInitService;

    @Mock
    private SsafyApiClient ssafyApiClient;

    @Mock
    private CategoryRepository categoryRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    @DisplayName("카테고리 초기화 성공 - 신규 카테고리 저장")
    void run_newCategories_savedAll() throws Exception {
        // given
        ObjectNode response = objectMapper.createObjectNode();
        ArrayNode recArray = objectMapper.createArrayNode();

        ObjectNode cat1 = objectMapper.createObjectNode();
        cat1.put("categoryId", "CG-001");
        cat1.put("categoryName", "주유");
        cat1.put("categoryDescription", "");

        ObjectNode cat2 = objectMapper.createObjectNode();
        cat2.put("categoryId", "CG-002");
        cat2.put("categoryName", "생활");
        cat2.put("categoryDescription", "음식점, 커피전문점");

        recArray.add(cat1);
        recArray.add(cat2);
        response.set("REC", recArray);

        given(ssafyApiClient.getCardCategoryList()).willReturn(response);
        given(categoryRepository.existsByCategoryId(anyString())).willReturn(false);
        given(categoryRepository.save(any(Category.class))).willAnswer(i -> i.getArgument(0));

        // when
        categoryInitService.run(null);

        // then
        verify(categoryRepository, times(2)).save(any(Category.class));
    }

    @Test
    @DisplayName("카테고리 초기화 - 이미 존재하는 카테고리는 저장 안 함")
    void run_existingCategories_notSaved() throws Exception {
        // given
        ObjectNode response = objectMapper.createObjectNode();
        ArrayNode recArray = objectMapper.createArrayNode();
        ObjectNode cat1 = objectMapper.createObjectNode();
        cat1.put("categoryId", "CG-001");
        cat1.put("categoryName", "주유");
        cat1.put("categoryDescription", "");
        recArray.add(cat1);
        response.set("REC", recArray);

        given(ssafyApiClient.getCardCategoryList()).willReturn(response);
        given(categoryRepository.existsByCategoryId("CG-001")).willReturn(true); // 이미 존재

        // when
        categoryInitService.run(null);

        // then
        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    @DisplayName("카테고리 초기화 - REC 없으면 저장 없음")
    void run_emptyResponse_nothingSaved() throws Exception {
        // given
        ObjectNode emptyResponse = objectMapper.createObjectNode();
        given(ssafyApiClient.getCardCategoryList()).willReturn(emptyResponse);

        // when
        categoryInitService.run(null);

        // then
        verify(categoryRepository, never()).save(any());
    }
}
