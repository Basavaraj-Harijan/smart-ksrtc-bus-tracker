package com.basu.smart_ksrtc;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
public class Bus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String busNumber;      // ಉದಾ: KA-22-F-1234
    private String routeName;      // ಉದಾ: Bailhongal - Kittur
    private String currentStop;    // ಉದಾ: Pattihal KB
    private String lastUpdated;    // ಸಮಯ

    @PrePersist
    @PreUpdate
    public void updateTime() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("hh:mm a");
        this.lastUpdated = LocalDateTime.now().format(fmt);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getBusNumber() { return busNumber; }
    public void setBusNumber(String busNumber) { this.busNumber = busNumber; }

    public String getRouteName() { return routeName; }
    public void setRouteName(String routeName) { this.routeName = routeName; }

    public String getCurrentStop() { return currentStop; }
    public void setCurrentStop(String currentStop) { this.currentStop = currentStop; }

    public String getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(String lastUpdated) { this.lastUpdated = lastUpdated; }
}