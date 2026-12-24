
package mn.fitness.fitnessbackend.payment;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Document(collection = "payments")
public class Payment {

    @Id
    private String id;

    private String memberId;
    private String memberName;
    private String membershipPlanId;
    private String planId;
    private String planName;
    private Integer membershipDurationMonths;
    private Integer durationDays;
    private Double amount;
    private String paymentMethod;
    private String status = "PENDING";
    private LocalDateTime requestedAt;
    private LocalDateTime approvedAt;
    private String adminNote;
    private LocalDate paymentDate;

    // Банкны шилжүүлгийн баримтын мэдээлэл
    private String receiptImageUrl;
    private String receiptFileName;
    private LocalDateTime receiptUploadedAt;

    public Payment() {
    }

    public void prepareForSave() {
        if (requestedAt == null) {
            requestedAt = LocalDateTime.now();
        }
        if (paymentDate == null) {
            paymentDate = requestedAt.toLocalDate();
        }
        if (status == null || status.isBlank()) {
            status = "PENDING";
        }
        if (planId == null) {
            planId = membershipPlanId;
        }
        if (membershipPlanId == null) {
            membershipPlanId = planId;
        }
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getMemberId() { return memberId; }
    public void setMemberId(String memberId) { this.memberId = memberId; }

    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }

    public String getMembershipPlanId() { return membershipPlanId; }
    public void setMembershipPlanId(String membershipPlanId) {
        this.membershipPlanId = membershipPlanId;
        this.planId = membershipPlanId;
    }

    public String getPlanId() {
        return planId != null ? planId : membershipPlanId;
    }
    public void setPlanId(String planId) {
        this.planId = planId;
        this.membershipPlanId = planId;
    }

    public String getPlanName() { return planName; }
    public void setPlanName(String planName) { this.planName = planName; }

    public Integer getMembershipDurationMonths() {
        return membershipDurationMonths;
    }
    public void setMembershipDurationMonths(Integer months) {
        this.membershipDurationMonths = months;
        if (durationDays == null && months != null) {
            durationDays = months * 30;
        }
    }

    public Integer getDurationDays() { return durationDays; }
    public void setDurationDays(Integer durationDays) {
        this.durationDays = durationDays;
    }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getRequestedAt() { return requestedAt; }
    public void setRequestedAt(LocalDateTime requestedAt) {
        this.requestedAt = requestedAt;
    }

    public LocalDateTime getApprovedAt() { return approvedAt; }
    public void setApprovedAt(LocalDateTime approvedAt) {
        this.approvedAt = approvedAt;
    }

    public String getAdminNote() { return adminNote; }
    public void setAdminNote(String adminNote) { this.adminNote = adminNote; }

    public LocalDate getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDate paymentDate) {
        this.paymentDate = paymentDate;
    }

    public String getReceiptImageUrl() { return receiptImageUrl; }
    public void setReceiptImageUrl(String receiptImageUrl) {
        this.receiptImageUrl = receiptImageUrl;
    }

    public String getReceiptFileName() { return receiptFileName; }
    public void setReceiptFileName(String receiptFileName) {
        this.receiptFileName = receiptFileName;
    }

    public LocalDateTime getReceiptUploadedAt() {
        return receiptUploadedAt;
    }
    public void setReceiptUploadedAt(LocalDateTime receiptUploadedAt) {
        this.receiptUploadedAt = receiptUploadedAt;
    }
}
