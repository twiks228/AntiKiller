package dev.antikiller;

/** Один пакет движения. time: момент получения в мс. */
public record Move(double x, double y, double z, float yaw, float pitch,
                   boolean onGround, boolean hasPos, boolean hasRot, long time) {}
