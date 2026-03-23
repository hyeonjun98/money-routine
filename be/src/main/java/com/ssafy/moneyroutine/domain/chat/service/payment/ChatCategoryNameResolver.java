package com.ssafy.moneyroutine.domain.chat.service.payment;

import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class ChatCategoryNameResolver {

    private static final String ETC = "기타";

    private static final Map<String, String> CATEGORY_NAMES = Map.of(
            "CG-9ca85f66311a23d", "생활",
            "CG-4fa85f6455cad4a", "교통",
            "CG-4fa85f6425ad1d3", "대형마트",
            "CG-3fa85f6425e811e", "주유",
            "CG-7fa85f6425bc311", "통신",
            "CG-8fa85f6425e1123", "해외",
            "CG-6dd85f6425ez11o", "교육/육아"
    );

    public String resolveName(String categoryId) {
        if (categoryId == null || categoryId.isBlank() || "NONE".equals(categoryId)) {
            return ETC;
        }
        return CATEGORY_NAMES.getOrDefault(categoryId, ETC);
    }
}

