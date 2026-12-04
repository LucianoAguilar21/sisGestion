package models;

import java.time.LocalDateTime;

public class StockAdjustment {
    private long id;
    private long userId;
    private String reason;
    private String status;
    private LocalDateTime createdAt;

    public StockAdjustment(long id, long userId, String reason, String status, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.reason = reason;
        this.status = status;
        this.createdAt = createdAt;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
