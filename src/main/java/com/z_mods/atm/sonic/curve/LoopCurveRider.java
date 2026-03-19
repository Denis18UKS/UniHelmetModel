package com.z_mods.atm.sonic.curve;

public final class LoopCurveRider {
    private final LoopCurve curve;
    private boolean active = true;
    private double progress;

    public LoopCurveRider(LoopCurve curve) {
        this.curve = curve;
    }

    public LoopCurve getCurve() {
        return curve;
    }

    public boolean isActive() {
        return active;
    }

    public double getProgress() {
        return progress;
    }

    public void tick() {
        if (!active || curve == null) {
            active = false;
            return;
        }
        double length = curve.getLength();
        if (length <= 0.0D) {
            active = false;
            progress = 1.0D;
            return;
        }
        progress += curve.getSpeed() / length;
        if (progress >= 1.0D) {
            progress = 1.0D;
            active = false;
        }
    }
}
