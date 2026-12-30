package com.pyding.trove.mc;

import java.util.ArrayList;
import java.util.Collections;

public class NonNullList<T> extends ArrayList<T> {
    public static <T> NonNullList<T> withSize(int size, T value) {
        NonNullList<T> list = new NonNullList<>();
        list.addAll(Collections.nCopies(size, value));
        return list;
    }
}
