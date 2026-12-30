package com.pyding.trove.mc;

public interface Component extends FormattedText {
    default FormattedText getVisualOrderText() {
        return this;
    }

    MutableComponent copy();
}
