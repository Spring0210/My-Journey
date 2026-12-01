package com.myjourney.controller;

import com.myjourney.exception.AppException;
import com.myjourney.service.UserDateService;
import com.myjourney.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Wiring tests for PUT /api/profile/timezone. Zone validation itself is
// covered by UserDateServiceTest; here we only check auth + delegation.
// Same pattern as McpTokenControllerTest.
@SpringBootTest
@AutoConfigureMockMvc
class UserTimezoneControllerTest {

    @Autowired private MockMvc mvc;

    @MockitoBean private UserDateService userDateService;
    @MockitoBean private JwtUtil jwtUtil;

    @BeforeEach
    void stubAuth() {
        when(jwtUtil.extractUserIdFromHeader(any())).thenReturn(7);
        when(jwtUtil.extractUserId(any())).thenReturn(7);
        when(jwtUtil.validateToken(any())).thenReturn(true);
    }

    @Test
    void updateTimezone_delegatesToServiceAndReturns204() throws Exception {
        mvc.perform(put("/api/profile/timezone")
                        .header("Authorization", "Bearer jwt")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"timezone\":\"America/Los_Angeles\"}"))
                .andExpect(status().isNoContent());

        verify(userDateService).updateTimezone(7, "America/Los_Angeles");
    }

    @Test
    void updateTimezone_invalidZoneReturns400() throws Exception {
        doThrow(new AppException(HttpStatus.BAD_REQUEST, "Unknown timezone"))
                .when(userDateService).updateTimezone(7, "Nope/Nope");

        mvc.perform(put("/api/profile/timezone")
                        .header("Authorization", "Bearer jwt")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"timezone\":\"Nope/Nope\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateTimezone_withoutAuthReturns401() throws Exception {
        when(jwtUtil.extractUserIdFromHeader(any())).thenReturn(null);
        when(jwtUtil.validateToken(any())).thenReturn(false);

        mvc.perform(put("/api/profile/timezone")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"timezone\":\"Asia/Shanghai\"}"))
                .andExpect(status().is4xxClientError());

        verifyNoInteractions(userDateService);
    }
}
