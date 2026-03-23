package com.ssafy.moneyroutine.domain.chat.service.intent;

import com.ssafy.moneyroutine.domain.chat.entity.ChatIntentType;
import com.ssafy.moneyroutine.domain.chat.entity.ChatResponseStrategyInput;

public interface ChatResponseStrategy {

    ChatIntentType supports();

    String respond(ChatResponseStrategyInput input);
}
