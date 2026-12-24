
package mn.fitness.fitnessbackend.email;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendPasswordResetCode(String toEmail, String code) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("GLADIATORS FITNESS CLUB - Нууц үг сэргээх");

        message.setText(
                "Сайн байна уу!\n\n" +
                        "Таны нууц үг сэргээх баталгаажуулах код:\n\n" +
                        code + "\n\n" +
                        "Энэ код 10 минутын хугацаанд хүчинтэй.\n" +
                        "Кодыг бусдад дамжуулж болохгүй.\n\n" +
                        "GLADIATORS FITNESS CLUB"
        );

        mailSender.send(message);
    }
}
