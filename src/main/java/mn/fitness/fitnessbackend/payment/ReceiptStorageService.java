
package mn.fitness.fitnessbackend.payment;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;

@Service
public class ReceiptStorageService {

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp"
    );

    private final Path storageDirectory;

    public ReceiptStorageService(
            @Value("${app.upload.receipt-dir:uploads/receipts}")
            String uploadDirectory) {

        this.storageDirectory = Paths.get(uploadDirectory)
                .toAbsolutePath()
                .normalize();

        try {
            Files.createDirectories(storageDirectory);
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Receipt upload folder could not be created",
                    exception
            );
        }
    }

    public String save(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Баримтын зураг сонгоно уу"
            );
        }

        if (file.getSize() > 5L * 1024 * 1024) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Зургийн хэмжээ 5MB-аас хэтэрч болохгүй"
            );
        }

        String contentType = file.getContentType();

        if (contentType == null ||
                !ALLOWED_TYPES.contains(contentType.toLowerCase())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Зөвхөн JPG, PNG, WEBP зураг оруулна уу"
            );
        }

        String extension = switch (contentType.toLowerCase()) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Зургийн формат буруу байна"
            );
        };

        String storedFileName = UUID.randomUUID() + extension;
        Path destination = storageDirectory.resolve(storedFileName)
                .normalize();

        if (!destination.startsWith(storageDirectory)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid file path"
            );
        }

        try {
            Files.copy(file.getInputStream(), destination);
            return storedFileName;
        } catch (IOException exception) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Баримтын зураг хадгалахад алдаа гарлаа"
            );
        }
    }

    public Resource load(String fileName) {

        if (fileName == null ||
                !fileName.matches("[a-fA-F0-9-]+\\.(jpg|png|webp)")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Файлын нэр буруу байна"
            );
        }

        Path filePath = storageDirectory.resolve(fileName).normalize();

        if (!filePath.startsWith(storageDirectory) ||
                !Files.isRegularFile(filePath)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Баримтын зураг олдсонгүй"
            );
        }

        try {
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() && resource.isReadable()) {
                return resource;
            }

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Баримтын зураг уншигдахгүй байна"
            );

        } catch (MalformedURLException exception) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Зургийг уншихад алдаа гарлаа"
            );
        }
    }
}
