package com.ssafy.moneyroutine.domain.chat.service.response;

import java.util.List;
import java.util.Optional;

import com.ssafy.moneyroutine.domain.chat.entity.ChatAnalysisResult;
import com.ssafy.moneyroutine.domain.chat.entity.ChatIntentType;
import com.ssafy.moneyroutine.domain.chat.entity.ChatPaymentContext;
import com.ssafy.moneyroutine.domain.chat.entity.ChatResponseStrategyInput;
import com.ssafy.moneyroutine.domain.chat.service.intent.ChatResponseStrategy;
import com.ssafy.moneyroutine.domain.chat.service.intent.ChatResponseTextFormatter;
import org.springframework.stereotype.Component;

@Component
public class CategoryIntentResponseStrategy implements ChatResponseStrategy {

    @Override
    public ChatIntentType supports() {
        return ChatIntentType.CATEGORY;
    }

    @Override
    public String respond(ChatResponseStrategyInput input) {
        ChatPaymentContext context = input.context();
        List<ChatAnalysisResult.CategorySpending> categories = context.analysis().categories();

        if (categories.isEmpty()) {
            return "카테고리별 집계 데이터가 없습니다.";
        }

        Optional<ChatAnalysisResult.CategorySpending> requestedCategory = findRequestedCategory(
                categories, input.userMessage());
        if (requestedCategory.isPresent()) {
            ChatAnalysisResult.CategorySpending category = requestedCategory.get();
            return String.format("'%s' 카테고리 지출은 %,d원(%d건)으로 전체의 %.1f%%입니다.",
                    category.categoryName(),
                    category.amount(),
                    category.count(),
                    category.percent());
        }

        String topCategories = ChatResponseTextFormatter.formatCategoryLines(categories, 3);
        ChatAnalysisResult.CategorySpending top = context.analysis().topCategory();

        return String.format("카테고리별 지출 상위는 %s 입니다. 최다 카테고리는 '%s'(%.1f%%)입니다.",
                topCategories,
                top.categoryName(),
                top.percent());
    }

    private Optional<ChatAnalysisResult.CategorySpending> findRequestedCategory(
            List<ChatAnalysisResult.CategorySpending> categories,
            String userMessage
    ) {
        if (userMessage == null || userMessage.isBlank()) {
            return Optional.empty();
        }
        return categories.stream()
                .filter(category -> category.categoryName() != null && userMessage.contains(category.categoryName()))
                .findFirst();
    }
}
