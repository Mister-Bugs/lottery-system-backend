package com.misterbugs.engineer.lottery.controller;

import com.misterbugs.engineer.common.ApiResponse;
import com.misterbugs.engineer.lottery.dto.CreateActivityRequest;
import com.misterbugs.engineer.lottery.dto.DrawRequest;
import com.misterbugs.engineer.lottery.dto.ImportUserRecordRequest;
import com.misterbugs.engineer.lottery.entity.LotteryActivity;
import com.misterbugs.engineer.lottery.entity.LotteryUserRecord;
import com.misterbugs.engineer.lottery.entity.LotteryWinnerDetail;
import com.misterbugs.engineer.lottery.service.LotteryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "Lottery")
@RestController
@RequestMapping("/api/lottery")
public class LotteryController {

    private final LotteryService lotteryService;

    public LotteryController(LotteryService lotteryService) {
        this.lotteryService = lotteryService;
    }

    @Operation(summary = "Create lottery activity")
    @PostMapping("/activities")
    public ApiResponse<LotteryActivity> createActivity(@RequestBody @Valid CreateActivityRequest request) {
        return ApiResponse.ok("activity created", lotteryService.createActivity(request));
    }

    @Operation(summary = "Get lottery activity")
    @GetMapping("/activities/{activityId}")
    public ApiResponse<LotteryActivity> getActivity(@PathVariable Long activityId) {
        return ApiResponse.ok("ok", lotteryService.getActivity(activityId));
    }

    @Operation(summary = "Import participant records")
    @PostMapping("/records/import")
    public ApiResponse<Map<String, Integer>> importRecords(@RequestBody @Valid ImportUserRecordRequest request) {
        return ApiResponse.ok("import done", lotteryService.importRecords(request));
    }

    @Operation(summary = "Draw winners")
    @PostMapping("/draw")
    public ApiResponse<List<LotteryWinnerDetail>> draw(@RequestBody @Valid DrawRequest request) {
        return ApiResponse.ok("draw done", lotteryService.draw(request.activityId(), request.operator()));
    }

    @Operation(summary = "List winners by activity")
    @GetMapping("/activities/{activityId}/winners")
    public ApiResponse<List<LotteryWinnerDetail>> listWinners(@PathVariable Long activityId) {
        return ApiResponse.ok("ok", lotteryService.listWinners(activityId));
    }

    @Operation(summary = "List user records by activity")
    @GetMapping("/activities/{activityId}/records")
    public ApiResponse<List<LotteryUserRecord>> listRecords(@PathVariable Long activityId,
                                                            @RequestParam(required = false) String userId) {
        return ApiResponse.ok("ok", lotteryService.listUserRecords(activityId, userId));
    }
}
