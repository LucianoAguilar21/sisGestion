package models;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Product {
    private long id;
    private int categoryId;
    private String categoryName;
    private int taxRateId;
    private String taxRateName;
    private BigDecimal taxRate;
    private Supplier supplier;
    private long supplierId;
    private String supplierName;
    private List<BarCode> barCodes = new ArrayList<>();
    private String code;
    private String name;
    private String description;
    private BigDecimal salePriceNet;
    private BigDecimal minStock;
    private BigDecimal stock;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Product() {
        this(0, 0, null, 0, null, BigDecimal.ZERO, null, "Producto inexistente",
                null, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, false);
    }

    public Product(long id, int categoryId, String categoryName, int taxRateId, String taxRateName,
                   BigDecimal taxRate, String code, String name, String description,
                   BigDecimal salePriceNet, BigDecimal minStock, BigDecimal stock, boolean active) {
        this(id, categoryId, categoryName, taxRateId, taxRateName, taxRate, code, name, description,
                salePriceNet, minStock, stock, active, null, null);
    }

    public Product(long id, int categoryId, String categoryName, int taxRateId, String taxRateName,
                   BigDecimal taxRate, String code, String name, String description,
                   BigDecimal salePriceNet, BigDecimal minStock, BigDecimal stock, boolean active,
                   LocalDateTime createdAt, LocalDateTime updatedAt) {
        this(id, categoryId, categoryName, taxRateId, taxRateName, taxRate, null, 0, null,
                code, name, description, salePriceNet, minStock, stock, active, createdAt, updatedAt);
    }

    public Product(long id, int categoryId, String categoryName, int taxRateId, String taxRateName,
                   BigDecimal taxRate, long supplierId, String supplierName, String code, String name,
                   String description, BigDecimal salePriceNet, BigDecimal minStock, BigDecimal stock,
                   boolean active, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this(id, categoryId, categoryName, taxRateId, taxRateName, taxRate,
                null, supplierId, supplierName, code, name, description, salePriceNet, minStock,
                stock, active, createdAt, updatedAt);
    }

    private Product(long id, int categoryId, String categoryName, int taxRateId, String taxRateName,
                    BigDecimal taxRate, Supplier supplier, long supplierId, String supplierName,
                    String code, String name, String description, BigDecimal salePriceNet,
                    BigDecimal minStock, BigDecimal stock, boolean active,
                    LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.taxRateId = taxRateId;
        this.taxRateName = taxRateName;
        this.taxRate = taxRate;
        this.supplier = supplier;
        this.supplierId = supplierId;
        this.supplierName = supplierName;
        this.code = code;
        this.name = name;
        this.description = description;
        this.salePriceNet = salePriceNet;
        this.minStock = minStock;
        this.stock = stock;
        this.active = active;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    public String getCategoryName() { return categoryName; }
    public int getTaxRateId() { return taxRateId; }
    public String getTaxRateName() { return taxRateName; }
    public BigDecimal getTaxRate() { return taxRate; }
    public Supplier getSupplier() { return supplier; }
    public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
        if (supplier != null) {
            this.supplierId = supplier.getId();
            this.supplierName = supplier.getBusinessName();
        }
    }
    public long getSupplierId() { return supplier != null ? supplier.getId() : supplierId; }
    public void setSupplierId(long supplierId) { this.supplierId = supplierId; }
    public String getSupplierName() { return supplier != null ? supplier.getBusinessName() : supplierName; }
    public List<BarCode> getBarCodes() { return barCodes; }
    public void setBarCodes(List<BarCode> barCodes) {
        this.barCodes = barCodes == null ? new ArrayList<>() : new ArrayList<>(barCodes);
    }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getSalePriceNet() { return salePriceNet; }
    public void setSalePriceNet(BigDecimal salePriceNet) { this.salePriceNet = salePriceNet; }
    public BigDecimal getMinStock() { return minStock; }
    public void setMinStock(BigDecimal minStock) { this.minStock = minStock; }
    public BigDecimal getStock() { return stock; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public boolean isNull() {
        return false;
    }

    @Override
    public String toString() {
        return "Product{id=" + id + ", code='" + code + "', name='" + name
                + "', salePriceNet=" + salePriceNet + ", stock=" + stock + ", active=" + active + '}';
    }
}
