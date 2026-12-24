package mn.fitness.fitnessbackend.member;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Document(collection = "members")
public class Member {

    @Id
    private String id;

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must be at most 100 characters")
    private String name;

    @Size(max = 30, message = "Phone must be at most 30 characters")
    private String phone;

    @Pattern(
            regexp = "(?i)^\\s*$|^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$",
            message = "Email must be a valid email address"
    )
    @Size(max = 254, message = "Email must be at most 254 characters")
    private String email;

    private String plan;

    private String membershipPlanId;

    private LocalDate membershipStartedAt;

    private LocalDate membershipExpiresAt;

    private LocalDate joinDate = LocalDate.now();

    private String status;

    private String avatar;

    public Member() {
    }

    public Member(
            String name,
            String phone,
            String email,
            String plan,
            LocalDate joinDate,
            String status,
            String avatar
    ) {
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.plan = plan;
        this.joinDate = joinDate;
        this.status = status;
        this.avatar = avatar;
    }

    public void prepareForSave() {
        if (joinDate == null) {
            joinDate = LocalDate.now();
        }

        if (status == null || status.isEmpty()) {
            status = "Active";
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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPlan() {
        return plan;
    }

    public void setPlan(String plan) {
        this.plan = plan;
    }

    public String getMembershipPlanId() {
        return membershipPlanId;
    }

    public void setMembershipPlanId(String membershipPlanId) {
        this.membershipPlanId = membershipPlanId;
    }

    public LocalDate getMembershipStartedAt() {
        return membershipStartedAt;
    }

    public void setMembershipStartedAt(LocalDate membershipStartedAt) {
        this.membershipStartedAt = membershipStartedAt;
    }

    public LocalDate getMembershipExpiresAt() {
        return membershipExpiresAt;
    }

    public void setMembershipExpiresAt(LocalDate membershipExpiresAt) {
        this.membershipExpiresAt = membershipExpiresAt;
    }

    public LocalDate getJoinDate() {
        return joinDate;
    }

    public void setJoinDate(LocalDate joinDate) {
        this.joinDate = joinDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }
}