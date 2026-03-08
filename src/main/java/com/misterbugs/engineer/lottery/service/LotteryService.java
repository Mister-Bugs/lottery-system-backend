package com.misterbugs.engineer.lottery.service;

import com.misterbugs.engineer.lottery.dto.CreateActivityRequest;
import com.misterbugs.engineer.lottery.dto.ImportUserRecordRequest;
import com.misterbugs.engineer.lottery.entity.LotteryActivity;
import com.misterbugs.engineer.lottery.entity.LotteryUserRecord;
import com.misterbugs.engineer.lottery.entity.LotteryWinnerDetail;

import java.util.List;
import java.util.Map;

public interface LotteryService {
    LotteryActivity createActivity(CreateActivityRequest request);
    LotteryActivity getActivity(Long activityId);
    Map<String, Integer> importRecords(ImportUserRecordRequest request);
    List<LotteryWinnerDetail> draw(Long activityId, String operator);
    List<LotteryWinnerDetail> listWinners(Long activityId);
    List<LotteryUserRecord> listUserRecords(Long activityId, String userId);
}
