package com.talentBridge.talentBridge.services;

import com.talentBridge.talentBridge.dto.*;
import com.talentBridge.talentBridge.entity.*;
import com.talentBridge.talentBridge.exception.*;
import com.talentBridge.talentBridge.model.BookingStatus;
import com.talentBridge.talentBridge.repository.*;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepo;
    private final UserRepository userRepo;
    private final CartRepository cartRepo;
    private final AssignmentRepository assignmentRepo;

    // create
    @Transactional
    public BookingResponse create(BookingRequest dto) {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setAddress(dto.address());
        booking.setNotes(dto.notes());
        booking.setPaymentMethod(dto.paymentMethod());

        List<com.talentBridge.talentBridge.entity.Service>
                services = cartRepo.findByUserWithServiceImages(user)
                .stream()
                .map(CartItem::getService)
                .distinct()
                .toList();

        booking.getServices().addAll(services);

        bookingRepo.save(booking);

        cartRepo.deleteByUser(user);

        return map(booking);
    }

    // get my bookings
    @Transactional(readOnly = true)
    public List<BookingResponse> getMyBookings() {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        User user = userRepo.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        return bookingRepo.findByUser(user)
                .stream()
                .map(this::map)
                .toList();
    }

    // get all
    @Transactional(readOnly = true)
    public List<BookingResponse> getAll() {
        return bookingRepo.findAllWithServices()
                .stream()
                .map(this::map)
                .toList();
    }

    // update
    public BookingResponse update(Long id, BookingRequest dto) {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        User user = userRepo.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        Booking booking = bookingRepo.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Booking not found"));

        booking.setAddress(dto.address());
        booking.setNotes(dto.notes());
        booking.setPaymentMethod(dto.paymentMethod());

        bookingRepo.save(booking);

        return map(booking);
    }

    // delete
    @Transactional
    public void delete(Long id) {

        if (!bookingRepo.existsById(id)) {
            throw new ResourceNotFoundException("Booking not found");
        }

        // STEP 1: delete all assignments linked to booking
        assignmentRepo.deleteByBookingId(id);

        // STEP 2: delete booking
        bookingRepo.deleteById(id);
    }

    private BookingResponse map(Booking b) {

        List<Assignment> assignments =
                assignmentRepo.findByBookingId(b.getId());

        List<ServiceResponse> services = b.getServices()
                .stream()
                .map(s -> {

                    Assignment assignment = assignments.stream()
                            .filter(a -> a.getService().getId().equals(s.getId()))
                            .findFirst()
                            .orElse(null);

                    return new ServiceResponse(
                            s.getId(),
                            s.getName(),
                            s.getDescription(),
                            s.getPrice(),
                            s.getIsActive(),
                            s.getImages()
                                    .stream()
                                    .map(ServiceImage::getImageUrl)
                                    .findFirst()
                                    .map(List::of)
                                    .orElse(List.of()),
                            s.getCategory(),
                            assignment != null ? assignment.getTechnician().getUser().getName() : null,
                            assignment != null ? assignment.getTechnician().getUser().getPhone() : null
                    );
                })
                .toList();

        Double totalAmount = b.getServices()
                .stream()
                .mapToDouble(s -> s.getPrice())
                .sum();

        return new BookingResponse(
                b.getId(),
                b.getUser().getId(),
                b.getAddress(),
                b.getNotes(),
                b.getBookingStatus(),
                b.getBookingDate(),
                b.getPaymentMethod(),
                totalAmount,
                services
        );
    }

    public BookingResponse updateStatus(Long id, String status) {

        Booking booking = bookingRepo.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Booking not found"));

        try {
            booking.setBookingStatus(
                    BookingStatus.valueOf(status.toUpperCase()));
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid booking status");
        }

        bookingRepo.save(booking);

        return map(booking);
    }

}
