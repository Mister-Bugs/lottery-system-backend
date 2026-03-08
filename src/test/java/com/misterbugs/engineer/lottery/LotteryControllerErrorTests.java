package com.misterbugs.engineer.lottery;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.misterbugs.engineer.lottery.dto.CreateActivityRequest;
import com.misterbugs.engineer.lottery.dto.DrawRequest;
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

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class LotteryControllerErrorTests {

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
    void createActivity_shouldFailWhenPrizeConfigInvalid() throws Exception {
        CreateActivityRequest req = new CreateActivityRequest(
                "ACT-" + UUID.randomUUID(),
                "非法活动",
                "第1期",
                "{bad-json}",
                null,
                null,
                null
        );

        mockMvc.perform(post("/api/lottery/activities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void draw_shouldFailWhenActivityNotFound() throws Exception {
        DrawRequest req = new DrawRequest(999999L, "tester");

        mockMvc.perform(post("/api/lottery/draw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void draw_shouldFailWhenNoCandidateRecord() throws Exception {
        String prizeJson = """
                {"prizes":[{"code":"P1","name":"一等奖","level":1,"count":1}]}
                """;

        CreateActivityRequest createReq = new CreateActivityRequest(
                "ACT-" + UUID.randomUUID(),
                "空候选活动",
                "第1期",
                prizeJson,
                null,
                null,
                null
        );

        String createBody = mockMvc.perform(post("/api/lottery/activities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        Long activityId = objectMapper.readTree(createBody).path("data").path("id").asLong();

        DrawRequest drawReq = new DrawRequest(activityId, "tester");
        mockMvc.perform(post("/api/lottery/draw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(drawReq)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"));
    }
}
