package com.example.booking.controller;

import com.example.booking.dto.*;
import com.example.booking.entity.ReservationStatus;
import com.example.booking.service.ReservationService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService s;

    public ReservationController(ReservationService s) {
        this.s = s;
    }

    private Pageable page(int page, int size, String sort) {

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "page must be >= 0 and size must be 1..100"
            );
        }

        if (sort == null || sort.isBlank()) {
            return PageRequest.of(page, size);
        }

        String[] x = sort.split(",");

        Sort.Direction d = x.length > 1
                ? Sort.Direction.fromString(x[1])
                : Sort.Direction.ASC;

        return PageRequest.of(
                page,
                size,
                Sort.by(d, x[0])
        );
    }

    @PostMapping
    public ResponseEntity<ReservationResponse> create(
            @Valid @RequestBody ReservationRequest r,
            Authentication a) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(s.create(a.getName(), r));
    }

    @GetMapping
    public Page<ReservationResponse> search(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) ReservationStatus status,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String sort,
            Authentication a) {

        boolean admin = a.getAuthorities()
                .stream()
                .anyMatch(x -> x.getAuthority().equals("ROLE_ADMIN"));

        return s.search(
                a.getName(),
                admin,
                status,
                minPrice,
                maxPrice,
                page(page, size, sort)
        );
    }

    @GetMapping("/{id}")
    public ReservationResponse get(
            @PathVariable Long id,
            Authentication a) {

        boolean admin = a.getAuthorities()
                .stream()
                .anyMatch(x -> x.getAuthority().equals("ROLE_ADMIN"));

        return s.get(id, a.getName(), admin);
    }

    @PutMapping("/{id}")
    public ReservationResponse update(
            @PathVariable Long id,
            @Valid @RequestBody ReservationRequest r,
            Authentication a) {

        return s.userUpdate(id, a.getName(), r);
    }

    @PatchMapping("/{id}/cancel")
    public ReservationResponse cancel(
            @PathVariable Long id,
            Authentication a) {

        return s.cancelOwn(id, a.getName());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            Authentication a) {

        boolean admin = a.getAuthorities()
                .stream()
                .anyMatch(x -> x.getAuthority().equals("ROLE_ADMIN"));

        s.delete(id, a.getName(), admin);

        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ReservationResponse adminUpdate(
            @PathVariable Long id,
            @Valid @RequestBody ReservationAdminUpdateRequest r,
            Authentication a) {

        return s.adminUpdate(id, r);
    }
}