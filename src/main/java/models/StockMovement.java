package models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class StockMovement {
    private long id;
    private long productId;
    private long userId;
    private Long purchaseDetailId;
    private Long saleDetailId;
    private Long adjustmentDetailId;
    private String type;
    private BigDecimal quantity;
    private BigDecimal stockBefore;
    private BigDecimal stockAfter;
    private LocalDateTime createdAt;

    public StockMovement(long id, long productId, long userId, Long purchaseDetailId, Long saleDetailId,
                         Long adjustmentDetailId, String type, BigDecimal quantity,
                         BigDecimal stockBefore, BigDecimal stockAfter, LocalDateTime createdAt) {
        this.id = id;
        this.productId = productId;
        this.userId = userId;
        this.purchaseDetailId = purchaseDetailId;
        this.saleDetailId = saleDetailId;
        this.adjustmentDetailId = adjustmentDetailId;
        this.type = type;
        this.quantity = quantity;
        this.stockBefore = stockBefore;
        this.stockAfter = stockAfter;
        this.createdAt = createdAt;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getProductId() { return productId; }
    public void setProductId(long productId) { this.productId = productId; }
    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
    public Long getPurchaseDetailId() { return purchaseDetailId; }
    public void setPurchaseDetailId(Long purchaseDetailId) { this.purchaseDetailId = purchaseDetailId; }
    public Long getSaleDetailId() { return saleDetailId; }
    public void setSaleDetailId(Long saleDetailId) { this.saleDetailId = saleDetailId; }
    public Long getAdjustmentDetailId() { return adjustmentDetailId; }
    public void setAdjustmentDetailId(Long adjustmentDetailId) { this.adjustmentDetailId = adjustmentDetailId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
    public BigDecimal getStockBefore() { return stockBefore; }
    public void setStockBefore(BigDecimal stockBefore) { this.stockBefore = stockBefore; }
    public BigDecimal getStockAfter() { return stockAfter; }
    public void setStockAfter(BigDecimal stockAfter) { this.stockAfter = stockAfter; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
