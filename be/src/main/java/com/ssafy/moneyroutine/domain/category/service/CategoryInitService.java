package com.ssafy.moneyroutine.domain.category.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.ssafy.moneyroutine.domain.category.entity.Category;
import com.ssafy.moneyroutine.domain.category.repository.CategoryRepository;
import com.ssafy.moneyroutine.global.ssafy.SsafyApiClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryInitService implements ApplicationRunner {

    private final SsafyApiClient ssafyApiClient;
    private final CategoryRepository categoryRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        log.debug("카테고리 초기화 시작");

        JsonNode response;
        try {
            response = ssafyApiClient.getCardCategoryList();
        } catch (Exception e) {
            log.warn("카테고리 초기화 실패 (SSAFY API 호출 오류) - 앱은 정상 구동: {}", e.getMessage());
            return;
        }
        JsonNode recNode = response.path("REC");

        if (recNode.isMissingNode() || !recNode.isArray()) {
            log.debug("카테고리 데이터 없음");
            return;
        }

        int saved = 0;
        for (JsonNode categoryNode : recNode) {
            String categoryId = categoryNode.path("categoryId").asText();
            String categoryName = categoryNode.path("categoryName").asText();
            String categoryDescription = categoryNode.path("categoryDescription").asText();

            if (!categoryRepository.existsByCategoryId(categoryId)) {
                categoryRepository.save(Category.builder()
                        .categoryId(categoryId)
                        .categoryName(categoryName)
                        .description(categoryDescription)
                        .build());
                saved++;
            }
        }

        log.debug("카테고리 초기화 완료: {}건 저장", saved);
    }
}
