package org.example.lab.managedbeans;

import org.example.lab.dao.PointResultDAO;
import org.example.lab.entities.PointResult;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.annotation.PostConstruct;
import java.io.Serializable;
import java.util.List;

@Named
@SessionScoped
public class PointCheckBean implements Serializable {
    private Double x = 0.0;
    private Double y = 0.0;
    private Double r = 1.0;

    // Поля для последней точки - инициализируем null
    private Double lastX;
    private Double lastY;
    private Double lastR;
    private Boolean lastHit;

    @Inject
    private PointResultDAO pointResultDAO;

    @PostConstruct
    public void init() {
        System.out.println("=== PointCheckBean INITIALIZED ===");
        System.out.println("DAO injected: " + (pointResultDAO != null));
    }

    public void checkPoint() {
        System.out.println("=== CHECK POINT CALLED ===");
        System.out.println("X: " + x + ", Y: " + y + ", R: " + r);

        if (x == null || y == null || r == null) {
            System.out.println("ERROR: Some values are null");
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Заполните все поля", null));
            return;
        }

        try {
            boolean hit = checkHit(x, y, r);
            System.out.println("Hit result: " + hit);

            // Сохраняем последнюю точку
            this.lastX = x;
            this.lastY = y;
            this.lastR = r;
            this.lastHit = hit;

            System.out.println("Last point saved: X=" + lastX + ", Y=" + lastY + ", R=" + lastR + ", Hit=" + lastHit);

            PointResult result = new PointResult(x, y, r, hit, System.currentTimeMillis());

            if (pointResultDAO == null) {
                System.out.println("ERROR: DAO is null!");
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, "Ошибка базы данных", null));
                return;
            }

            pointResultDAO.save(result);
            System.out.println("Result saved successfully");

            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO,
                            "Результат: " + (hit ? "ПОПАДАНИЕ" : "ПРОМАХ"), null));

        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
            e.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Ошибка проверки точки", null));
        }
    }

    private boolean checkHit(Double x, Double y, Double r) {
        // Прямоугольник во второй четверти (левая верхняя часть)
        boolean rectangle = (x >= -r/2) && (x <= 0) && (y >= 0) && (y <= r);

        // Треугольник в третьей четверти
        boolean triangle = (x >= 0) && (y <= 0) && (x <= r/2) && (y >= -r) && (y >= -2*x);

        // Четверть круга в четвертой четверти
        boolean circle = (x <= 0) && (y <= 0) && (x*x + y*y <= r*r);

        return rectangle || triangle || circle;
    }

    public List<PointResult> getResults() {
        if (pointResultDAO != null) {
            return pointResultDAO.findAll();
        }
        return java.util.Collections.emptyList();
    }

    // Геттеры и сеттеры
    public Double getLastX() { return lastX; }
    public void setLastX(Double lastX) { this.lastX = lastX; }

    public Double getLastY() { return lastY; }
    public void setLastY(Double lastY) { this.lastY = lastY; }

    public Double getLastR() { return lastR; }
    public void setLastR(Double lastR) { this.lastR = lastR; }

    public Boolean getLastHit() { return lastHit; }
    public void setLastHit(Boolean lastHit) { this.lastHit = lastHit; }

    public Double getX() { return x; }
    public void setX(Double x) { this.x = x; }
    public Double getY() { return y; }
    public void setY(Double y) { this.y = y; }
    public Double getR() { return r; }
    public void setR(Double r) { this.r = r; }
}