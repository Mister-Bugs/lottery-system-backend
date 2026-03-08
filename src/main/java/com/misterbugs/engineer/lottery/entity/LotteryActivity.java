package com.misterbugs.engineer.lottery.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "lottery_activity")
public class LotteryActivity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "activity_code", nullable = false, unique = true, length = 64)
    private String activityCode;

    @Column(nullable = false, length = 128)
    private String name;

    @Column(name = "round_label", length = 64)
    private String roundLabel;

    @Column(nullable = false)
    private Integer status = 0; // 0 draft, 1 running, 2 finished

    @Column(name = "prize_config_json", columnDefinition = "json", nullable = false)
    private String prizeConfigJson;

    @Column(name = "rule_config_json", columnDefinition = "json")
    private String ruleConfigJson;

    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Long getId() { return id; }
    public String getActivityCode() { return activityCode; }
    public void setActivityCode(String activityCode) { this.activityCode = activityCode; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getRoundLabel() { return roundLabel; }
    public void setRoundLabel(String roundLabel) { this.roundLabel = roundLabel; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public String getPrizeConfigJson() { return prizeConfigJson; }
    public void setPrizeConfigJson(String prizeConfigJson) { this.prizeConfigJson = prizeConfigJson; }
    public String getRuleConfigJson() { return ruleConfigJson; }
    public void setRuleConfigJson(String ruleConfigJson) { this.ruleConfigJson = ruleConfigJson; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
