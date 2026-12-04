package models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class SalePayment {
    private long id;
    private long saleId;
    private int paymentMethodId;
    private BigDecimal amount;
    private String reference;
    private LocalDateTime createdAt;

    public SalePayment(long id, long saleId, int paymentMethodId, BigDecimal amount, String reference,
                       LocalDateTime createdAt) {
        this.id = id;
        this.saleId = saleId;
        this.paymentMethodId = paymentMethodId;
        this.amount = amount;
        this.reference = reference;
        this.createdAt = createdAt;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getSaleId() { return saleId; }
    public void setSaleId(long saleId) { this.saleId = saleId; }
    public int getPaymentMethodId() { return paymentMethodId; }
    public void setPaymentMethodId(int paymentMethodId) { this.paymentMethodId = paymentMethodId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
