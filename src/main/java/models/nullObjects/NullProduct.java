package models.nullObjects;

import models.Product;

public class NullProduct extends Product {

    public static Product build(){
        return new NullProduct();
    }

    public NullProduct() {
        super();
    }

    public boolean isNull() {
        return true;
    }
}
