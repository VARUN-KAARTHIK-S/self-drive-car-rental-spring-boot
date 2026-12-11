package com.selfdriving.server.controller;

import com.selfdriving.server.dto.CarRequest;
import com.selfdriving.server.model.Car;
import com.selfdriving.server.model.Organization;
import com.selfdriving.server.model.User;
import com.selfdriving.server.repository.CarRepository;
import com.selfdriving.server.repository.OrganizationRepository;
import com.selfdriving.server.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cars")
@RequiredArgsConstructor
public class CarController {
    private final CarRepository carRepository;
    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;

    @GetMapping
    public List<Car> getAllCars() {
        return carRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Car> getCarById(@PathVariable Long id) {
        return carRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createCar(@RequestBody CarRequest request) {
        // Resolve owner
        if (request.getOwnerId() == null) {
            return ResponseEntity.badRequest().body("ownerId is required");
        }
        User owner = userRepository.findById(request.getOwnerId()).orElse(null);
        if (owner == null) {
            return ResponseEntity.badRequest().body("Owner not found with id: " + request.getOwnerId());
        }

        // Resolve organization (optional)
        Organization organization = null;
        if (request.getOrganizationId() != null) {
            organization = organizationRepository.findById(request.getOrganizationId()).orElse(null);
        }

        Car car = Car.builder()
                .brand(request.getBrand())
                .model(request.getModel())
                .year(request.getYear())
                .fuelType(request.getFuelType())
                .isTBoard(request.getIsTBoard() != null ? request.getIsTBoard() : false)
                .dailyRate(request.getDailyRate())
                .kmRate(request.getKmRate() != null ? request.getKmRate() : 0.0)
                .allowedKm(request.getAllowedKm())
                .location(request.getLocation())
                .images(request.getImages())
                .owner(owner)
                .organization(organization)
                .status(Car.Status.Pending)
                .build();

        return ResponseEntity.ok(carRepository.save(car));
    }

    @GetMapping("/partner/{partnerId}")
    public List<Car> getPartnerCars(@PathVariable Long partnerId) {
        return carRepository.findByOwnerId(partnerId);
    }

    @GetMapping("/pending")
    public List<Car> getPendingCars() {
        return carRepository.findByStatus(Car.Status.Pending);
    }

    @PutMapping("/approve/{id}")
    public ResponseEntity<Car> approveCar(@PathVariable Long id) {
        return carRepository.findById(id)
                .map(car -> {
                    car.setStatus(Car.Status.Available);
                    return ResponseEntity.ok(carRepository.save(car));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Car> updateCar(@PathVariable Long id, @RequestBody CarRequest request) {
        return carRepository.findById(id)
                .map(car -> {
                    if (request.getDailyRate() != null) car.setDailyRate(request.getDailyRate());
                    if (request.getKmRate() != null) car.setKmRate(request.getKmRate());
                    if (request.getAllowedKm() != null) car.setAllowedKm(request.getAllowedKm());
                    if (request.getLocation() != null) car.setLocation(request.getLocation());
                    if (request.getImages() != null) car.setImages(request.getImages());
                    if (request.getOrganizationId() != null) {
                        organizationRepository.findById(request.getOrganizationId())
                                .ifPresent(car::setOrganization);
                    }
                    return ResponseEntity.ok(carRepository.save(car));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCar(@PathVariable Long id) {
        return carRepository.findById(id)
                .map(car -> {
                    carRepository.delete(car);
                    return ResponseEntity.ok().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
