package models;

import java.math.BigDecimal;

public class TaxRate {
    private final int id;
    private final String code;
    private final String name;
    private final BigDecimal rate;

    public TaxRate(int id, String code, String name, BigDecimal rate) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.rate = rate;
    }

    public int getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public BigDecimal getRate() { return rate; }
}
