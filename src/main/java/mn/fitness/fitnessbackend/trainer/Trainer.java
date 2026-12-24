package mn.fitness.fitnessbackend.trainer;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import com.fasterxml.jackson.annotation.JsonAlias;

@Document(collection = "trainers")
public class Trainer {

    @Id
    private String id;

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must be at most 100 characters")
    private String name;

    @Size(max = 30, message = "Phone must be at most 30 characters")
    private String phone;

    @Email(message = "Email must be a valid email address")
    @Size(max = 254, message = "Email must be at most 254 characters")
    private String email;

    @Size(max = 100, message = "Specialization must be at most 100 characters")
    @JsonAlias("specialty")
    private String specialization;

    // Kept only for backward compatibility with previously stored documents.
    private String specialty;

    @PositiveOrZero(message = "Experience must be zero or greater")
    private Integer experience;

    @Size(max = 2000, message = "Description must be at most 2000 characters")
    private String description;

    private String status = "Active";

    // Kept only for backward compatibility with previously stored documents.
    private String avatar;

    @JsonAlias("avatar")
    private String image;

    public Trainer() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void prepareForSave() {
        if (status == null || status.isBlank()) {
            status = "Active";
        }
        if (specialization == null || specialization.isBlank()) {
            specialization = specialty;
        }
        if (specialty == null || specialty.isBlank()) {
            specialty = specialization;
        }
        if (image == null || image.isBlank()) {
            image = avatar;
        }
        if (avatar == null || avatar.isBlank()) {
            avatar = image;
        }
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

    public String getSpecialty() {
        return specialization != null ? specialization : specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
        this.specialization = specialty;
    }

    public String getSpecialization() {
        return specialization != null ? specialization : specialty;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
        this.specialty = specialization;
    }

    public Integer getExperience() {
        return experience;
    }

    public void setExperience(Integer experience) {
        this.experience = experience;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getAvatar() {
        return image != null ? image : avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
        this.image = avatar;
    }

    public String getImage() {
        return image != null ? image : avatar;
    }

    public void setImage(String image) {
        this.image = image;
        this.avatar = image;
    }
}