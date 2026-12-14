package com.example.maidbooking.entity;

import com.example.maidbooking.enums.Gender;
import com.example.maidbooking.enums.ServiceType;
import com.example.maidbooking.model.TimeSlot;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "maids", indexes = @Index(name = "idx_maid_locality", columnList = "locality"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Maid {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String locality;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Gender gender;

    @ElementCollection
    @CollectionTable(name = "maid_services", joinColumns = @JoinColumn(name = "maid_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "service_type", length = 20)
    private Set<ServiceType> services = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "maid_skills", joinColumns = @JoinColumn(name = "maid_id"))
    @Column(name = "skill")
    private Set<String> skills = new HashSet<>();

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal hourlyRate;

    @Column(nullable = false)
    private double rating;

    @ElementCollection
    @CollectionTable(name = "maid_availability", joinColumns = @JoinColumn(name = "maid_id"))
    private List<AvailabilityWindow> availabilityWindows = new ArrayList<>();

    public Maid(String name,
                String locality,
                Gender gender,
                Set<ServiceType> services,
                Set<String> skills,
                BigDecimal hourlyRate,
                double rating,
                List<AvailabilityWindow> availabilityWindows) {
        this.name = name;
        this.locality = locality;
        this.gender = gender;
        this.services = new HashSet<>(services);
        this.skills = skills.stream()
                .map(skill -> skill.trim().toLowerCase(Locale.ROOT))
                .collect(Collectors.toCollection(HashSet::new));
        this.hourlyRate = hourlyRate;
        this.rating = rating;
        this.availabilityWindows = new ArrayList<>(availabilityWindows);
    }

    public boolean offers(ServiceType serviceType) {
        return services.contains(serviceType);
    }

    public boolean isWorkingDuring(TimeSlot slot) {
        return availabilityWindows.stream().anyMatch(window -> window.covers(slot));
    }
}
