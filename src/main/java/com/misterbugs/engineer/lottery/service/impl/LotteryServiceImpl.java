package com.misterbugs.engineer.lottery.service.impl;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.misterbugs.engineer.common.ErrorCode;
import com.misterbugs.engineer.exception.BusinessException;
import com.misterbugs.engineer.lottery.dto.CreateActivityRequest;
import com.misterbugs.engineer.lottery.dto.ImportUserRecordRequest;
import com.misterbugs.engineer.lottery.entity.LotteryActivity;
import com.misterbugs.engineer.lottery.entity.LotteryUserRecord;
import com.misterbugs.engineer.lottery.entity.LotteryWinnerDetail;
import com.misterbugs.engineer.lottery.repository.LotteryActivityRepository;
import com.misterbugs.engineer.lottery.repository.LotteryUserRecordRepository;
import com.misterbugs.engineer.lottery.repository.LotteryWinnerDetailRepository;
import com.misterbugs.engineer.lottery.service.LotteryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class LotteryServiceImpl implements LotteryService {

    private final LotteryActivityRepository activityRepository;
    private final LotteryUserRecordRepository userRecordRepository;
    private final LotteryWinnerDetailRepository winnerDetailRepository;
    private final ObjectMapper objectMapper;

    public LotteryServiceImpl(LotteryActivityRepository activityRepository,
                              LotteryUserRecordRepository userRecordRepository,
                              LotteryWinnerDetailRepository winnerDetailRepository,
                              ObjectMapper objectMapper) {
        this.activityRepository = activityRepository;
        this.userRecordRepository = userRecordRepository;
        this.winnerDetailRepository = winnerDetailRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public LotteryActivity createActivity(CreateActivityRequest request) {
        activityRepository.findByActivityCode(request.activityCode()).ifPresent(a -> {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "activityCode already exists");
        });

        validatePrizeConfig(request.prizeConfigJson());

        LotteryActivity activity = new LotteryActivity();
        activity.setActivityCode(request.activityCode());
        activity.setName(request.name());
        activity.setRoundLabel(request.roundLabel());
        activity.setStatus(0);
        activity.setPrizeConfigJson(request.prizeConfigJson());
        activity.setRuleConfigJson(request.ruleConfigJson());
        activity.setStartTime(request.startTime());
        activity.setEndTime(request.endTime());
        return activityRepository.save(activity);
    }

    @Override
    public LotteryActivity getActivity(Long activityId) {
        return activityRepository.findById(activityId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "activity not found"));
    }

    @Override
    @Transactional
    public Map<String, Integer> importRecords(ImportUserRecordRequest request) {
        int success = 0;
        int duplicate = 0;
        int failed = 0;

        for (ImportUserRecordRequest.Item item : request.items()) {
            try {
                if (item.activityId() == null || item.ticketId() == null || item.userId() == null) {
                    failed++;
                    continue;
                }
                if (userRecordRepository.existsByTicketId(item.ticketId())) {
                    duplicate++;
                    continue;
                }
                LotteryUserRecord record = new LotteryUserRecord();
                record.setActivityId(item.activityId());
                record.setTicketId(item.ticketId());
                record.setUserId(item.userId());
                record.setUserName(item.userName());
                record.setEventType("imported");
                record.setSourceType(item.sourceType());
                record.setSourceId(item.sourceId());
                record.setSourceTime(parseTime(item.sourceTime()));
                record.setExtraJson(item.extraJson());
                userRecordRepository.save(record);
                success++;
            } catch (Exception e) {
                failed++;
            }
        }
        return Map.of("success", success, "duplicate", duplicate, "failed", failed);
    }

    @Override
    @Transactional
    public List<LotteryWinnerDetail> draw(Long activityId, String operator) {
        LotteryActivity activity = getActivity(activityId);

        PrizeConfig prizeConfig = parsePrizeConfig(activity.getPrizeConfigJson());
        RuleConfig ruleConfig = parseRuleConfig(activity.getRuleConfigJson());

        List<LotteryUserRecord> imported = userRecordRepository.findByActivityIdAndEventType(activityId, "imported");
        if (imported.isEmpty()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "no candidate records");
        }

        List<LotteryUserRecord> candidate = deduplicate(imported, ruleConfig.dedupBy);

        if (!ruleConfig.allowRepeatWinInActivity) {
            Set<String> wonUsers = winnerDetailRepository.findByActivityId(activityId).stream()
                    .map(LotteryWinnerDetail::getUserId)
                    .collect(Collectors.toSet());
            candidate = new ArrayList<>(candidate.stream().filter(c -> !wonUsers.contains(c.getUserId())).toList());
        }

        if (candidate.isEmpty()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "no candidate left after rule filtering");
        }

        int batchNo = Optional.ofNullable(winnerDetailRepository.findMaxBatchNoByActivityId(activityId)).orElse(0) + 1;

        List<LotteryWinnerDetail> winners = new ArrayList<>();
        Collections.shuffle(candidate);
        int cursor = 0;

        List<LotteryUserRecord> eligible = new ArrayList<>(candidate);
        for (PrizeItem prize : prizeConfig.prizes) {
            for (int i = 0; i < prize.count && cursor < eligible.size(); i++) {
                LotteryUserRecord pick = eligible.get(cursor++);
                LotteryWinnerDetail winner = new LotteryWinnerDetail();
                winner.setActivityId(activityId);
                winner.setUserId(pick.getUserId());
                winner.setUserName(pick.getUserName());
                winner.setTicketId(pick.getTicketId());
                winner.setPrizeCode(prize.code);
                winner.setPrizeName(prize.name);
                winner.setPrizeLevel(prize.level);
                winner.setDrawBatchNo(batchNo);
                winner.setWinnerStatus("won");
                winners.add(winner);

                LotteryUserRecord drawEvent = new LotteryUserRecord();
                drawEvent.setActivityId(activityId);
                drawEvent.setTicketId(pick.getTicketId() + "#draw#" + batchNo + "#" + prize.code);
                drawEvent.setUserId(pick.getUserId());
                drawEvent.setUserName(pick.getUserName());
                drawEvent.setEventType("drawn");
                drawEvent.setSourceType("system");
                drawEvent.setSourceId(operator == null ? "system" : operator);
                drawEvent.setSourceTime(LocalDateTime.now());
                drawEvent.setExtraJson("{\"batchNo\":" + batchNo + ",\"prizeCode\":\"" + prize.code + "\"}");
                userRecordRepository.save(drawEvent);
            }
        }

        if (winners.isEmpty()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "no winners generated");
        }

        return winnerDetailRepository.saveAll(winners);
    }

    @Override
    public List<LotteryWinnerDetail> listWinners(Long activityId) {
        return winnerDetailRepository.findByActivityId(activityId);
    }

    @Override
    public List<LotteryUserRecord> listUserRecords(Long activityId, String userId) {
        if (userId == null || userId.isBlank()) {
            return userRecordRepository.findByActivityIdAndEventType(activityId, "imported");
        }
        return userRecordRepository.findByActivityIdAndUserId(activityId, userId);
    }

    private LocalDateTime parseTime(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(value);
        } catch (Exception ignore) {
            return null;
        }
    }

    private List<LotteryUserRecord> deduplicate(List<LotteryUserRecord> source, String mode) {
        Map<String, LotteryUserRecord> map = new LinkedHashMap<>();
        for (LotteryUserRecord item : source) {
            String key = "ticketId".equalsIgnoreCase(mode) ? item.getTicketId() : item.getUserId();
            map.putIfAbsent(key, item);
        }
        return new ArrayList<>(map.values());
    }

    private void validatePrizeConfig(String json) {
        parsePrizeConfig(json);
    }

    private PrizeConfig parsePrizeConfig(String json) {
        try {
            PrizeConfig cfg = objectMapper.readValue(json, PrizeConfig.class);
            if (cfg.prizes == null || cfg.prizes.isEmpty()) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "prize config is empty");
            }
            return cfg;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "invalid prizeConfigJson");
        }
    }

    private RuleConfig parseRuleConfig(String json) {
        if (json == null || json.isBlank()) {
            return new RuleConfig();
        }
        try {
            return objectMapper.readValue(json, RuleConfig.class);
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "invalid ruleConfigJson");
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    static class PrizeConfig {
        public List<PrizeItem> prizes = new ArrayList<>();
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    static class PrizeItem {
        public String code;
        public String name;
        public Integer level;
        public Integer count;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    static class RuleConfig {
        public boolean allowRepeatWinInActivity = false;
        public String dedupBy = "userId";
    }
}
