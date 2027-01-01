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
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * SysUserServiceImpl#sendEmailCode 单元测试（发信失败不落库、成功后再落库）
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
    void doesNotPersistCodeWhenEmailDeliveryFails() {
        when(sysEmailCodeMapper.selectOne(any())).thenReturn(null);
        doThrow(new BusinessException("邮件服务未配置，暂无法发送验证码"))
                .when(emailService).sendCode(anyString(), anyString(), anyString());

        assertThatThrownBy(() -> sysUserService.sendEmailCode("user@example.com", "register"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("未配置");

        verify(sysEmailCodeMapper, never()).insert(any(SysEmailCode.class));
    }

    @Test
    void persistsCodeAfterEmailDeliverySucceeds() {
        when(sysEmailCodeMapper.selectOne(any())).thenReturn(null);

        sysUserService.sendEmailCode("user@example.com", "register");

        ArgumentCaptor<String> sentCodeCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailService).sendCode(eq("user@example.com"), sentCodeCaptor.capture(), eq("register"));

        ArgumentCaptor<SysEmailCode> recordCaptor = ArgumentCaptor.forClass(SysEmailCode.class);
        verify(sysEmailCodeMapper).insert(recordCaptor.capture());

        SysEmailCode saved = recordCaptor.getValue();
        assertThat(saved.getEmail()).isEqualTo("user@example.com");
        assertThat(saved.getType()).isEqualTo("register");
        assertThat(saved.getCode()).isEqualTo(sentCodeCaptor.getValue()).matches("\\d{6}");
        assertThat(saved.getIsUsed()).isZero();
        assertThat(saved.getExpireTime()).isNotNull();
    }
}
