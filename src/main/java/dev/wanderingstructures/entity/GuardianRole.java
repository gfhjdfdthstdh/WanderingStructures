package dev.wanderingstructures.entity;

public enum GuardianRole {
    HUNTER(0.30, 18.0, 3.0, 1.25),
    WOODLAND(0.34, 22.0, 4.0, 1.32),
    MANOR(0.24, 64.0, 9.0, 0.95),
    TOWER(0.26, 90.0, 11.0, 1.05),
    SKY(0.30, 30.0, 5.0, 1.18),
    PRIEST(0.27, 28.0, 4.0, 1.10);

    public final double speed;
    public final double health;
    public final double damage;
    public final double scale;

    GuardianRole(double speed, double health, double damage, double scale) {
        this.speed = speed;
        this.health = health;
        this.damage = damage;
        this.scale = scale;
    }
}
