package com.pyding.trove.shim;

import java.util.List;

public final class Lists {
    public static <T> T last(List<T> list) {
        return list.get(list.size() - 1);
    }

    private Lists() {}
}
