package ru.itmo.sharely.notify.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class EmailSender {

    private final JavaMailSender sender;
    private final String from;
    private volatile String lastError;

    public EmailSender(ObjectProvider<JavaMailSender> sender, @Value("${sharely.mail.from:}") String from) {
        this.sender = sender.getIfAvailable();
        this.from = from;
    }

    public boolean enabled() {
        return sender != null;
    }

    public String from() {
        return from;
    }

    public String lastError() {
        return lastError;
    }

    public boolean send(String to, String subject, String text) {
        if (sender == null) {
            log.atInfo().addKeyValue("to", mask(to)).log("Письмо не отправлено: SMTP не настроен (эмуляция)");
            return true;
        }
        SimpleMailMessage message = new SimpleMailMessage();
        if (!from.isBlank()) {
            message.setFrom(from);
        }
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        try {
            sender.send(message);
            lastError = null;
            log.atInfo().addKeyValue("to", mask(to)).log("Письмо отправлено");
            return true;
        } catch (MailException e) {
            lastError = e.getMessage();
            log.atError().setCause(e).addKeyValue("to", mask(to)).log("Не удалось отправить письмо");
            return false;
        }
    }

    private static String mask(String email) {
        int at = email == null ? -1 : email.indexOf('@');
        return at <= 1 ? "***" : email.charAt(0) + "***" + email.substring(at);
    }
}
