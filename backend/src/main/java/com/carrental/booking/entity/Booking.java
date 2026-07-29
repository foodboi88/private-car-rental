package com.carrental.booking.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "branch_id", nullable = false)
    private UUID branchId;

    @Column(name = "customer_id", nullable = false)
    private UUID customerId;

    @Column(name = "vehicle_id")
    private UUID vehicleId;

    @Column(name = "booking_code", nullable = false, unique = true)
    private String bookingCode;

    @Column(name = "pickup_date", nullable = false)
    private LocalDate pickupDate;

    @Column(name = "return_date", nullable = false)
    private LocalDate returnDate;

    @Column(name = "pickup_time")
    private LocalTime pickupTime;

    @Column(name = "return_time")
    private LocalTime returnTime;

    @Column(nullable = false)
    private BookingStatus status = BookingStatus.HOLD;

    @Column(name = "hold_expires_at")
    private OffsetDateTime holdExpiresAt;

    @Column(name = "initial_km")
    private Integer initialKm;

    @Column(name = "final_km")
    private Integer finalKm;

    @Column(name = "initial_fuel")
    private String initialFuel;

    @Column(name = "final_fuel")
    private String finalFuel;

    private String notes;

    @Column(name = "total_amount")
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Column(name = "deposit_amount")
    private BigDecimal depositAmount = BigDecimal.ZERO;

    @Column(name = "deposit_paid")
    private boolean depositPaid = false;

    @Column(name = "late_fee")
    private BigDecimal lateFee = BigDecimal.ZERO;

    @Column(name = "damage_fee")
    private BigDecimal damageFee = BigDecimal.ZERO;

    @Column(name = "cancellation_reason")
    private String cancellationReason;

    @Column(name = "created_by")
    private UUID createdBy;

    @Column(name = "handover_by")
    private UUID handoverBy;

    @Column(name = "returned_by")
    private UUID returnedBy;

    @Column(name = "created_at", insertable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private OffsetDateTime updatedAt;

    public Booking() {}

    public Booking(UUID id, UUID tenantId, UUID branchId, UUID customerId, UUID vehicleId, String bookingCode,
                   LocalDate pickupDate, LocalDate returnDate, LocalTime pickupTime, LocalTime returnTime,
                   BookingStatus status, Integer initialKm, Integer finalKm, String initialFuel, String finalFuel,
                   String notes, BigDecimal totalAmount, BigDecimal depositAmount, boolean depositPaid,
                   BigDecimal lateFee, BigDecimal damageFee, String cancellationReason, UUID createdBy,
                   UUID handoverBy, UUID returnedBy) {
        this.id = id;
        this.tenantId = tenantId;
        this.branchId = branchId;
        this.customerId = customerId;
        this.vehicleId = vehicleId;
        this.bookingCode = bookingCode;
        this.pickupDate = pickupDate;
        this.returnDate = returnDate;
        this.pickupTime = pickupTime;
        this.returnTime = returnTime;
        this.status = status;
        this.initialKm = initialKm;
        this.finalKm = finalKm;
        this.initialFuel = initialFuel;
        this.finalFuel = finalFuel;
        this.notes = notes;
        this.totalAmount = totalAmount;
        this.depositAmount = depositAmount;
        this.depositPaid = depositPaid;
        this.lateFee = lateFee;
        this.damageFee = damageFee;
        this.cancellationReason = cancellationReason;
        this.createdBy = createdBy;
        this.handoverBy = handoverBy;
        this.returnedBy = returnedBy;
    }

    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getTenantId() { return tenantId; }
    public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }

    public UUID getBranchId() { return branchId; }
    public void setBranchId(UUID branchId) { this.branchId = branchId; }

    public UUID getCustomerId() { return customerId; }
    public void setCustomerId(UUID customerId) { this.customerId = customerId; }

    public UUID getVehicleId() { return vehicleId; }
    public void setVehicleId(UUID vehicleId) { this.vehicleId = vehicleId; }

    public String getBookingCode() { return bookingCode; }
    public void setBookingCode(String bookingCode) { this.bookingCode = bookingCode; }

    public LocalDate getPickupDate() { return pickupDate; }
    public void setPickupDate(LocalDate pickupDate) { this.pickupDate = pickupDate; }

    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }

    public LocalTime getPickupTime() { return pickupTime; }
    public void setPickupTime(LocalTime pickupTime) { this.pickupTime = pickupTime; }

    public LocalTime getReturnTime() { return returnTime; }
    public void setReturnTime(LocalTime returnTime) { this.returnTime = returnTime; }

    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }

    public OffsetDateTime getHoldExpiresAt() { return holdExpiresAt; }
    public void setHoldExpiresAt(OffsetDateTime holdExpiresAt) { this.holdExpiresAt = holdExpiresAt; }

    public Integer getInitialKm() { return initialKm; }
    public void setInitialKm(Integer initialKm) { this.initialKm = initialKm; }

    public Integer getFinalKm() { return finalKm; }
    public void setFinalKm(Integer finalKm) { this.finalKm = finalKm; }

    public String getInitialFuel() { return initialFuel; }
    public void setInitialFuel(String initialFuel) { this.initialFuel = initialFuel; }

    public String getFinalFuel() { return finalFuel; }
    public void setFinalFuel(String finalFuel) { this.finalFuel = finalFuel; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public BigDecimal getDepositAmount() { return depositAmount; }
    public void setDepositAmount(BigDecimal depositAmount) { this.depositAmount = depositAmount; }

    public boolean isDepositPaid() { return depositPaid; }
    public void setDepositPaid(boolean depositPaid) { this.depositPaid = depositPaid; }

    public BigDecimal getLateFee() { return lateFee; }
    public void setLateFee(BigDecimal lateFee) { this.lateFee = lateFee; }

    public BigDecimal getDamageFee() { return damageFee; }
    public void setDamageFee(BigDecimal damageFee) { this.damageFee = damageFee; }

    public String getCancellationReason() { return cancellationReason; }
    public void setCancellationReason(String cancellationReason) { this.cancellationReason = cancellationReason; }

    public UUID getCreatedBy() { return createdBy; }
    public void setCreatedBy(UUID createdBy) { this.createdBy = createdBy; }

    public UUID getHandoverBy() { return handoverBy; }
    public void setHandoverBy(UUID handoverBy) { this.handoverBy = handoverBy; }

    public UUID getReturnedBy() { return returnedBy; }
    public void setReturnedBy(UUID returnedBy) { this.returnedBy = returnedBy; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }

    public static BookingBuilder builder() {
        return new BookingBuilder();
    }

    public static class BookingBuilder {
        private UUID id;
        private UUID tenantId;
        private UUID branchId;
        private UUID customerId;
        private UUID vehicleId;
        private String bookingCode;
        private LocalDate pickupDate;
        private LocalDate returnDate;
        private LocalTime pickupTime;
        private LocalTime returnTime;
        private BookingStatus status = BookingStatus.HOLD;
        private Integer initialKm;
        private Integer finalKm;
        private String initialFuel;
        private String finalFuel;
        private String notes;
        private BigDecimal totalAmount = BigDecimal.ZERO;
        private BigDecimal depositAmount = BigDecimal.ZERO;
        private boolean depositPaid = false;
        private BigDecimal lateFee = BigDecimal.ZERO;
        private BigDecimal damageFee = BigDecimal.ZERO;
        private String cancellationReason;
        private UUID createdBy;
        private UUID handoverBy;
        private UUID returnedBy;

        public BookingBuilder id(UUID id) { this.id = id; return this; }
        public BookingBuilder tenantId(UUID tenantId) { this.tenantId = tenantId; return this; }
        public BookingBuilder branchId(UUID branchId) { this.branchId = branchId; return this; }
        public BookingBuilder customerId(UUID customerId) { this.customerId = customerId; return this; }
        public BookingBuilder vehicleId(UUID vehicleId) { this.vehicleId = vehicleId; return this; }
        public BookingBuilder bookingCode(String bookingCode) { this.bookingCode = bookingCode; return this; }
        public BookingBuilder pickupDate(LocalDate pickupDate) { this.pickupDate = pickupDate; return this; }
        public BookingBuilder returnDate(LocalDate returnDate) { this.returnDate = returnDate; return this; }
        public BookingBuilder pickupTime(LocalTime pickupTime) { this.pickupTime = pickupTime; return this; }
        public BookingBuilder returnTime(LocalTime returnTime) { this.returnTime = returnTime; return this; }
        public BookingBuilder status(BookingStatus status) { this.status = status; return this; }
        public BookingBuilder initialKm(Integer initialKm) { this.initialKm = initialKm; return this; }
        public BookingBuilder finalKm(Integer finalKm) { this.finalKm = finalKm; return this; }
        public BookingBuilder initialFuel(String initialFuel) { this.initialFuel = initialFuel; return this; }
        public BookingBuilder finalFuel(String finalFuel) { this.finalFuel = finalFuel; return this; }
        public BookingBuilder notes(String notes) { this.notes = notes; return this; }
        public BookingBuilder totalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; return this; }
        public BookingBuilder depositAmount(BigDecimal depositAmount) { this.depositAmount = depositAmount; return this; }
        public BookingBuilder depositPaid(boolean depositPaid) { this.depositPaid = depositPaid; return this; }
        public BookingBuilder lateFee(BigDecimal lateFee) { this.lateFee = lateFee; return this; }
        public BookingBuilder damageFee(BigDecimal damageFee) { this.damageFee = damageFee; return this; }
        public BookingBuilder cancellationReason(String cancellationReason) { this.cancellationReason = cancellationReason; return this; }
        public BookingBuilder createdBy(UUID createdBy) { this.createdBy = createdBy; return this; }
        public BookingBuilder handoverBy(UUID handoverBy) { this.handoverBy = handoverBy; return this; }
        public BookingBuilder returnedBy(UUID returnedBy) { this.returnedBy = returnedBy; return this; }

        public Booking build() {
            return new Booking(id, tenantId, branchId, customerId, vehicleId, bookingCode, pickupDate, returnDate,
                    pickupTime, returnTime, status, initialKm, finalKm, initialFuel, finalFuel, notes, totalAmount,
                    depositAmount, depositPaid, lateFee, damageFee, cancellationReason, createdBy, handoverBy, returnedBy);
        }
    }
}
