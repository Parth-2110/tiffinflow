
package com.tiffinflow.settings;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Entity
@Table(name = "business_settings")
public class BusinessSettings {

    @Id
    @Column(name = "singleton_id")
    private Short singletonId = 1;

    @Column(name = "business_name", nullable = false, length = 150)
    private String businessName;

    @Column(name = "contact_number", nullable = false, length = 10)
    private String contactNumber;

    @Column(name = "currency_code", nullable = false, length = 3)
    private String currencyCode = "INR";

    @Column(name = "timezone", nullable = false, length = 50)
    private String timezone = "Asia/Kolkata";

    @Column(name = "breakfast_cutoff_time", nullable = false)
    private LocalTime breakfastCutoffTime;

    @Column(name = "lunch_cutoff_time", nullable = false)
    private LocalTime lunchCutoffTime;

    @Column(name = "dinner_cutoff_time", nullable = false)
    private LocalTime dinnerCutoffTime;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    protected BusinessSettings() {
        // Required by JPA
    }

    @PrePersist
    protected void onCreate() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = OffsetDateTime.now(ZoneOffset.UTC);
    }

    public Short getSingletonId() {
        return singletonId;
    }

    public String getBusinessName() {
        return businessName;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public String getTimezone() {
        return timezone;
    }

    public LocalTime getBreakfastCutoffTime() {
        return breakfastCutoffTime;
    }

    public LocalTime getLunchCutoffTime() {
        return lunchCutoffTime;
    }

    public LocalTime getDinnerCutoffTime() {
        return dinnerCutoffTime;
    }

    public void setBusinessName(String businessName) {
        this.businessName = businessName;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public void setBreakfastCutoffTime(LocalTime breakfastCutoffTime) {
        this.breakfastCutoffTime = breakfastCutoffTime;
    }

    public void setLunchCutoffTime(LocalTime lunchCutoffTime) {
        this.lunchCutoffTime = lunchCutoffTime;
    }

    public void setDinnerCutoffTime(LocalTime dinnerCutoffTime) {
        this.dinnerCutoffTime = dinnerCutoffTime;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }
}
