package mn.fitness.fitnessbackend.membership;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

@Document(collection = "memberships")
public class Membership {

    @Id
    private String id;

    @NotBlank(message = "Membership name is required")
    @Size(max = 100, message = "Membership name must be at most 100 characters")
    private String name;

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be greater than zero")
    private Double price;

    @NotNull(message = "Duration is required")
    @Positive(message = "Duration must be greater than zero")
    private Integer duration;

    @Positive(message = "Duration in days must be greater than zero")
    private Integer durationDays;

    @Size(max = 2000, message = "Description must be at most 2000 characters")
    private String description;

    @Pattern(
            regexp = "(?i)^(active|inactive)$",
            message = "Status must be Active or Inactive"
    )
    private String status = "Active";

    private Boolean active;

    private LocalDate createdDate;

    public Membership() {
    }

    public void prepareForSave() {
        if (createdDate == null) {
            createdDate = LocalDate.now();
        }

        if (status == null || status.isBlank()) {
            status = "Active";
        }
        if (active != null) {
            status = active ? "Active" : "Inactive";
        } else {
            active = "Active".equalsIgnoreCase(status);
        }
        if (durationDays == null && duration != null) {
            durationDays = duration * 30;
        }
        if (duration == null && durationDays != null) {
            duration = Math.max(1, (durationDays + 29) / 30);
        }
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Integer getDuration() {
        return duration != null ? duration
                : (durationDays == null ? null : Math.max(1, (durationDays + 29) / 30));
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
        if (duration != null) {
            durationDays = duration * 30;
        }
    }

    public Integer getDurationDays() {
        return durationDays != null ? durationDays
                : (duration == null ? null : duration * 30);
    }

    public void setDurationDays(Integer durationDays) {
        this.durationDays = durationDays;
        if (durationDays != null) {
            duration = Math.max(1, (durationDays + 29) / 30);
        }
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
        this.active = "Active".equalsIgnoreCase(status);
    }

    public boolean isActive() {
        return active != null ? active : "active".equalsIgnoreCase(status);
    }

    public void setActive(Boolean active) {
        this.active = active;
        if (active != null) {
            status = active ? "Active" : "Inactive";
        }
    }

    public LocalDate getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDate createdDate) {
        this.createdDate = createdDate;
    }
}