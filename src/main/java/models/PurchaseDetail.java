package models;

import java.math.BigDecimal;

public class PurchaseDetail {
    private long id;
    private long purchaseId;
    private long productId;
    private int taxRateId;
    private BigDecimal quantity;
    private BigDecimal unitCostNet;
    private BigDecimal taxRate;
    private BigDecimal subtotalNet;
    private BigDecimal taxAmount;
    private BigDecimal total;

    public PurchaseDetail(long id, long purchaseId, long productId, int taxRateId, BigDecimal quantity,
                          BigDecimal unitCostNet, BigDecimal taxRate, BigDecimal subtotalNet,
                          BigDecimal taxAmount, BigDecimal total) {
        this.id = id;
        this.purchaseId = purchaseId;
        this.productId = productId;
        this.taxRateId = taxRateId;
        this.quantity = quantity;
        this.unitCostNet = unitCostNet;
        this.taxRate = taxRate;
        this.subtotalNet = subtotalNet;
        this.taxAmount = taxAmount;
        this.total = total;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getPurchaseId() { return purchaseId; }
    public void setPurchaseId(long purchaseId) { this.purchaseId = purchaseId; }
    public long getProductId() { return productId; }
    public void setProductId(long productId) { this.productId = productId; }
    public int getTaxRateId() { return taxRateId; }
    public void setTaxRateId(int taxRateId) { this.taxRateId = taxRateId; }
    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
    public BigDecimal getUnitCostNet() { return unitCostNet; }
    public void setUnitCostNet(BigDecimal unitCostNet) { this.unitCostNet = unitCostNet; }
    public BigDecimal getTaxRate() { return taxRate; }
    public void setTaxRate(BigDecimal taxRate) { this.taxRate = taxRate; }
    public BigDecimal getSubtotalNet() { return subtotalNet; }
    public void setSubtotalNet(BigDecimal subtotalNet) { this.subtotalNet = subtotalNet; }
    public BigDecimal getTaxAmount() { return taxAmount; }
    public void setTaxAmount(BigDecimal taxAmount) { this.taxAmount = taxAmount; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
}
