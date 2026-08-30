package com.example.booking.service;

import com.example.booking.dto.*;
import com.example.booking.entity.BookableResource;
import com.example.booking.exception.NotFoundException;
import com.example.booking.repository.ResourceRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ResourceService {

    private final ResourceRepository repo;

    public ResourceService(ResourceRepository r) {
        repo = r;
    }

    private ResourceResponse out(BookableResource r) {
        return new ResourceResponse(
                r.getId(),
                r.getName(),
                r.getType(),
                r.getDescription(),
                r.isAvailable(),
                r.getPricePerDay()
        );
    }

    public List<ResourceResponse> all() {
        return repo.findAll()
                .stream()
                .map(this::out)
                .toList();
    }

    public ResourceResponse one(Long id) {
        return out(
                repo.findById(id)
                        .orElseThrow(() ->
                                new NotFoundException(
                                        "Resource not found: " + id
                                ))
        );
    }

    public ResourceResponse create(ResourceRequest x) {
        BookableResource r = new BookableResource();

        apply(r, x);

        return out(repo.save(r));
    }

    public ResourceResponse update(
            Long id,
            ResourceRequest x) {

        BookableResource r = repo.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Resource not found: " + id
                        ));

        apply(r, x);

        return out(repo.save(r));
    }

    public void delete(Long id) {

        if (!repo.existsById(id)) {
            throw new NotFoundException(
                    "Resource not found: " + id
            );
        }

        repo.deleteById(id);
    }

    private void apply(
            BookableResource r,
            ResourceRequest x) {

        r.setName(x.name());
        r.setType(x.type());
        r.setDescription(x.description());
        r.setAvailable(x.available());
        r.setPricePerDay(x.pricePerDay());
    }
}