package com.selfdriving.server.controller;

import com.selfdriving.server.model.Organization;
import com.selfdriving.server.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orgs")
@RequiredArgsConstructor
public class OrganizationController {

    private final OrganizationRepository organizationRepository;

    @GetMapping
    public List<Organization> getAllOrgs() {
        return organizationRepository.findAll();
    }

    @PostMapping
    public Organization createOrg(@RequestBody Organization organization) {
        return organizationRepository.save(organization);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrg(@PathVariable Long id) {
        return organizationRepository.findById(id)
                .map(org -> {
                    organizationRepository.delete(org);
                    return ResponseEntity.ok().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
