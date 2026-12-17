package com.skybook.controller;

import com.skybook.entity.Aircraft;
import com.skybook.repository.AircraftRepository;
import com.skybook.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/manager/aircraft")
@PreAuthorize("hasRole('CONTENT_MANAGER')")
@RequiredArgsConstructor
public class ManagerAircraftController {

    private final AircraftRepository aircraftRepository;
    private final FileStorageService fileStorageService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("aircraft", aircraftRepository.findAll());
        return "manager/aircraft";
    }

    @GetMapping("/new")
    public String createForm(@RequestParam(required = false) String error, Model model) {
        model.addAttribute("aircraft", new Aircraft());
        model.addAttribute("error", error);
        return "manager/aircraft-form";
    }

    @PostMapping
    public String create(
            @ModelAttribute Aircraft aircraft,
            @RequestParam(required = false) MultipartFile image
    ) {
        try {
            if (image != null && !image.isEmpty()) {
                aircraft.setImagePath(fileStorageService.store(image));
            }
            aircraftRepository.save(aircraft);
            return "redirect:/manager/aircraft";
        } catch (DataIntegrityViolationException e) {
            return "redirect:/manager/aircraft/new?error=duplicate";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, @RequestParam(required = false) String error, Model model) {
        Aircraft aircraft = aircraftRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Aircraft not found"));
        model.addAttribute("aircraft", aircraft);
        model.addAttribute("error", error);
        return "manager/aircraft-form";
    }

    @PostMapping("/{id}")
    public String update(
            @PathVariable Long id,
            @ModelAttribute Aircraft updated,
            @RequestParam(required = false) MultipartFile image
    ) {
        Aircraft aircraft = aircraftRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Aircraft not found"));

        aircraft.setModel(updated.getModel());
        aircraft.setManufacturer(updated.getManufacturer());
        aircraft.setCapacity(updated.getCapacity());
        aircraft.setRegistrationNumber(updated.getRegistrationNumber());
        aircraft.setEconomySeats(updated.getEconomySeats());
        aircraft.setBusinessSeats(updated.getBusinessSeats());
        aircraft.setFirstSeats(updated.getFirstSeats());

        if (image != null && !image.isEmpty()) {
            aircraft.setImagePath(fileStorageService.store(image));
        }

        try {
            aircraftRepository.save(aircraft);
            return "redirect:/manager/aircraft";
        } catch (DataIntegrityViolationException e) {
            return "redirect:/manager/aircraft/" + id + "/edit?error=duplicate";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        aircraftRepository.deleteById(id);
        return "redirect:/manager/aircraft";
    }
}
