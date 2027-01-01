package dev.wanderingstructures.entity;

public enum GuardianRole {
    HUNTER(0.95, 18.0, 3.0, 1.25),
    WOODLAND(1.35, 22.0, 4.0, 1.32),
    MANOR(0.72, 64.0, 9.0, 0.95),
    TOWER(0.82, 90.0, 11.0, 1.05),
    SKY(1.15, 30.0, 5.0, 1.18),
    PRIEST(0.88, 28.0, 4.0, 1.10);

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
