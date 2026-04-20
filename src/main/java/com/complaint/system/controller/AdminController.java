package com.complaint.system.controller;

import com.complaint.system.dto.ComplaintDto;
import com.complaint.system.model.Complaint;
import com.complaint.system.model.User;
import com.complaint.system.service.ComplaintService;
import com.complaint.system.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final ComplaintService complaintService;
    private final UserService userService;

    @GetMapping("/complaints")
    public String listAllComplaints(@RequestParam(value = "search", required = false) String search,
                                    @RequestParam(value = "status", required = false) String status,
                                    @RequestParam(value = "category", required = false) String category,
                                    Model model) {
        List<Complaint> complaints;
        if (search != null && !search.isBlank()) {
            complaints = complaintService.searchComplaints(search);
            model.addAttribute("search", search);
        } else if (status != null && !status.isBlank()) {
            try {
                complaints = complaintService.findByStatus(Complaint.Status.valueOf(status.toUpperCase()));
                model.addAttribute("filterStatus", status);
            } catch (IllegalArgumentException e) {
                complaints = complaintService.findAllComplaints();
            }
        } else {
            complaints = complaintService.findAllComplaints();
        }

        model.addAttribute("complaints", complaints);
        model.addAttribute("statuses", Complaint.Status.values());
        model.addAttribute("categories", Complaint.Category.values());
        return "admin/complaints";
    }

    @GetMapping("/complaints/{id}")
    public String viewComplaint(@PathVariable Long id, Model model) {
        Complaint complaint = complaintService.findById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));
        model.addAttribute("complaint", complaint);
        model.addAttribute("statuses", Complaint.Status.values());
        return "admin/complaint-detail";
    }

    @PostMapping("/complaints/{id}/status")
    public String updateComplaintStatus(@PathVariable Long id,
                                        @RequestParam("status") String status,
                                        @RequestParam(value = "adminResponse", required = false) String adminResponse,
                                        RedirectAttributes redirectAttributes) {
        try {
            Complaint.Status newStatus = Complaint.Status.valueOf(status.toUpperCase());
            complaintService.updateStatus(id, newStatus, adminResponse);
            redirectAttributes.addFlashAttribute("successMessage", "Complaint status updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to update complaint status.");
        }
        return "redirect:/admin/complaints/" + id;
    }

    @PostMapping("/complaints/{id}/delete")
    public String deleteComplaint(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        complaintService.deleteComplaint(id);
        redirectAttributes.addFlashAttribute("successMessage", "Complaint deleted successfully!");
        return "redirect:/admin/complaints";
    }

    @GetMapping("/users")
    public String listAllUsers(Model model) {
        model.addAttribute("users", userService.findAllUsers());
        return "admin/users";
    }

    @GetMapping("/users/{id}")
    public String viewUser(@PathVariable Long id, Model model) {
        User user = userService.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        List<Complaint> complaints = complaintService.findComplaintsByUser(user);
        model.addAttribute("user", user);
        model.addAttribute("complaints", complaints);
        return "admin/user-detail";
    }

    @PostMapping("/users/{id}/toggle-status")
    public String toggleUserStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        userService.toggleUserStatus(id);
        redirectAttributes.addFlashAttribute("successMessage", "User status updated!");
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        userService.deleteUser(id);
        redirectAttributes.addFlashAttribute("successMessage", "User deleted successfully!");
        return "redirect:/admin/users";
    }
}
