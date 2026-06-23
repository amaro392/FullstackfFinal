package com.donaton.donation.controller;
import com.donaton.donation.strategy.*;
import com.donaton.donation.model.Donation;
import com.donaton.donation.repository.DonationRepository;
import com.donaton.donation.repository.factory.DonationFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/donations")
public class DonationController {

    @Autowired
    private DonationRepository repository;

    @GetMapping
    public List<Donation> getAllDonations() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Donation> getDonationById(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{type}")
    public ResponseEntity<Donation> createDonation(@PathVariable String type, @RequestBody String description) {
        Donation newDonation = DonationFactory.createDonation(type);
        newDonation.setDescription(description);
        Donation saved = repository.save(newDonation);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Donation> updateDonation(@PathVariable Long id, @RequestBody String description) {
        return repository.findById(id)
                .map(existing -> {
                    existing.setDescription(description);
                    return ResponseEntity.ok(repository.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDonation(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/process/{type}")
    public String processDonation(@PathVariable String type) {
        DonationStrategy strategy;
        if (type.equals("individual")) {
            strategy = new IndividualDonationStrategy();
        } else {
            strategy = new CorporateDonationStrategy();
        }
        return strategy.processDonation();
    }
}