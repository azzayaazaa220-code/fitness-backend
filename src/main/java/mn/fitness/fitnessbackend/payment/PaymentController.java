package mn.fitness.fitnessbackend.payment;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping({"/api/payments", "/api/payment-requests"})
public class PaymentController {

    private final PaymentService paymentService;
    private final ReceiptStorageService receiptStorageService;

    public PaymentController(
            PaymentService paymentService,
            ReceiptStorageService receiptStorageService) {
        this.paymentService = paymentService;
        this.receiptStorageService = receiptStorageService;
    }

    @GetMapping
    public List<Payment> getPayments() {
        return paymentService.getAllPayments();
    }

    @GetMapping("/history")
    public List<Payment> getPaymentHistory(Authentication authentication) {
        return paymentService.getPayments(authentication);
    }

    @GetMapping("/my")
    public List<Payment> getMyPayments(Authentication authentication) {
        return paymentService.getMyPayments(authentication);
    }

    @GetMapping("/pending")
    public List<Payment> getPendingPayments(Authentication authentication) {
        return paymentService.getPayments(authentication).stream()
                .filter(payment -> "PENDING".equals(payment.getStatus()))
                .toList();
    }

    @GetMapping("/{id}")
    public Payment getPayment(
            @PathVariable String id,
            Authentication authentication) {
        return paymentService.getPayment(id, authentication);
    }

    @PostMapping
    public ResponseEntity<Payment> createPaymentRequest(
            @Valid @RequestBody PaymentRequest request,
            Authentication authentication) {
        Payment payment = paymentService.createRequest(
                authentication.getName(),
                request.planId() != null
                        ? request.planId()
                        : request.membershipPlanId(),
                request.paymentMethod());
        return ResponseEntity.status(HttpStatus.CREATED).body(payment);
    }

    @RequestMapping(
            path = "/{id}/approve",
            method = {RequestMethod.POST, RequestMethod.PUT})
    public Payment approvePayment(
            @PathVariable String id,
            @Valid @RequestBody(required = false) ReviewRequest request) {
        return paymentService.approve(
                id, request == null ? null : request.adminNote());
    }

    @RequestMapping(
            path = "/{id}/reject",
            method = {RequestMethod.POST, RequestMethod.PUT})
    public Payment rejectPayment(
            @PathVariable String id,
            @Valid @RequestBody(required = false) ReviewRequest request) {
        return paymentService.reject(
                id, request == null ? null : request.adminNote());
    }

    // Retained for compatibility; ADMIN may edit only method and note on PENDING requests.
    @PutMapping("/{id}")
    public Payment updatePayment(
            @PathVariable String id,
            @Valid @RequestBody PaymentUpdateRequest request) {
        return paymentService.updatePendingRequest(
                id, request.paymentMethod(), request.adminNote());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePayment(@PathVariable String id) {
        paymentService.deleteRequest(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(
            value = "/{id}/receipt",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Payment uploadReceipt(
            @PathVariable String id,
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {
        return paymentService.uploadReceipt(id, file, authentication);
    }

    @GetMapping("/{id}/receipt")
    public ResponseEntity<Resource> getReceipt(
            @PathVariable String id,
            Authentication authentication) {
        Payment payment = paymentService.getPayment(id, authentication);

        if (payment.getReceiptFileName() == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Баримтын зураг олдсонгүй");
        }

        Resource resource = receiptStorageService.load(
                payment.getReceiptFileName());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    public record PaymentRequest(
            String planId,
            String membershipPlanId,
            @NotBlank(message = "paymentMethod is required")
            String paymentMethod) {
    }

    public record ReviewRequest(
            @Size(max = 1000, message = "adminNote must be at most 1000 characters")
            String adminNote) {
    }

    public record PaymentUpdateRequest(
            @NotBlank(message = "paymentMethod is required")
            String paymentMethod,
            @Size(max = 1000, message = "adminNote must be at most 1000 characters")
            String adminNote) {
    }
}
