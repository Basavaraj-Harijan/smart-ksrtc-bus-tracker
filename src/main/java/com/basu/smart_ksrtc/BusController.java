package com.basu.smart_ksrtc;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.*;
import java.util.Arrays;
import java.util.List;

@RestController
@CrossOrigin("*")
public class BusController {

    @Autowired
    private BusRepository busRepo;

    @GetMapping("/buses")
    public List<Bus> getAllBuses() {
        return busRepo.findAll();
    }

    @PostMapping("/add-bus")
    public ResponseEntity<?> addBus(@RequestBody Bus bus) {
        if (bus.getBusNumber() == null || bus.getBusNumber().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("ಬಸ್ ನಂಬರ್ ಕಡ್ಡಾಯವಾಗಿದೆ.");
        }

        String normalizedNum = bus.getBusNumber().trim().toUpperCase();
        if (busRepo.existsByBusNumberIgnoreCase(normalizedNum)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(normalizedNum + " ಬಸ್ ನಂಬರ್ ಈಗಾಗಲೇ ರಿಜಿಸ್ಟರ್ ಆಗಿದೆ! ಒಂದೇ ನಂಬರ್ ಎರಡು ಸಲ ಸೇರಿಸಲು ಬರುವುದಿಲ್ಲ.");
        }

        bus.setBusNumber(normalizedNum);
        if (bus.getDirection() == null) bus.setDirection("FORWARD");
        bus.setAutoMode(true);
        Bus saved = busRepo.save(bus);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/update-stop/{id}")
    public ResponseEntity<?> updateStop(@PathVariable Long id, @RequestParam String stop) {
        return busRepo.findById(id)
                .map(bus -> {
                    bus.setCurrentStop(stop);
                    return ResponseEntity.ok(busRepo.save(bus));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // ಕಂಡಕ್ಟರ್ Auto-Pilot ON / OFF ಮಾಡಲು
    @PutMapping("/toggle-auto/{id}")
    public ResponseEntity<?> toggleAuto(@PathVariable Long id) {
        return busRepo.findById(id)
                .map(bus -> {
                    bus.setAutoMode(!bus.isAutoMode());
                    return ResponseEntity.ok(busRepo.save(bus));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/delete-bus/{id}")
    public ResponseEntity<?> deleteBus(@PathVariable Long id) {
        if (!busRepo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        busRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // ಪ್ರತಿ 15 ಸೆಕೆಂಡ್‌ಗೆ ತಾನಾಗಿಯೇ ಬಸ್ ಮುಂದಿನ ಊರಿಗೆ ಹೋಗುವ ಮತ್ತು ಮರಳಿ ಬರುವ ಎಂಜಿನ್
    @Scheduled(fixedRate = 15000)
    public void autoMoveBuses() {
        List<Bus> buses = busRepo.findAll();
        for (Bus bus : buses) {
            if (!bus.isAutoMode() || bus.getRouteStops() == null) continue;

            List<String> stops = Arrays.asList(bus.getRouteStops().split(","));
            if (stops.size() < 2) continue;

            try {
                int idx = stops.indexOf(bus.getCurrentStop());
                if (idx == -1) idx = 0;

                String dir = bus.getDirection() == null ? "FORWARD" : bus.getDirection();

                if ("FORWARD".equals(dir)) {
                    if (idx < stops.size() - 1) {
                        bus.setCurrentStop(stops.get(idx + 1));
                    } else {
                        bus.setDirection("RETURN");
                        bus.setCurrentStop(stops.get(idx - 1));
                    }
                } else {
                    if (idx > 0) {
                        bus.setCurrentStop(stops.get(idx - 1));
                    } else {
                        bus.setDirection("FORWARD");
                        bus.setCurrentStop(stops.get(1));
                    }
                }
                busRepo.save(bus);
            } catch (ObjectOptimisticLockingFailureException e) {
                System.out.println("Conflict avoided for Bus: " + bus.getBusNumber());
            }
        }
    }
}