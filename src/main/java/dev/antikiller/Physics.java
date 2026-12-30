package dev.antikiller;

/** Ванильные формулы без зависимостей от Bukkit, поэтому их можно тестировать отдельно. */
public final class Physics {
    private Physics() {}
    public static double airDy(double lastDy) { return (lastDy - 0.08) * 0.98; }
    public static double groundAccel(double speed, double slip) { return speed * 0.21600002 / (slip * slip * slip); }
    public static double maxHorizontal(double lastH, double friction, double accel) { return lastH * friction + accel; }
    /** Накопитель превышений: растёт на избыток, медленно убывает. */
    public static double buffer(double buffer, double excess, double drain) {
        return excess > 0 ? buffer + Math.min(excess, 1) : Math.max(0, buffer - drain);
    }
}
