package com.example.booking.service;

import com.example.booking.dto.*;
import com.example.booking.entity.*;
import com.example.booking.exception.*;
import com.example.booking.repository.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class ReservationService {

    private final ReservationRepository reservations;
    private final ResourceRepository resources;
    private final UserRepository users;

    public ReservationService(
            ReservationRepository r,
            ResourceRepository res,
            UserRepository u) {

        reservations = r;
        resources = res;
        users = u;
    }

    private ReservationResponse out(Reservation r) {
        return new ReservationResponse(
                r.getId(),
                r.getResource().getId(),
                r.getResource().getName(),
                r.getUser().getUsername(),
                r.getStartTime(),
                r.getEndTime(),
                r.getPrice(),
                r.getStatus()
        );
    }

    private void validateTimes(
            LocalDateTime s,
            LocalDateTime e) {

        if (!e.isAfter(s)) {
            throw new BadRequestException(
                    "endTime must be after startTime"
            );
        }

        if (s.isBefore(LocalDateTime.now())) {
            throw new BadRequestException(
                    "startTime cannot be in the past"
            );
        }
    }

    private BookableResource resource(Long id) {
        return resources.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Resource not found: " + id
                        ));
    }

    @Transactional
    public ReservationResponse create(
            String username,
            ReservationRequest x) {

        validateTimes(x.startTime(), x.endTime());

        BookableResource res = resource(x.resourceId());

        if (!res.isAvailable()) {
            throw new BadRequestException(
                    "Resource is not available"
            );
        }

        AppUser u = users.findByUsername(username)
                .orElseThrow(() ->
                        new NotFoundException("User not found"));

        Reservation r = new Reservation();

        r.setResource(res);
        r.setUser(u);
        r.setStartTime(x.startTime());
        r.setEndTime(x.endTime());
        r.setPrice(res.getPricePerDay());
        r.setStatus(ReservationStatus.PENDING);

        return out(reservations.save(r));
    }

    public Page<ReservationResponse> search(
            String username,
            boolean admin,
            ReservationStatus status,
            BigDecimal min,
            BigDecimal max,
            Pageable p) {

        if (min != null && min.signum() < 0
                || max != null && max.signum() < 0) {

            throw new BadRequestException(
                    "Price filters cannot be negative"
            );
        }

        if (min != null
                && max != null
                && min.compareTo(max) > 0) {

            throw new BadRequestException(
                    "minPrice cannot exceed maxPrice"
            );
        }

        Page<Reservation> page = admin
                ? reservations.searchAll(status, min, max, p)
                : reservations.searchOwn(
                        username,
                        status,
                        min,
                        max,
                        p
                );

        return page.map(this::out);
    }

    public ReservationResponse get(
            Long id,
            String username,
            boolean admin) {

        Reservation r = admin
                ? reservations.findById(id)
                        .orElseThrow(() ->
                                new NotFoundException(
                                        "Reservation not found"
                                ))
                : reservations.findByIdAndUserUsername(
                                id,
                                username
                        )
                        .orElseThrow(() ->
                                new NotFoundException(
                                        "Reservation not found"
                                ));

        return out(r);
    }

    @Transactional
    public ReservationResponse userUpdate(
            Long id,
            String username,
            ReservationRequest x) {

        Reservation r = reservations
                .findByIdAndUserUsername(id, username)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Reservation not found"
                        ));

        if (r.getStatus() == ReservationStatus.CANCELLED) {
            throw new BadRequestException(
                    "Cancelled reservation cannot be updated"
            );
        }

        validateTimes(x.startTime(), x.endTime());

        BookableResource res = resource(x.resourceId());

        if (!res.isAvailable()) {
            throw new BadRequestException(
                    "Resource is not available"
            );
        }

        r.setResource(res);
        r.setStartTime(x.startTime());
        r.setEndTime(x.endTime());
        r.setPrice(res.getPricePerDay());

        return out(reservations.save(r));
    }

    @Transactional
    public ReservationResponse adminUpdate(
            Long id,
            ReservationAdminUpdateRequest x) {

        Reservation r = reservations.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Reservation not found"
                        ));

        validateTimes(x.startTime(), x.endTime());

        r.setResource(resource(x.resourceId()));
        r.setStartTime(x.startTime());
        r.setEndTime(x.endTime());
        r.setPrice(r.getResource().getPricePerDay());
        r.setStatus(x.status());

        return out(reservations.save(r));
    }

    @Transactional
    public void delete(
            Long id,
            String username,
            boolean admin) {

        Reservation r = admin
                ? reservations.findById(id)
                        .orElseThrow(() ->
                                new NotFoundException(
                                        "Reservation not found"
                                ))
                : reservations.findByIdAndUserUsername(
                                id,
                                username
                        )
                        .orElseThrow(() ->
                                new NotFoundException(
                                        "Reservation not found"
                                ));

        reservations.delete(r);
    }

    @Transactional
    public ReservationResponse cancelOwn(
            Long id,
            String username) {

        Reservation r = reservations
                .findByIdAndUserUsername(id, username)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Reservation not found"
                        ));

        r.setStatus(ReservationStatus.CANCELLED);

        return out(reservations.save(r));
    }
}