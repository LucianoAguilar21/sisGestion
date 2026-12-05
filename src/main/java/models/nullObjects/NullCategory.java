package models.nullObjects;

import models.Category;

public class NullCategory extends Category {
    public NullCategory() {
        super(0, "", null, false, null);
    }

    public static Category build() {
        return new NullCategory();
    }

    @Override
    public boolean isNull() {
        return true;
    }
}
