package com.basu.smart_ksrtc;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
public class Bus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version = 0L; // Optimistic Locking ಗಾಗಿ (Race Condition ತಡೆಯಲು)

    @Column(unique = true, nullable = false)
    private String busNumber;

    private String routeName;

    @Column(length = 1000)
    private String routeStops;

    private String currentStop;
    private String direction = "FORWARD"; // FORWARD (ಹೋಗುವುದು) ಅಥವಾ RETURN (ಮರಳಿ ಬರುವುದು)
    private boolean autoMode = true;      // ತಾನಾಗಿಯೇ ಅಪ್‌ಡೇಟ್ ಆಗಲು
    private String lastUpdated;

    @PrePersist
    @PreUpdate
    public void updateTime() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("hh:mm a");
        this.lastUpdated = LocalDateTime.now().format(fmt);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }

    public String getBusNumber() { return busNumber; }
    public void setBusNumber(String busNumber) { this.busNumber = busNumber; }

    public String getRouteName() { return routeName; }
    public void setRouteName(String routeName) { this.routeName = routeName; }

    public String getRouteStops() { return routeStops; }
    public void setRouteStops(String routeStops) { this.routeStops = routeStops; }

    public String getCurrentStop() { return currentStop; }
    public void setCurrentStop(String currentStop) { this.currentStop = currentStop; }

    public String getDirection() { return direction; }
    public void setDirection(String direction) { this.direction = direction; }

    public boolean isAutoMode() { return autoMode; }
    public void setAutoMode(boolean autoMode) { this.autoMode = autoMode; }

    public String getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(String lastUpdated) { this.lastUpdated = lastUpdated; }
}