package com.islandtrails.common.controller;

import com.islandtrails.auth.entity.User;
import com.islandtrails.auth.service.PermissionService;
import com.islandtrails.catalog.service.PackageService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Optional;

@Controller
public class HomeController {

    private final PackageService packageService;
    private final PermissionService permissionService;

    public HomeController(PackageService packageService, PermissionService permissionService) {
        this.packageService = packageService;
        this.permissionService = permissionService;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("featuredPackages", packageService.getPublishedPackages());
        Optional<User> currentUser = permissionService.getCurrentUser();
        model.addAttribute("currentUser", currentUser.orElse(null));
        return "home";
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        Optional<User> currentUser = permissionService.getCurrentUser();
        if (currentUser.isEmpty()) {
            return "redirect:/auth/login";
        }
        User user = currentUser.get();
        return switch (user.getRole()) {
            case IT_SYSTEMS_OFFICER -> "redirect:/admin/dashboard";
            case TOUR_OPS_MANAGER -> "redirect:/staff/tour-ops/calendar";
            case TRAVEL_CONSULTANT -> "redirect:/staff/consultant/trip-requests";
            case FINANCE_OFFICER -> "redirect:/staff/finance/payments";
            case CUSTOMER_RELATIONS_OFFICER -> "redirect:/staff/support/tickets";
            case CUSTOMER -> "redirect:/customer/dashboard";
        };
    }
}
