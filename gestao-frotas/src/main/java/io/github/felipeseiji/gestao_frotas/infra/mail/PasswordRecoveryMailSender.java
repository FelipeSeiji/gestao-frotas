package io.github.felipeseiji.gestao_frotas.infra.mail;

import java.net.URI;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class PasswordRecoveryMailSender {
    private final JavaMailSender mailSender;
    private final String resetUrl;
    private final String from;

    public PasswordRecoveryMailSender(JavaMailSender mailSender,
            @Value("${app.password-reset.url:}") String resetUrl,
            @Value("${app.mail.from:}") String from) {
        this.mailSender = mailSender;
        this.resetUrl = resetUrl;
        this.from = from;
        if (!resetUrl.isBlank()) {
            URI uri = URI.create(resetUrl);
            if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null
                    || uri.getRawQuery() != null || uri.getFragment() != null || uri.getUserInfo() != null) {
                throw new IllegalArgumentException("A URL de recuperação deve usar HTTPS, sem parâmetros, fragmentos ou credenciais");
            }
        }
    }

    public boolean isConfigured() {
        return !resetUrl.isBlank() && !from.isBlank();
    }

    public void sendResetLink(String email, String token) {
        String link = UriComponentsBuilder.fromUriString(resetUrl).fragment("token=" + token)
                .build().toUriString();
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(email);
        message.setSubject("Recuperação de senha — Gestão de Frotas");
        message.setText("Use o link abaixo para definir uma nova senha. Ele expira em 15 minutos e só pode ser usado uma vez.\n\n"
                + link + "\n\nSe você não solicitou a recuperação, ignore esta mensagem.");
        mailSender.send(message);
    }
}
