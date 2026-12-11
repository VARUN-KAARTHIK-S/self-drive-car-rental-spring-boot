package com.selfdriving.server.repository;

import com.selfdriving.server.model.Car;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CarRepository extends JpaRepository<Car, Long> {
    List<Car> findByStatus(Car.Status status);
    List<Car> findByBrandContainingIgnoreCase(String brand);
    List<Car> findByOwnerId(Long ownerId);
}
