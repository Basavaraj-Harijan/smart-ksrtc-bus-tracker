package com.basu.smart_ksrtc;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@CrossOrigin("*")
public class BusController {

    @Autowired
    private BusRepository busRepo;

    // ಎಲ್ಲಾ ಬಸ್‌ಗಳ ಲೈವ್ ಸ್ಟೇಟಸ್ ನೋಡಲು
    @GetMapping("/buses")
    public List<Bus> getAllBuses() {
        return busRepo.findAll();
    }

    // ಹೊಸ ಬಸ್ ಸೇರಿಸಲು
    @PostMapping("/add-bus")
    public Bus addBus(@RequestBody Bus bus) {
        return busRepo.save(bus);
    }

    // ಕಂಡಕ್ಟರ್/ಡ್ರೈವರ್ ಬಸ್ ಸ್ಟಾಪ್ ಅಪ್‌ಡೇಟ್ ಮಾಡಲು
    @PutMapping("/update-stop/{id}")
    public Bus updateStop(@PathVariable Long id, @RequestParam String stop) {
        Bus bus = busRepo.findById(id).orElseThrow();
        bus.setCurrentStop(stop);
        return busRepo.save(bus);
    }
    // ಬಸ್ ಡಿಲೀಟ್ ಮಾಡಲು
    @DeleteMapping("/delete-bus/{id}")
    public void deleteBus(@PathVariable Long id) {
        busRepo.deleteById(id);
    }
}