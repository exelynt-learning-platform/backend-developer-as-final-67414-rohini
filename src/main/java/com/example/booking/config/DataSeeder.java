package com.example.booking.config;

import com.example.booking.entity.*;
import com.example.booking.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seed(
            UserRepository users,
            ResourceRepository resources,
            PasswordEncoder encoder) {

        return args -> {

            if (!users.existsByUsername("admin")) {
                users.save(new AppUser(
                        "admin",
                        encoder.encode("Admin@123"),
                        Role.ADMIN
                ));
            }

            if (!users.existsByUsername("user")) {
                users.save(new AppUser(
                        "user",
                        encoder.encode("User@123"),
                        Role.USER
                ));
            }

            if (resources.count() == 0) {

                BookableResource room = new BookableResource();
                room.setName("Conference Room A");
                room.setType("ROOM");
                room.setDescription("10-person meeting room");
                room.setAvailable(true);
                room.setPricePerDay(new BigDecimal("1500.00"));
                resources.save(room);

                BookableResource car = new BookableResource();
                car.setName("Company Car");
                car.setType("VEHICLE");
                car.setDescription("Sedan for business travel");
                car.setAvailable(true);
                car.setPricePerDay(new BigDecimal("2500.00"));
                resources.save(car);
            }
        };
    }
}