package com.pyding.trove.shim;

public final class ScreenEvent {
    public static final class MouseScrolled {
        public static final class Pre {
            private final double delta;
            private boolean canceled;

            public Pre(double delta) {
                this.delta = delta;
            }

            public double getScrollDeltaY() {
                return delta;
            }

            public void setCanceled(boolean canceled) {
                this.canceled = canceled;
            }

            public boolean isCanceled() {
                return canceled;
            }
        }
    }
}
