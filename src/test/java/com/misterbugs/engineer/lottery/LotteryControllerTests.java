package com.misterbugs.engineer.lottery;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.misterbugs.engineer.lottery.dto.CreateActivityRequest;
import com.misterbugs.engineer.lottery.dto.DrawRequest;
import com.misterbugs.engineer.lottery.dto.ImportUserRecordRequest;
import com.misterbugs.engineer.lottery.repository.LotteryActivityRepository;
import com.misterbugs.engineer.lottery.repository.LotteryUserRecordRepository;
import com.misterbugs.engineer.lottery.repository.LotteryWinnerDetailRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class LotteryControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private LotteryActivityRepository activityRepository;

    @Autowired
    private LotteryUserRecordRepository userRecordRepository;

    @Autowired
    private LotteryWinnerDetailRepository winnerDetailRepository;

    @BeforeEach
    void cleanup() {
        winnerDetailRepository.deleteAll();
        userRecordRepository.deleteAll();
        activityRepository.deleteAll();
    }

    @Test
    void fullFlow_shouldWork() throws Exception {
        String activityCode = "ACT-" + UUID.randomUUID();
        String prizeJson = """
                {"prizes":[
                  {"code":"P1","name":"一等奖","level":1,"count":1},
                  {"code":"P2","name":"二等奖","level":2,"count":1}
                ]}
                """;

        CreateActivityRequest createReq = new CreateActivityRequest(
                activityCode,
                "接口测试活动",
                "第1期",
                prizeJson,
                "{\"allowRepeatWinInActivity\":false,\"dedupBy\":\"userId\"}",
                null,
                null
        );

        String createBody = mockMvc.perform(post("/api/lottery/activities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.activityCode").value(activityCode))
                .andReturn().getResponse().getContentAsString();

        Long activityId = objectMapper.readTree(createBody).path("data").path("id").asLong();

        ImportUserRecordRequest importReq = new ImportUserRecordRequest(List.of(
                new ImportUserRecordRequest.Item(activityId, "tk-1", "u-1", "A", "comment", "c-1", null, null),
                new ImportUserRecordRequest.Item(activityId, "tk-2", "u-2", "B", "comment", "c-2", null, null),
                new ImportUserRecordRequest.Item(activityId, "tk-3", "u-3", "C", "comment", "c-3", null, null)
        ));

        mockMvc.perform(post("/api/lottery/records/import")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(importReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.success").value(3));

        DrawRequest drawReq = new DrawRequest(activityId, "mockmvc-tester");

        mockMvc.perform(post("/api/lottery/draw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(drawReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.length()").value(2));

        mockMvc.perform(get("/api/lottery/activities/{activityId}/winners", activityId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.length()").value(2));

        mockMvc.perform(get("/api/lottery/activities/{activityId}/records", activityId)
                        .param("userId", "u-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
