package com.basu.smart_ksrtc;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
public class Bus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String busNumber;      // ಉದಾ: KA-22-F-1845
    private String routeName;      // ಉದಾ: Bailhongal - Belagavi
    
    @Column(length = 1000)
    private String routeStops;     // ಆ ರೂಟ್‌ನ ಮಧ್ಯದ ಹಳ್ಳಿಗಳ ಪಟ್ಟಿ (Comma separated)
    
    private String currentStop;    // ಬಸ್ ಈಗ ಇರುವ ಹಳ್ಳಿ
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

    public String getRouteStops() { return routeStops; }
    public void setRouteStops(String routeStops) { this.routeStops = routeStops; }

    public String getCurrentStop() { return currentStop; }
    public void setCurrentStop(String currentStop) { this.currentStop = currentStop; }

    public String getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(String lastUpdated) { this.lastUpdated = lastUpdated; }
}