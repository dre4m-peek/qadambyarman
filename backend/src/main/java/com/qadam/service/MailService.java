package com.qadam.service;

import com.qadam.config.AppProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Sends e-mail. Without a configured mail server (spring.mail.host + qadam.mail.from) it works in DEMO MODE:
 * the message is printed to the server log, so password recovery can be shown without any e-mail account.
 */
@Service
public class MailService {

    private static final Logger log = LoggerFactory.getLogger(MailService.class);

    private final ObjectProvider<JavaMailSender> sender;
    private final AppProperties props;

    public MailService(ObjectProvider<JavaMailSender> sender, AppProperties props) {
        this.sender = sender;
        this.props = props;
    }

    public void sendPasswordReset(String to, String link, String lang) {
        JavaMailSender mailSender = sender.getIfAvailable();
        String from = props.mail() == null ? null : props.mail().from();
        if (mailSender == null || from == null || from.isBlank()) {
            log.warn("DEMO MODE (no mail server configured). Password reset link for {}: {}", to, link);
            return;
        }
        boolean ru = "ru".equals(LangUtil.normalize(lang));
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject(ru ? "QADAM: восстановление пароля" : "QADAM: құпиясөзді қалпына келтіру");
        message.setText(ru
                ? "Чтобы задать новый пароль, откройте ссылку (действует 30 минут):\n" + link
                        + "\n\nЕсли вы ничего не просили, просто проигнорируйте это письмо."
                : "Жаңа құпиясөз қою үшін сілтемені ашыңыз (30 минут жарамды):\n" + link
                        + "\n\nЕгер сіз сұрамаған болсаңыз, бұл хатты елемеңіз.");
        try {
            mailSender.send(message);
        } catch (MailException e) {
            // the person always gets the same answer ("if the e-mail exists, a letter is sent"), so only log
            log.error("Could not send mail to {}: {}", to, e.getMessage());
        }
    }
}
