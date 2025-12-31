package org.example.lab.managedbeans;

import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Named
@SessionScoped
public class StartPageBean implements Serializable {
    private String currentTime;
    private String currentDate;
    private boolean isFriday;

    public StartPageBean() {
        updateTime();
    }

    public void updateTime() {
        LocalDateTime now = LocalDateTime.now();

        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        this.currentTime = now.format(timeFormatter);

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        this.currentDate = now.format(dateFormatter);

        this.isFriday = now.getDayOfWeek().getValue() == 5;
    }

    public String getCurrentTime() {
        return currentTime;
    }

    public String getCurrentDate() {
        return currentDate;
    }

    public boolean isFriday() {
        return isFriday;
    }

    public String getStudentInfo() {
        return "Крылова Мария Дмитриевна | Группа: P3209 | Вариант: 77123";
    }

    public String getStudentFio() {
        return "Крылова Мария Дмитриевна";
    }

    public String getGroup() {
        return "P3209";
    }

    public String getVariant() {
        return "77123";
    }

    public String navigateToMain() {
        return "main?faces-redirect=true";
    }
}