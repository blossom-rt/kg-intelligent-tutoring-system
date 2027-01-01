package com.cupk.email;

import com.cupk.common.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

/**
 * EmailService 纯单元测试（未配置发件人、发送失败传播与正常发送）
 */
@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @Test
    void rejectsWhenFromIsBlank() {
        for (String blankFrom : new String[]{null, "", "   "}) {
            EmailService service = new EmailService(mailSender, blankFrom);
            assertThat(service.isConfigured()).isFalse();
            assertThatThrownBy(() -> service.sendCode("user@example.com", "123456", "register"))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("未配置");
        }
        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void propagatesFailureWhenMailSenderThrows() {
        EmailService service = new EmailService(mailSender, "noreply@example.com");
        doThrow(new MailSendException("SMTP down"))
                .when(mailSender).send(any(SimpleMailMessage.class));

        assertThatThrownBy(() -> service.sendCode("user@example.com", "123456", "reset"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("发送失败");
    }

    @Test
    void sendsVerificationCodeWhenConfigured() {
        EmailService service = new EmailService(mailSender, "noreply@example.com");
        assertThat(service.isConfigured()).isTrue();

        service.sendCode("user@example.com", "123456", "reset");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());
        SimpleMailMessage msg = captor.getValue();
        assertThat(msg.getFrom()).isEqualTo("noreply@example.com");
        assertThat(msg.getTo()).containsExactly("user@example.com");
        assertThat(msg.getSubject()).isEqualTo("找回密码验证码");
        assertThat(msg.getText()).contains("123456");
    }
}
