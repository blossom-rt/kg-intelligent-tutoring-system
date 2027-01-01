package com.cupk.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.cupk.common.BusinessException;
import com.cupk.email.EmailService;
import com.cupk.mapper.SysEmailCodeMapper;
import com.cupk.pojo.SysEmailCode;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * SysUserServiceImpl#sendEmailCode 单元测试（未配置前置拦截、先落库后发信与失败补偿删除）
 */
@ExtendWith(MockitoExtension.class)
class SysUserServiceEmailCodeTest {

    @Mock
    private SysEmailCodeMapper sysEmailCodeMapper;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private SysUserServiceImpl sysUserService;

    @BeforeAll
    static void initTableInfo() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), SysEmailCode.class);
    }

    @Test
    void rejectsWithoutPersistingWhenMailNotConfigured() {
        when(sysEmailCodeMapper.selectOne(any())).thenReturn(null);
        when(emailService.isConfigured()).thenReturn(false);

        assertThatThrownBy(() -> sysUserService.sendEmailCode("user@example.com", "register"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("未配置");

        verify(sysEmailCodeMapper, never()).insert(any(SysEmailCode.class));
        verify(emailService, never()).sendCode(anyString(), anyString(), anyString());
    }

    @Test
    void compensatesPersistedCodeWhenEmailDeliveryFails() {
        when(sysEmailCodeMapper.selectOne(any())).thenReturn(null);
        when(emailService.isConfigured()).thenReturn(true);
        doAnswer(invocation -> {
            SysEmailCode record = invocation.getArgument(0);
            record.setId(101);
            return 1;
        }).when(sysEmailCodeMapper).insert(any(SysEmailCode.class));
        doThrow(new BusinessException("验证码邮件发送失败，请稍后重试"))
                .when(emailService).sendCode(anyString(), anyString(), anyString());

        assertThatThrownBy(() -> sysUserService.sendEmailCode("user@example.com", "register"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("发送失败");

        InOrder order = inOrder(sysEmailCodeMapper, emailService);
        order.verify(sysEmailCodeMapper).insert(any(SysEmailCode.class));
        order.verify(emailService).sendCode(eq("user@example.com"), anyString(), eq("register"));
        order.verify(sysEmailCodeMapper).deleteById(101);
    }

    @Test
    void persistsBeforeSendingWhenEmailDeliverySucceeds() {
        when(sysEmailCodeMapper.selectOne(any())).thenReturn(null);
        when(emailService.isConfigured()).thenReturn(true);

        sysUserService.sendEmailCode("user@example.com", "register");

        ArgumentCaptor<SysEmailCode> recordCaptor = ArgumentCaptor.forClass(SysEmailCode.class);
        ArgumentCaptor<String> sentCodeCaptor = ArgumentCaptor.forClass(String.class);
        InOrder order = inOrder(sysEmailCodeMapper, emailService);
        order.verify(sysEmailCodeMapper).insert(recordCaptor.capture());
        order.verify(emailService).sendCode(eq("user@example.com"), sentCodeCaptor.capture(), eq("register"));

        SysEmailCode saved = recordCaptor.getValue();
        assertThat(saved.getEmail()).isEqualTo("user@example.com");
        assertThat(saved.getType()).isEqualTo("register");
        assertThat(saved.getCode()).isEqualTo(sentCodeCaptor.getValue()).matches("\\d{6}");
        assertThat(saved.getIsUsed()).isZero();
        assertThat(saved.getExpireTime()).isNotNull();
        verify(sysEmailCodeMapper, never()).deleteById(any(java.io.Serializable.class));
    }
}
