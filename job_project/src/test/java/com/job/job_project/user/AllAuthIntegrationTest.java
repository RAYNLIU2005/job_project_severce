package com.job.job_project.user;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Disabled;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.Sql.ExecutionPhase;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class AllAuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    // 用例1：未登录访问 /api/auth/session
    // 校验点：
    // - 未携带会话时，控制器抛 BizException(401)，由全局异常处理器映射为 HTTP 401
    // - 返回体业务码 $.code=401
    @Test
    void session_without_login_should_return_401() throws Exception {
        mockMvc.perform(get("/api/auth/session"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401));
    }

    // 用例2：登录成功后查询 /api/auth/session
    // 校验点：
    // - /login 登录成功 HTTP 200 且 $.code=0
    // - 服务端在会话中写入 uid/accountNo/role/isAdmin/permissions
    // - 使用同一会话访问 /session，HTTP 200 且返回标准字段 userId/role/admin/permissions
    @Test
    @Sql(scripts = "/testdata/init_user_239990517.sql", executionPhase = ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "/testdata/cleanup_user_239990517.sql", executionPhase = ExecutionPhase.AFTER_TEST_METHOD)
    void login_then_session_should_work_with_real_db() throws Exception {
        String body = "{\n" +
                "  \"accountNo\": \"239990517\",\n" +
                "  \"password\": \"990517\"\n" +
                "}";

        MvcResult loginRes = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.accountNo").value("239990517"))
                .andExpect(jsonPath("$.data.role").exists())
                .andExpect(jsonPath("$.data.admin").isBoolean())
                .andReturn();

        MockHttpSession session = (MockHttpSession) loginRes.getRequest().getSession(false);

        mockMvc.perform(get("/api/auth/session").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.userId").isNumber())
                .andExpect(jsonPath("$.data.role").exists())
                .andExpect(jsonPath("$.data.admin").isBoolean())
                .andExpect(jsonPath("$.data.permissions").isArray());
    }

    // 用例3：登录失败（错误密码）
    // 校验点：
    // - login 失败时返回 HTTP 401，且 $.code=401
    @Test
    @Sql(scripts = "/testdata/init_user_239990517.sql", executionPhase = ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "/testdata/cleanup_user_239990517.sql", executionPhase = ExecutionPhase.AFTER_TEST_METHOD)
    void login_wrong_password_should_return_401() throws Exception {
        String body = "{\n" +
                "  \"accountNo\": \"239990517\",\n" +
                "  \"password\": \"wrongpw\"\n" +
                "}";

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401));
    }

    // 用例4：登出并验证会话失效
    // 校验点：
    // - /logout 返回 HTTP 200 且 $.code=0
    // - 使用同一会话再次访问 /session，返回 HTTP 401（未登录）
    @Test
    @Sql(scripts = "/testdata/init_user_239990517.sql", executionPhase = ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "/testdata/cleanup_user_239990517.sql", executionPhase = ExecutionPhase.AFTER_TEST_METHOD)
    void logout_should_invalidate_session() throws Exception {
        String body = "{\n" +
                "  \"accountNo\": \"239990517\",\n" +
                "  \"password\": \"990517\"\n" +
                "}";
        MvcResult loginRes = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andReturn();
        MockHttpSession session = (MockHttpSession) loginRes.getRequest().getSession(false);

        mockMvc.perform(post("/api/auth/logout").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));

        mockMvc.perform(get("/api/auth/session").session(session))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401));
    }

    // 用例5：自助改密成功 + 用新密码登录
    // 业务规则：
    // - 自助改密需同时校验：账号后六位 verifyCode + 旧密码 currentPassword
    // - 新密码策略：长度6-12，且必须包含字母
    // 校验点：
    // - /change-password 成功 HTTP 200 且 $.code=0
    // - 用新密码 /login 成功
    @Test
    @Sql(scripts = "/testdata/init_user_239990517.sql", executionPhase = ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "/testdata/cleanup_user_239990517.sql", executionPhase = ExecutionPhase.AFTER_TEST_METHOD)
    void change_password_should_update_and_login_success() throws Exception {
        String changeBody = "{\n" +
                "  \"accountNo\": \"239990517\",\n" +
                "  \"currentPassword\": \"990517\",\n" +
                "  \"newPassword\": \"a123456\",\n" +
                "  \"verifyCode\": \"990517\"\n" +
                "}";
        mockMvc.perform(post("/api/auth/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(changeBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));

        String loginBody = "{\n" +
                "  \"accountNo\": \"239990517\",\n" +
                "  \"password\": \"a123456\"\n" +
                "}";
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.accountNo").value("239990517"));
    }

    // 用例6：自助改密密码策略失败
    // 校验点：
    // - 无字母 或 长度过短，返回 HTTP 400，$.code=400
    @Test
    @Sql(scripts = "/testdata/init_user_239990517.sql", executionPhase = ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "/testdata/cleanup_user_239990517.sql", executionPhase = ExecutionPhase.AFTER_TEST_METHOD)
    void change_password_policy_should_fail_when_no_letter_or_length_invalid() throws Exception {
        String changeBody1 = "{\n" +
                "  \"accountNo\": \"239990517\",\n" +
                "  \"currentPassword\": \"990517\",\n" +
                "  \"newPassword\": \"123456\",\n" +
                "  \"verifyCode\": \"990517\"\n" +
                "}";
        mockMvc.perform(post("/api/auth/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(changeBody1))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));

        String changeBody2 = "{\n" +
                "  \"accountNo\": \"239990517\",\n" +
                "  \"currentPassword\": \"990517\",\n" +
                "  \"newPassword\": \"a123\",\n" +
                "  \"verifyCode\": \"990517\"\n" +
                "}";
        mockMvc.perform(post("/api/auth/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(changeBody2))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
    }

    // 用例7：管理员重置指定老师密码成功
    // 业务规则：
    // - 需管理员会话且会话里有 accountNo
    // - 请求体需携带 adminVerifyCode（管理员账号后六位）
    // - 新密码仍需满足密码策略
    // 校验点：
    // - /admin/reset-password 成功 HTTP 200 且 $.code=0
    // - 目标用户用新密码 /login 成功，且 teacher/admin=true
    @Test
    @Sql(scripts = "/testdata/init_teacher_T20250001.sql", executionPhase = ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "/testdata/cleanup_teacher_T20250001.sql", executionPhase = ExecutionPhase.AFTER_TEST_METHOD)
    void admin_reset_password_teacher_should_login_with_new_password() throws Exception {
        MockHttpSession adminSession = new MockHttpSession();
        adminSession.setAttribute("isAdmin", true);
        adminSession.setAttribute("accountNo", "T20250001");

        String resetBody = "{\n" +
                "  \"targetAccountNo\": \"T20250001\",\n" +
                "  \"newPassword\": \"Admin12\",\n" +
                "  \"adminVerifyCode\": \"250001\"\n" +
                "}";
        mockMvc.perform(post("/api/auth/admin/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(resetBody)
                        .session(adminSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));

        String loginBody = "{\n" +
                "  \"accountNo\": \"T20250001\",\n" +
                "  \"password\": \"Admin12\"\n" +
                "}";
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.role").value("teacher"))
                .andExpect(jsonPath("$.data.admin").value(true));
    }

    // 用例8：管理员重置无权限（未携带管理员会话）
    // 校验点：
    // - 传入的请求体参数完整（含 adminVerifyCode），绕过参数校验
    // - 触发 @AdminOnly 切面，返回 HTTP 403，$.code=403
    @Test
    void admin_reset_password_should_forbid_without_admin_session() throws Exception {
        String resetBody = "{\n" +
                "  \"targetAccountNo\": \"T20250001\",\n" +
                "  \"newPassword\": \"Admin12\",\n" +
                "  \"adminVerifyCode\": \"250001\"\n" +
                "}";
        mockMvc.perform(post("/api/auth/admin/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(resetBody))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403));
    }
}
