package com.talentBridge.talentBridge.services;

import com.talentBridge.talentBridge.dto.*;
import com.talentBridge.talentBridge.entity.*;
import com.talentBridge.talentBridge.exception.*;
import com.talentBridge.talentBridge.model.AssignmentStatus;
import com.talentBridge.talentBridge.model.BookingStatus;
import com.talentBridge.talentBridge.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;

@Service
@RequiredArgsConstructor
public class AssignmentService {

    private final AssignmentRepository assignmentRepo;
    private final BookingRepository bookingRepo;
    private final TechnicianRepository technicianRepo;

    // create assignments
    @Transactional
    public AssignmentResponse create(AssignmentRequest dto) {

        if (assignmentRepo.existsByBookingIdAndServiceId(
                dto.bookingId(), dto.serviceId()))
            throw new DuplicateResourceException("Service already assigned");

        Booking booking = bookingRepo.findById(dto.bookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        Technician technician = technicianRepo.findById(dto.technicianId())
                .orElseThrow(() -> new ResourceNotFoundException("Technician not found"));

        com.talentBridge.talentBridge.entity.Service service =
                booking.getServices()
                        .stream()
                        .filter(s -> s.getId().equals(dto.serviceId()))
                        .findFirst()
                        .orElseThrow(() -> new ResourceNotFoundException("Service not in booking"));

        if (!technician.getIsAvailable())
            throw new BadRequestException("Technician not available");

        booking.setBookingStatus(BookingStatus.ASSIGNED);
        technician.setIsAvailable(false);

        Assignment assignment = new Assignment();
        assignment.setBooking(booking);
        assignment.setService(service);
        assignment.setTechnician(technician);

        assignmentRepo.save(assignment);

        return map(assignment);
    }

    // get all assignments
    public List<AssignmentResponse> getAll() {
        return assignmentRepo.findAll()
                .stream()
                .map(this::map)
                .toList();
    }

    // delete assignment
    public void delete(Long id) {

        if (!assignmentRepo.existsById(id))
            throw new ResourceNotFoundException("Assignment not found");

        assignmentRepo.deleteById(id);
    }

    // map
    private AssignmentResponse map(Assignment a) {

        Booking booking = a.getBooking();
        User user = booking.getUser();

        return new AssignmentResponse(
                a.getId(),
                booking.getId(),
                a.getTechnician().getId(),

                user.getName(),
                user.getPhone(),
                booking.getAddress(),

                a.getService().getName(),

                a.getAssignmentStatus(),
                a.getAssignAt()
        );
    }

    // update assignment status
    @Transactional
    public AssignmentResponse updateStatus(Long id, String status) {

        Assignment assignment = assignmentRepo.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Assignment not found"));

        AssignmentStatus newStatus;

        try {
            newStatus = AssignmentStatus.valueOf(status.toUpperCase());
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid assignment status");
        }

        assignment.setAssignmentStatus(newStatus);

        // 🔥 Professional logic
        if (newStatus == AssignmentStatus.COMPLETED ||
                newStatus == AssignmentStatus.CANCELLED) {

            Technician technician = assignment.getTechnician();
            technician.setIsAvailable(true);

            Booking booking = assignment.getBooking();
            booking.setBookingStatus(BookingStatus.COMPLETED);
        }

        assignmentRepo.save(assignment);

        return map(assignment);
    }

    // my assignments
    public List<AssignmentResponse> getByTechnician(Long technicianId) {
        return assignmentRepo
                .findByTechnicianIdWithDetails(technicianId)
                .stream()
                .map(this::map)
                .toList();
    }

}
