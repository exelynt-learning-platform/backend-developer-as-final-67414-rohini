package com.example.booking.service;

import com.example.booking.entity.*;
import com.example.booking.repository.*;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReservationServiceTest {

    @Mock
    ReservationRepository reservations;

    @Mock
    ResourceRepository resources;

    @Mock
    UserRepository users;

    ReservationServiceTest() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void rejectsInvalidTimes() {

        var s = new ReservationService(
                reservations,
                resources,
                users
        );

        var req = new com.example.booking.dto.ReservationRequest(
                1L,
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now()
        );

        assertThrows(
                com.example.booking.exception.BadRequestException.class,
                () -> s.create("user", req)
        );

        verifyNoInteractions(resources, users);
    }
}