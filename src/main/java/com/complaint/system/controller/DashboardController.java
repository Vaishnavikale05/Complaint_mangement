package com.complaint.system.controller;

import com.complaint.system.model.Complaint;
import com.complaint.system.model.User;
import com.complaint.system.service.ComplaintService;
import com.complaint.system.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final UserService userService;
    private final ComplaintService complaintService;

    @GetMapping("/")
    public String home(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            return "redirect:/dashboard";
        }
        return "redirect:/auth/login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (currentUser.getRole() == User.Role.ADMIN) {
            model.addAttribute("totalComplaints", complaintService.countAll());
            model.addAttribute("pendingComplaints", complaintService.countByStatus(Complaint.Status.PENDING));
            model.addAttribute("inProgressComplaints", complaintService.countByStatus(Complaint.Status.IN_PROGRESS));
            model.addAttribute("resolvedComplaints", complaintService.countByStatus(Complaint.Status.RESOLVED));
            model.addAttribute("rejectedComplaints", complaintService.countByStatus(Complaint.Status.REJECTED));
            model.addAttribute("totalUsers", userService.countRegularUsers());
            model.addAttribute("recentComplaints", complaintService.findAllComplaints().stream().limit(5).toList());
            return "admin/dashboard";
        } else {
            model.addAttribute("myComplaints", complaintService.findComplaintsByUser(currentUser).stream().limit(5).toList());
            model.addAttribute("totalMyComplaints", complaintService.findComplaintsByUser(currentUser).size());
            model.addAttribute("myPending", complaintService.countByUserAndStatus(currentUser, Complaint.Status.PENDING));
            model.addAttribute("myResolved", complaintService.countByUserAndStatus(currentUser, Complaint.Status.RESOLVED));
            model.addAttribute("myInProgress", complaintService.countByUserAndStatus(currentUser, Complaint.Status.IN_PROGRESS));
            model.addAttribute("currentUser", currentUser);
            return "user/dashboard";
        }
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "error/access-denied";
    }
}
