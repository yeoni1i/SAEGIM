package com.cotereview.notify;

import com.cotereview.config.AppProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class EmailSender {

    private static final Logger log = LoggerFactory.getLogger(EmailSender.class);

    private final ObjectProvider<JavaMailSender> mail;
    private final AppProperties properties;

    public EmailSender(ObjectProvider<JavaMailSender> mail, AppProperties properties) {
        this.mail = mail;
        this.properties = properties;
    }

    public boolean send(String to, String subject, String body) {
        JavaMailSender sender = mail.getIfAvailable();
        if (sender == null) {
            log.info("[메일 서버가 없어 화면에만 출력] {}\n{}", subject, body);
            return true;
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(properties.mailFrom());
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        try {
            sender.send(message);
            return true;
        } catch (MailException e) {
            log.warn("이메일 발송 실패: {}", e.toString());
            return false;
        }
    }
}
