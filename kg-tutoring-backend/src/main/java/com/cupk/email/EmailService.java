package com.cupk.email;

import com.cupk.common.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * 邮件发送服务（用于发送验证码等）
 */
@Slf4j
@Service
public class EmailService {

    private final JavaMailSender mailSender;

    /** 发件人邮箱 */
    private final String from;

    @Autowired
    public EmailService(JavaMailSender mailSender, @Value("${spring.mail.username:}") String from) {
        this.mailSender = mailSender;
        this.from = from;
    }

    /**
     * 是否已配置发件人邮箱
     */
    public boolean isConfigured() {
        return from != null && !from.isBlank();
    }

    /**
     * 发送简单邮件
     *
     * @param to      收件人邮箱
     * @param subject 邮件主题
     * @param content 邮件正文
     */
    public void send(String to, String subject, String content) {
        if (!isConfigured()) {
            log.warn("发件人邮箱 spring.mail.username 未配置，无法发送邮件 -> {}", to);
            throw new BusinessException("邮件服务未配置，暂无法发送验证码");
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(content);
            mailSender.send(message);
            log.info("邮件发送成功 -> {}", to);
        } catch (Exception e) {
            log.error("邮件发送失败 -> {}", to, e);
            throw new BusinessException("验证码邮件发送失败，请稍后重试");
        }
    }

    /**
     * 发送验证码
     *
     * @param to   收件人邮箱
     * @param code 六位验证码
     * @param type 验证码类型（register / reset）
     */
    public void sendCode(String to, String code, String type) {
        String subject = type.equals("reset") ? "找回密码验证码" : "注册验证码";
        String content = "您好，您的验证码为：" + code + "，有效期5分钟，请勿泄露给他人。";
        send(to, subject, content);
    }
}
