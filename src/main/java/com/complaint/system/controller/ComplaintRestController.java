package com.complaint.system.controller;

import com.complaint.system.dto.ComplaintDto;
import com.complaint.system.model.Complaint;
import com.complaint.system.model.User;
import com.complaint.system.service.ComplaintService;
import com.complaint.system.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/complaints")
@RequiredArgsConstructor
public class ComplaintRestController {

    private final ComplaintService complaintService;
    private final UserService userService;

    @GetMapping
    public ResponseEntity<List<Complaint>> getAllComplaints(Authentication authentication) {
        User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Complaint> complaints;
        if (currentUser.getRole() == User.Role.ADMIN) {
            complaints = complaintService.findAllComplaints();
        } else {
            complaints = complaintService.findComplaintsByUser(currentUser);
        }
        return ResponseEntity.ok(complaints);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getComplaintById(@PathVariable Long id, Authentication authentication) {
        User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        return complaintService.findById(id)
                .map(complaint -> {
                    if (currentUser.getRole() != User.Role.ADMIN &&
                            !complaint.getUser().getId().equals(currentUser.getId())) {
                        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                                .body((Object) Map.of("error", "Access denied"));
                    }
                    return ResponseEntity.ok((Object) complaint);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createComplaint(@Valid @RequestBody ComplaintDto dto,
                                             Authentication authentication) {
        User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        Complaint complaint = complaintService.createComplaint(dto, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(complaint);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateComplaint(@PathVariable Long id,
                                             @Valid @RequestBody ComplaintDto dto,
                                             Authentication authentication) {
        User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        try {
            Complaint updated = complaintService.updateComplaint(id, dto, currentUser);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteComplaint(@PathVariable Long id, Authentication authentication) {
        User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        Complaint complaint = complaintService.findById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));

        if (currentUser.getRole() != User.Role.ADMIN &&
                !complaint.getUser().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Access denied"));
        }

        complaintService.deleteComplaint(id);
        return ResponseEntity.ok(Map.of("message", "Complaint deleted successfully"));
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Long>> getStats() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("total", complaintService.countAll());
        stats.put("pending", complaintService.countByStatus(Complaint.Status.PENDING));
        stats.put("inProgress", complaintService.countByStatus(Complaint.Status.IN_PROGRESS));
        stats.put("resolved", complaintService.countByStatus(Complaint.Status.RESOLVED));
        stats.put("rejected", complaintService.countByStatus(Complaint.Status.REJECTED));
        return ResponseEntity.ok(stats);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id,
                                          @RequestBody Map<String, String> body,
                                          Authentication authentication) {
        User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (currentUser.getRole() != User.Role.ADMIN) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only admins can update complaint status"));
        }

        try {
            Complaint.Status status = Complaint.Status.valueOf(body.get("status").toUpperCase());
            String response = body.get("adminResponse");
            Complaint updated = complaintService.updateStatus(id, status, response);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid status value"));
        }
    }
}
