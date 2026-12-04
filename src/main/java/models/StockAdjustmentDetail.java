package models;

import java.math.BigDecimal;

public class StockAdjustmentDetail {
    private long id;
    private long adjustmentId;
    private long productId;
    private String direction;
    private BigDecimal quantity;

    public StockAdjustmentDetail(long id, long adjustmentId, long productId, String direction,
                                 BigDecimal quantity) {
        this.id = id;
        this.adjustmentId = adjustmentId;
        this.productId = productId;
        this.direction = direction;
        this.quantity = quantity;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getAdjustmentId() { return adjustmentId; }
    public void setAdjustmentId(long adjustmentId) { this.adjustmentId = adjustmentId; }
    public long getProductId() { return productId; }
    public void setProductId(long productId) { this.productId = productId; }
    public String getDirection() { return direction; }
    public void setDirection(String direction) { this.direction = direction; }
    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
}
