package com.complaint.system.controller;

import com.complaint.system.dto.ComplaintDto;
import com.complaint.system.model.Complaint;
import com.complaint.system.model.User;
import com.complaint.system.service.ComplaintService;
import com.complaint.system.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/user/complaints")
@RequiredArgsConstructor
public class UserComplaintController {

    private final ComplaintService complaintService;
    private final UserService userService;

    @GetMapping
    public String listComplaints(Authentication authentication,
                                 @RequestParam(value = "search", required = false) String search,
                                 @RequestParam(value = "status", required = false) String status,
                                 Model model) {
        User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Complaint> complaints;
        if (search != null && !search.isBlank()) {
            complaints = complaintService.searchUserComplaints(currentUser, search);
            model.addAttribute("search", search);
        } else if (status != null && !status.isBlank()) {
            complaints = complaintService.findComplaintsByUser(currentUser).stream()
                    .filter(c -> c.getStatus().name().equalsIgnoreCase(status))
                    .toList();
            model.addAttribute("filterStatus", status);
        } else {
            complaints = complaintService.findComplaintsByUser(currentUser);
        }

        model.addAttribute("complaints", complaints);
        model.addAttribute("statuses", Complaint.Status.values());
        return "user/complaints";
    }

    @GetMapping("/new")
    public String newComplaintForm(Model model) {
        model.addAttribute("complaint", new ComplaintDto());
        model.addAttribute("categories", Complaint.Category.values());
        model.addAttribute("priorities", Complaint.Priority.values());
        return "user/complaint-form";
    }

    @PostMapping("/new")
    public String submitComplaint(@Valid @ModelAttribute("complaint") ComplaintDto dto,
                                  BindingResult result,
                                  Authentication authentication,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("categories", Complaint.Category.values());
            model.addAttribute("priorities", Complaint.Priority.values());
            return "user/complaint-form";
        }

        User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        complaintService.createComplaint(dto, currentUser);
        redirectAttributes.addFlashAttribute("successMessage", "Complaint submitted successfully!");
        return "redirect:/user/complaints";
    }

    @GetMapping("/{id}")
    public String viewComplaint(@PathVariable Long id, Authentication authentication, Model model) {
        User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Complaint complaint = complaintService.findById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));

        if (!complaint.getUser().getId().equals(currentUser.getId()) && currentUser.getRole() != User.Role.ADMIN) {
            return "redirect:/access-denied";
        }

        model.addAttribute("complaint", complaint);
        return "user/complaint-detail";
    }

    @GetMapping("/{id}/edit")
    public String editComplaintForm(@PathVariable Long id, Authentication authentication, Model model) {
        User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Complaint complaint = complaintService.findById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));

        if (!complaint.getUser().getId().equals(currentUser.getId())) {
            return "redirect:/access-denied";
        }

        if (complaint.getStatus() != Complaint.Status.PENDING) {
            return "redirect:/user/complaints/" + id + "?cannotEdit=true";
        }

        ComplaintDto dto = new ComplaintDto();
        dto.setTitle(complaint.getTitle());
        dto.setDescription(complaint.getDescription());
        dto.setCategory(complaint.getCategory());
        dto.setPriority(complaint.getPriority());

        model.addAttribute("complaint", dto);
        model.addAttribute("complaintId", id);
        model.addAttribute("categories", Complaint.Category.values());
        model.addAttribute("priorities", Complaint.Priority.values());
        return "user/complaint-edit";
    }

    @PostMapping("/{id}/edit")
    public String updateComplaint(@PathVariable Long id,
                                  @Valid @ModelAttribute("complaint") ComplaintDto dto,
                                  BindingResult result,
                                  Authentication authentication,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("complaintId", id);
            model.addAttribute("categories", Complaint.Category.values());
            model.addAttribute("priorities", Complaint.Priority.values());
            return "user/complaint-edit";
        }

        User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        complaintService.updateComplaint(id, dto, currentUser);
        redirectAttributes.addFlashAttribute("successMessage", "Complaint updated successfully!");
        return "redirect:/user/complaints/" + id;
    }

    @PostMapping("/{id}/delete")
    public String deleteComplaint(@PathVariable Long id,
                                  Authentication authentication,
                                  RedirectAttributes redirectAttributes) {
        User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Complaint complaint = complaintService.findById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));

        if (!complaint.getUser().getId().equals(currentUser.getId()) && currentUser.getRole() != User.Role.ADMIN) {
            return "redirect:/access-denied";
        }

        complaintService.deleteComplaint(id);
        redirectAttributes.addFlashAttribute("successMessage", "Complaint deleted successfully!");
        return "redirect:/user/complaints";
    }
}
