package org.example.lab.managedbeans;

import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Named
@SessionScoped
public class ClockBean implements Serializable {
    private String currentTime;

    public ClockBean() {
        updateTime();
    }

    public void updateTime() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        this.currentTime = now.format(formatter);
    }

    public String getCurrentTime() {
        return currentTime;
    }

    public boolean isFriday() {
        return LocalDateTime.now().getDayOfWeek().getValue() == 5;
    }
}