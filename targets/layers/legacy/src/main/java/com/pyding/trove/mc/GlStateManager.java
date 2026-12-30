package com.pyding.trove.mc;

public final class GlStateManager {
    public enum SourceFactor {
        SRC_ALPHA(770), ONE(1);

        public final int id;

        SourceFactor(int id) {
            this.id = id;
        }
    }

    public enum DestFactor {
        ONE(1), ONE_MINUS_SRC_ALPHA(771);

        public final int id;

        DestFactor(int id) {
            this.id = id;
        }
    }

    private GlStateManager() {}
}
