package models;

import java.math.BigDecimal;

public class SaleDetail {
    private long id;
    private long saleId;
    private long productId;
    private int taxRateId;
    private BigDecimal quantity;
    private BigDecimal unitPriceNet;
    private BigDecimal taxRate;
    private BigDecimal subtotalNet;
    private BigDecimal taxAmount;
    private BigDecimal total;

    public SaleDetail(long id, long saleId, long productId, int taxRateId, BigDecimal quantity,
                      BigDecimal unitPriceNet, BigDecimal taxRate, BigDecimal subtotalNet,
                      BigDecimal taxAmount, BigDecimal total) {
        this.id = id;
        this.saleId = saleId;
        this.productId = productId;
        this.taxRateId = taxRateId;
        this.quantity = quantity;
        this.unitPriceNet = unitPriceNet;
        this.taxRate = taxRate;
        this.subtotalNet = subtotalNet;
        this.taxAmount = taxAmount;
        this.total = total;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getSaleId() { return saleId; }
    public void setSaleId(long saleId) { this.saleId = saleId; }
    public long getProductId() { return productId; }
    public void setProductId(long productId) { this.productId = productId; }
    public int getTaxRateId() { return taxRateId; }
    public void setTaxRateId(int taxRateId) { this.taxRateId = taxRateId; }
    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
    public BigDecimal getUnitPriceNet() { return unitPriceNet; }
    public void setUnitPriceNet(BigDecimal unitPriceNet) { this.unitPriceNet = unitPriceNet; }
    public BigDecimal getTaxRate() { return taxRate; }
    public void setTaxRate(BigDecimal taxRate) { this.taxRate = taxRate; }
    public BigDecimal getSubtotalNet() { return subtotalNet; }
    public void setSubtotalNet(BigDecimal subtotalNet) { this.subtotalNet = subtotalNet; }
    public BigDecimal getTaxAmount() { return taxAmount; }
    public void setTaxAmount(BigDecimal taxAmount) { this.taxAmount = taxAmount; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
}
