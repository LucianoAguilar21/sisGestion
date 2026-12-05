package models.nullObjects;

import models.Supplier;

public class NullSupplier extends Supplier {
    public NullSupplier() {
        super();
    }

    public static Supplier build() {
        return new NullSupplier();
    }

    @Override
    public boolean isNull() {
        return true;
    }
}
