package com.example.booking.controller;

import com.example.booking.dto.*;
import com.example.booking.service.ResourceService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resources")
public class ResourceController {

    private final ResourceService s;

    public ResourceController(ResourceService s) {
        this.s = s;
    }

    @GetMapping
    public List<ResourceResponse> all() {
        return s.all();
    }

    @GetMapping("/{id}")
    public ResourceResponse one(@PathVariable Long id) {
        return s.one(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ResourceResponse> create(
            @Valid @RequestBody ResourceRequest r) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(s.create(r));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResourceResponse update(
            @PathVariable Long id,
            @Valid @RequestBody ResourceRequest r) {

        return s.update(id, r);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {

        s.delete(id);
        return ResponseEntity.noContent().build();
    }
}