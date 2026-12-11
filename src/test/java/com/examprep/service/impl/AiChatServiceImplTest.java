package com.examprep.service.impl;

import com.examprep.dto.request.AiChatRequest;
import com.examprep.entity.AICallLog;
import com.examprep.entity.User;
import com.examprep.exception.AIServiceException;
import com.examprep.exception.BadRequestException;
import com.examprep.integration.ai.AiGateway;
import com.examprep.integration.ai.AiRawResponse;
import com.examprep.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AiChatServiceImplTest {

    @Mock private AiGateway aiGateway;
    @Mock private UserRepository userRepository;

    private AiChatServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new AiChatServiceImpl(aiGateway, userRepository, new ObjectMapper());
    }

    @Test
    void returnsProviderReplyAndSendsConversationToChatGateway() {
        User user = new User();
        when(userRepository.getReferenceById(7L)).thenReturn(user);
        when(aiGateway.executeWithRetryAndLog(
                eq(user), eq(AICallLog.CallType.CHAT), anyString(), anyString()))
                .thenReturn(new AiRawResponse("{\"reply\":\"Đạo hàm mô tả tốc độ biến thiên.\"}", 10, 12, "test-model"));

        var response = service.chat(7L, new AiChatRequest(List.of(
                new AiChatRequest.Message("user", "Giải thích đạo hàm"),
                new AiChatRequest.Message("assistant", "Bạn muốn biết phần nào?"),
                new AiChatRequest.Message("user", "Ý nghĩa hình học là gì?")
        )));

        assertEquals("Đạo hàm mô tả tốc độ biến thiên.", response.reply());
        ArgumentCaptor<String> promptCaptor = ArgumentCaptor.forClass(String.class);
        verify(aiGateway).executeWithRetryAndLog(
                eq(user), eq(AICallLog.CallType.CHAT), anyString(), promptCaptor.capture());
        org.junit.jupiter.api.Assertions.assertTrue(promptCaptor.getValue().contains("Ý nghĩa hình học là gì?"));
    }

    @Test
    void rejectsConversationThatDoesNotEndWithUserMessage() {
        AiChatRequest request = new AiChatRequest(List.of(
                new AiChatRequest.Message("assistant", "Câu trả lời trước")
        ));

        assertThrows(BadRequestException.class, () -> service.chat(7L, request));
        verifyNoInteractions(aiGateway, userRepository);
    }

    @Test
    void rejectsMalformedProviderReply() {
        User user = new User();
        when(userRepository.getReferenceById(7L)).thenReturn(user);
        when(aiGateway.executeWithRetryAndLog(
                eq(user), eq(AICallLog.CallType.CHAT), anyString(), anyString()))
                .thenReturn(new AiRawResponse("not json", null, null, "test-model"));

        assertThrows(AIServiceException.class,
                () -> service.chat(7L, new AiChatRequest(List.of(
                        new AiChatRequest.Message("user", "Xin chào")
                ))));
    }
}
