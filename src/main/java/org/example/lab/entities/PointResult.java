package org.example.lab.entities;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "point_results")
public class PointResult implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "x_value", nullable = false)
    private Double x;

    @Column(name = "y_value", nullable = false)
    private Double y;

    @Column(name = "r_value", nullable = false)
    private Double r;

    @Column(name = "hit", nullable = false)
    private Boolean hit;

    @Column(name = "script_time")
    private Long scriptTime;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime time;

    // Конструкторы остаются без изменений
    public PointResult() {
        this.time = LocalDateTime.now();
    }

    public PointResult(Double x, Double y, Double r, Boolean hit, Long scriptTime) {
        this();
        this.x = x;
        this.y = y;
        this.r = r;
        this.hit = hit;
        this.scriptTime = scriptTime;
    }

    // Геттеры и сеттеры остаются без изменений
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Double getX() {
        return x;
    }

    public void setX(Double x) {
        this.x = x;
    }

    public Double getY() {
        return y;
    }

    public void setY(Double y) {
        this.y = y;
    }

    public Double getR() {
        return r;
    }

    public void setR(Double r) {
        this.r = r;
    }

    public Boolean getHit() {
        return hit;
    }

    public void setHit(Boolean hit) {
        this.hit = hit;
    }

    public Long getScriptTime() {
        return scriptTime;
    }

    public void setScriptTime(Long scriptTime) {
        this.scriptTime = scriptTime;
    }

    public LocalDateTime getTime() {
        return time;
    }

    public void setTime(LocalDateTime time) {
        this.time = time;
    }

    // Дополнительный метод для отображения в UI
    @Transient // Это поле не сохраняется в БД
    public String getFormattedTime() {
        if (time != null) {
            return time.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        }
        return "";
    }
}