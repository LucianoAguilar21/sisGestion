package models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Sale {
    private long id;
    private long userId;
    private LocalDateTime saleDate;
    private BigDecimal netSubtotal;
    private BigDecimal taxTotal;
    private BigDecimal total;
    private String status;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Sale(long id, long userId, LocalDateTime saleDate, BigDecimal netSubtotal, BigDecimal taxTotal,
                BigDecimal total, String status, String notes, LocalDateTime createdAt,
                LocalDateTime updatedAt) {
        this.id = id;
        this.userId = userId;
        this.saleDate = saleDate;
        this.netSubtotal = netSubtotal;
        this.taxTotal = taxTotal;
        this.total = total;
        this.status = status;
        this.notes = notes;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
    public LocalDateTime getSaleDate() { return saleDate; }
    public void setSaleDate(LocalDateTime saleDate) { this.saleDate = saleDate; }
    public BigDecimal getNetSubtotal() { return netSubtotal; }
    public void setNetSubtotal(BigDecimal netSubtotal) { this.netSubtotal = netSubtotal; }
    public BigDecimal getTaxTotal() { return taxTotal; }
    public void setTaxTotal(BigDecimal taxTotal) { this.taxTotal = taxTotal; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
