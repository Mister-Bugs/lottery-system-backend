package com.misterbugs.engineer.lottery;

import com.misterbugs.engineer.exception.BusinessException;
import com.misterbugs.engineer.lottery.dto.CreateActivityRequest;
import com.misterbugs.engineer.lottery.dto.ImportUserRecordRequest;
import com.misterbugs.engineer.lottery.entity.LotteryActivity;
import com.misterbugs.engineer.lottery.entity.LotteryWinnerDetail;
import com.misterbugs.engineer.lottery.repository.LotteryActivityRepository;
import com.misterbugs.engineer.lottery.repository.LotteryUserRecordRepository;
import com.misterbugs.engineer.lottery.repository.LotteryWinnerDetailRepository;
import com.misterbugs.engineer.lottery.service.LotteryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class LotteryServiceTests {

    @Autowired
    private LotteryService lotteryService;

    @Autowired
    private LotteryActivityRepository activityRepository;

    @Autowired
    private LotteryUserRecordRepository userRecordRepository;

    @Autowired
    private LotteryWinnerDetailRepository winnerDetailRepository;

    private static final String PRIZE_JSON = """
            {
              "prizes": [
                {"code":"P1","name":"一等奖","level":1,"count":1},
                {"code":"P2","name":"二等奖","level":2,"count":2}
              ]
            }
            """;

    @BeforeEach
    void cleanup() {
        winnerDetailRepository.deleteAll();
        userRecordRepository.deleteAll();
        activityRepository.deleteAll();
    }

    @Test
    void createActivity_shouldPersistSuccessfully() {
        String code = "ACT-" + UUID.randomUUID();
        CreateActivityRequest req = new CreateActivityRequest(
                code,
                "测试活动",
                "第1期",
                PRIZE_JSON,
                "{\"allowRepeatWinInActivity\":false,\"dedupBy\":\"userId\"}",
                null,
                null
        );

        LotteryActivity activity = lotteryService.createActivity(req);

        assertNotNull(activity.getId());
        assertEquals(code, activity.getActivityCode());
        assertEquals("测试活动", activity.getName());
        assertEquals("第1期", activity.getRoundLabel());
    }

    @Test
    void importRecords_shouldCountSuccessAndDuplicate() {
        LotteryActivity activity = lotteryService.createActivity(new CreateActivityRequest(
                "ACT-" + UUID.randomUUID(),
                "导入测试活动",
                "第1期",
                PRIZE_JSON,
                null,
                null,
                null
        ));

        ImportUserRecordRequest request = new ImportUserRecordRequest(List.of(
                new ImportUserRecordRequest.Item(activity.getId(), "t-1", "u-1", "Tom", "comment", "c-1", null, null),
                new ImportUserRecordRequest.Item(activity.getId(), "t-2", "u-2", "Jerry", "comment", "c-2", null, null),
                new ImportUserRecordRequest.Item(activity.getId(), "t-1", "u-1", "Tom", "comment", "c-1", null, null)
        ));

        Map<String, Integer> result = lotteryService.importRecords(request);

        assertEquals(2, result.get("success"));
        assertEquals(1, result.get("duplicate"));
        assertEquals(0, result.get("failed"));
    }

    @Test
    void draw_shouldGenerateWinnersAndRespectNoRepeatWinRule() {
        LotteryActivity activity = lotteryService.createActivity(new CreateActivityRequest(
                "ACT-" + UUID.randomUUID(),
                "抽奖测试活动",
                "第1期",
                PRIZE_JSON,
                "{\"allowRepeatWinInActivity\":false,\"dedupBy\":\"userId\"}",
                null,
                null
        ));

        lotteryService.importRecords(new ImportUserRecordRequest(List.of(
                new ImportUserRecordRequest.Item(activity.getId(), "t-1", "u-1", "A", "comment", "c-1", null, null),
                new ImportUserRecordRequest.Item(activity.getId(), "t-2", "u-2", "B", "comment", "c-2", null, null),
                new ImportUserRecordRequest.Item(activity.getId(), "t-3", "u-3", "C", "comment", "c-3", null, null),
                new ImportUserRecordRequest.Item(activity.getId(), "t-4", "u-1", "A", "comment", "c-4", null, null)
        )));

        List<LotteryWinnerDetail> firstDraw = lotteryService.draw(activity.getId(), "tester");
        assertEquals(3, firstDraw.size(), "应按奖项配置抽出 3 个中奖结果");

        // 第二次抽奖时，由于不允许同活动重复中奖，且可用用户耗尽，应抛出异常
        BusinessException ex = assertThrows(BusinessException.class,
                () -> lotteryService.draw(activity.getId(), "tester2"));
        assertTrue(ex.getMessage().contains("no candidate left"));
    }
}
