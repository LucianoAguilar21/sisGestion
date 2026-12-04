package models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Inventory {
    private long id;
    private long productId;
    private BigDecimal stock;
    private BigDecimal averageCostNet;
    private LocalDateTime updatedAt;

    public Inventory(long id, long productId, BigDecimal stock, BigDecimal averageCostNet,
                     LocalDateTime updatedAt) {
        this.id = id;
        this.productId = productId;
        this.stock = stock;
        this.averageCostNet = averageCostNet;
        this.updatedAt = updatedAt;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getProductId() { return productId; }
    public void setProductId(long productId) { this.productId = productId; }
    public BigDecimal getStock() { return stock; }
    public void setStock(BigDecimal stock) { this.stock = stock; }
    public BigDecimal getAverageCostNet() { return averageCostNet; }
    public void setAverageCostNet(BigDecimal averageCostNet) { this.averageCostNet = averageCostNet; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
