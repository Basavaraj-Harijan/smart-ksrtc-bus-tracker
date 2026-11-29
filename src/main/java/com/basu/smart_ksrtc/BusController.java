package com.basu.smart_ksrtc;

import org.springframework.beans.factory.annotation.Autowired;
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
    public Bus addBus(@RequestBody Bus bus) {
        if (bus.getDirection() == null) bus.setDirection("FORWARD");
        bus.setAutoMode(true);
        return busRepo.save(bus);
    }

    @PutMapping("/update-stop/{id}")
    public Bus updateStop(@PathVariable Long id, @RequestParam String stop) {
        Bus bus = busRepo.findById(id).orElseThrow();
        bus.setCurrentStop(stop);
        return busRepo.save(bus);
    }

    // ಕಂಡಕ್ಟರ್ Auto-Pilot ON / OFF ಮಾಡಲು
    @PutMapping("/toggle-auto/{id}")
    public Bus toggleAuto(@PathVariable Long id) {
        Bus bus = busRepo.findById(id).orElseThrow();
        bus.setAutoMode(!bus.isAutoMode());
        return busRepo.save(bus);
    }

    @DeleteMapping("/delete-bus/{id}")
    public void deleteBus(@PathVariable Long id) {
        busRepo.deleteById(id);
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
                        // ಮುಂದಿನ ಹಳ್ಳಿಗೆ ಹೋಗು
                        bus.setCurrentStop(stops.get(idx + 1));
                    } else {
                        // ಕೊನೆಯ ಊರು (ಉದಾ: Dharwad) ತಲುಪಿದೆ -> ಈಗ ವಾಪಸ್ ತಿರುಗು (RETURN)
                        bus.setDirection("RETURN");
                        bus.setCurrentStop(stops.get(idx - 1));
                    }
                } else {
                    if (idx > 0) {
                        // ವಾಪಸ್ ಬರುವ ದಾರಿಯಲ್ಲಿ ಹಿಂದಿನ ಹಳ್ಳಿಗೆ ಬಾ
                        bus.setCurrentStop(stops.get(idx - 1));
                    } else {
                        // ಮೊದಲ ಊರು (ಉದಾ: Pattihal KB) ತಲುಪಿದೆ -> ಮತ್ತೆ ಮುಂದೆ ಹೊರಡು (FORWARD)
                        bus.setDirection("FORWARD");
                        bus.setCurrentStop(stops.get(1));
                    }
                }
                busRepo.save(bus);
            } catch (ObjectOptimisticLockingFailureException e) {
                // ಕಂಡಕ್ಟರ್ ಅದೇ ಕ್ಷಣದಲ್ಲಿ ಸ್ಟಾಪ್ ಬದಲಾಯಿಸಿದ್ದಾರೆ, ಆದ್ದರಿಂದ Auto-Pilot ಈ ಸೈಕಲ್ ಸ್ಕಿಪ್ ಮಾಡುತ್ತದೆ
                System.out.println("Conflict avoided for Bus: " + bus.getBusNumber());
            }
        }
    }
}