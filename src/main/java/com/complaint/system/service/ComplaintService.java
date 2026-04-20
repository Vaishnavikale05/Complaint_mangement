package com.complaint.system.service;

import com.complaint.system.dto.ComplaintDto;
import com.complaint.system.model.Complaint;
import com.complaint.system.model.Complaint.Status;
import com.complaint.system.model.User;
import com.complaint.system.repository.ComplaintRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class ComplaintService {

    private final ComplaintRepository complaintRepository;

    public Complaint createComplaint(ComplaintDto dto, User user) {
        Complaint complaint = new Complaint();
        complaint.setTitle(dto.getTitle());
        complaint.setDescription(dto.getDescription());
        complaint.setCategory(dto.getCategory());
        complaint.setPriority(dto.getPriority());
        complaint.setStatus(Status.PENDING);
        complaint.setUser(user);
        return complaintRepository.save(complaint);
    }

    @Transactional(readOnly = true)
    public Optional<Complaint> findById(Long id) {
        return complaintRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Complaint> findAllComplaints() {
        return complaintRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<Complaint> findComplaintsByUser(User user) {
        return complaintRepository.findByUserOrderByCreatedAtDesc(user);
    }

    @Transactional(readOnly = true)
    public List<Complaint> findByStatus(Status status) {
        return complaintRepository.findByStatus(status);
    }

    public Complaint updateComplaint(Long id, ComplaintDto dto, User currentUser) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found with id: " + id));

        if (currentUser.getRole() == User.Role.USER &&
                !complaint.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Unauthorized: Cannot edit another user's complaint");
        }

        complaint.setTitle(dto.getTitle());
        complaint.setDescription(dto.getDescription());
        complaint.setCategory(dto.getCategory());
        complaint.setPriority(dto.getPriority());

        if (currentUser.getRole() == User.Role.ADMIN) {
            if (dto.getStatus() != null) complaint.setStatus(dto.getStatus());
            if (dto.getAdminResponse() != null) complaint.setAdminResponse(dto.getAdminResponse());
        }

        return complaintRepository.save(complaint);
    }

    public Complaint updateStatus(Long id, Status status, String adminResponse) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found with id: " + id));
        complaint.setStatus(status);
        if (adminResponse != null && !adminResponse.isBlank()) {
            complaint.setAdminResponse(adminResponse);
        }
        return complaintRepository.save(complaint);
    }

    public void deleteComplaint(Long id) {
        if (!complaintRepository.existsById(id)) {
            throw new RuntimeException("Complaint not found with id: " + id);
        }
        complaintRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<Complaint> searchComplaints(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return complaintRepository.findAllByOrderByCreatedAtDesc();
        }
        return complaintRepository.searchComplaints(keyword);
    }

    @Transactional(readOnly = true)
    public List<Complaint> searchUserComplaints(User user, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return complaintRepository.findByUserOrderByCreatedAtDesc(user);
        }
        return complaintRepository.searchUserComplaints(user, keyword);
    }

    @Transactional(readOnly = true)
    public long countByStatus(Status status) {
        return complaintRepository.countByStatus(status);
    }

    @Transactional(readOnly = true)
    public long countByUserAndStatus(User user, Status status) {
        return complaintRepository.countByUserAndStatus(user, status);
    }

    @Transactional(readOnly = true)
    public long countAll() {
        return complaintRepository.count();
    }
}
