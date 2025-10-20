package sn.edu.isepat.Yoon.services.notifications;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import sn.edu.isepat.Yoon.entities.Utilisateur;
import jakarta.mail.internet.MimeMessage;



@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {


    private final JavaMailSender mailSender;

    public void envoyerEmailValidationInscription(Utilisateur expert) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(expert.getEmail());
            helper.setSubject("Votre inscription a été validée - Yoon");

            String content = buildValidationEmailContent(expert);
            helper.setText(content, true);

            mailSender.send(message);
            log.info("Email de validation envoyé à: {}", expert.getEmail());
        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de l'email: ", e);
        }
    }

    private String buildValidationEmailContent(Utilisateur expert) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <style>
                    body { font-family: Arial, sans-serif; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { background-color: #2c3e50; color: white; padding: 20px; text-align: center; }
                    .content { padding: 20px; background-color: #f8f9fa; }
                    .button { display: inline-block; padding: 10px 20px; background-color: #3498db; color: white; text-decoration: none; border-radius: 5px; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>Bienvenue sur Yoon</h1>
                    </div>
                    <div class="content">
                        <h2>Félicitations %s!</h2>
                        <p>Votre inscription en tant qu'expert juridique a été validée avec succès.</p>
                        <p>Vous pouvez maintenant accéder à toutes les fonctionnalités de la plateforme.</p>
                        <br>
                        <a href="https://yoon.sn/login" class="button">Se connecter</a>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(expert.getNom());
    }
}
