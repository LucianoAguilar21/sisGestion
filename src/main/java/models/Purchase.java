package models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Purchase {
    private long id;
    private long supplierId;
    private long userId;
    private String documentType;
    private String pointOfSale;
    private String documentNumber;
    private LocalDateTime purchaseDate;
    private BigDecimal netSubtotal;
    private BigDecimal taxTotal;
    private BigDecimal total;
    private String status;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Purchase(long id, long supplierId, long userId, String documentType, String pointOfSale,
                    String documentNumber, LocalDateTime purchaseDate, BigDecimal netSubtotal,
                    BigDecimal taxTotal, BigDecimal total, String status, String notes,
                    LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.supplierId = supplierId;
        this.userId = userId;
        this.documentType = documentType;
        this.pointOfSale = pointOfSale;
        this.documentNumber = documentNumber;
        this.purchaseDate = purchaseDate;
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
    public long getSupplierId() { return supplierId; }
    public void setSupplierId(long supplierId) { this.supplierId = supplierId; }
    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
    public String getDocumentType() { return documentType; }
    public void setDocumentType(String documentType) { this.documentType = documentType; }
    public String getPointOfSale() { return pointOfSale; }
    public void setPointOfSale(String pointOfSale) { this.pointOfSale = pointOfSale; }
    public String getDocumentNumber() { return documentNumber; }
    public void setDocumentNumber(String documentNumber) { this.documentNumber = documentNumber; }
    public LocalDateTime getPurchaseDate() { return purchaseDate; }
    public void setPurchaseDate(LocalDateTime purchaseDate) { this.purchaseDate = purchaseDate; }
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
