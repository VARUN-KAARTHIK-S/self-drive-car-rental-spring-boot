package com.selfdriving.server.controller;

import com.selfdriving.server.model.Booking;
import com.selfdriving.server.model.Car;
import com.selfdriving.server.repository.BookingRepository;
import com.selfdriving.server.repository.CarRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingRepository bookingRepository;
    private final CarRepository carRepository;

    @GetMapping
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    @PostMapping
    public Booking createBooking(@RequestBody com.selfdriving.server.dto.BookingRequest request) {
        Car car = carRepository.findById(request.getCar())
                .orElseThrow(() -> new RuntimeException("Car not found"));
        
        com.selfdriving.server.model.User user = new com.selfdriving.server.model.User();
        user.setId(request.getUser());

        // Update car status to Rented
        car.setStatus(Car.Status.Rented);
        carRepository.save(car);

        Booking booking = Booking.builder()
                .car(car)
                .user(user)
                .startDate(request.getStartDate())
                .startTime(request.getStartTime())
                .returnDate(request.getReturnDate())
                .returnTime(request.getReturnTime())
                .estimatedKm(request.getEstimatedKm())
                .totalFare(request.getTotalFare())
                .status(Booking.Status.Booked)
                .build();
        
        return bookingRepository.save(booking);
    }

    @GetMapping("/user/{userId}")
    public List<Booking> getBookingsByUser(@PathVariable Long userId) {
        return bookingRepository.findByUserId(userId);
    }
    @PutMapping("/complete/{id}")
    public ResponseEntity<Booking> completeBooking(@PathVariable Long id) {
        return bookingRepository.findById(id)
                .map(booking -> {
                    booking.setStatus(Booking.Status.Completed);
                    Car car = booking.getCar();
                    car.setStatus(Car.Status.Available);
                    carRepository.save(car);
                    return ResponseEntity.ok(bookingRepository.save(booking));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/cancel/{id}")
    public ResponseEntity<Booking> cancelBooking(@PathVariable Long id) {
        return bookingRepository.findById(id)
                .map(booking -> {
                    booking.setStatus(Booking.Status.Cancelled);
                    Car car = booking.getCar();
                    car.setStatus(Car.Status.Available);
                    carRepository.save(car);
                    return ResponseEntity.ok(bookingRepository.save(booking));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
