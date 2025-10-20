package com.job.job_project.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.job.job_project.user.entity.Student;
import com.job.job_project.user.entity.UserAccount;
import com.job.job_project.user.mapper.StudentMapper;
import com.job.job_project.user.mapper.UserAccountMapper;
import com.job.job_project.user.service.AuthService;
import com.job.job_project.user.util.PasswordHasher;
import com.job.job_project.common.exception.BizException;
import com.job.job_project.common.exception.ErrorCode;
import com.job.job_project.user.dto.LoginResp;
import com.job.job_project.user.entity.Teacher;
import com.job.job_project.user.mapper.TeacherMapper;
import com.job.job_project.user.dto.ChangePasswordRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserAccountMapper userAccountMapper;
    private final TeacherMapper teacherMapper;
    private final StudentMapper studentMapper;

    @Override
    public LoginResp login(String accountNo, String role, String password) {
        if (!StringUtils.hasText(accountNo) || !StringUtils.hasText(role) || !StringUtils.hasText(password)) {
            // 允许 role 为空，其他两项必填
            if (!StringUtils.hasText(accountNo) || !StringUtils.hasText(password)) {
                throw BizException.of(ErrorCode.INVALID_PARAM, "参数不能为空");
            }
        }
        UserAccount ua;
        if (!StringUtils.hasText(role)) {
            List<UserAccount> list = userAccountMapper.findByAccount(accountNo);
            if (list == null || list.isEmpty()) {
                throw BizException.of(ErrorCode.NOT_FOUND, "账号不存在");
            }
            if (list.size() > 1) {
                throw BizException.of(ErrorCode.INVALID_PARAM, "该账号存在多个角色，请指定 role");
            }
            ua = list.get(0);
            role = ua.getRole();
        } else {
            ua = userAccountMapper.findByAccountAndRole(accountNo, role);
        }
        if (ua == null) {
            throw BizException.of(ErrorCode.NOT_FOUND, "账号不存在或角色不匹配");
        }
        if (ua.getStatus() != null && ua.getStatus() == 0) {
            throw BizException.of(ErrorCode.FORBIDDEN, "账号已禁用");
        }
        if (ua.getLockedUntil() != null && ua.getLockedUntil().isAfter(LocalDateTime.now())) {
            throw BizException.of(ErrorCode.LOCKED, "账号已锁定，请稍后重试");
        }

        // 验证密码
        boolean ok = verifyPassword(password, ua);

        if (!ok) {
            int fails = ua.getFailedAttempts() == null ? 0 : ua.getFailedAttempts();
            ua.setFailedAttempts(fails + 1);
            if (ua.getFailedAttempts() >= 5) {
                ua.setLockedUntil(LocalDateTime.now().plusMinutes(15));
            }
            userAccountMapper.updateById(ua);
            throw BizException.of(ErrorCode.UNAUTHORIZED, "用户名或密码错误");
        }

        ua.setFailedAttempts(0);
        ua.setLockedUntil(null);
        ua.setLastLoginAt(LocalDateTime.now());
        userAccountMapper.updateById(ua);

        boolean isAdmin = false;
        if ("teacher".equalsIgnoreCase(role)) {
            Teacher t = teacherMapper.findByUserId(ua.getId());
            isAdmin = (t != null && t.getIsSuperAdmin() != null && t.getIsSuperAdmin() == 1);
        }
        List<String> permissions = isAdmin
                ? Arrays.asList("student:list", "student:manage", "teacher:manage", "dashboard:view")
                : Arrays.asList("student:self", "dashboard:view");

        LoginResp resp = new LoginResp();
        resp.setUserId(ua.getId());
        resp.setAccountNo(ua.getAccountNo());
        resp.setRole(ua.getRole());
        resp.setAdmin(isAdmin);
        resp.setPermissions(permissions);
        resp.setNeedChangePassword(ua.getIsInitialPassword() != null && ua.getIsInitialPassword() == 1);
        return resp;
    }

    @Override
    public void changePassword(ChangePasswordRequest req) {
        if (req == null || !StringUtils.hasText(req.getAccountNo()) || !StringUtils.hasText(req.getCurrentPassword()) || !StringUtils.hasText(req.getNewPassword())) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "参数不能为空");
        }
        // 校验新密码规则：6-12 且必须包含字母
        validatePasswordPolicy(req.getNewPassword());

        // 定位用户（role 可选）
        UserAccount ua = locateUser(req.getAccountNo(), req.getRole());
        // 校验账号后六位
        String acc = ua.getAccountNo();
        String last6 = acc != null && acc.length() >= 6 ? acc.substring(acc.length() - 6) : acc;
        if (!StringUtils.hasText(req.getVerifyCode()) || !last6.equals(req.getVerifyCode())) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "账号校验码错误");
        }
        // 校验当前密码（根据算法动态选择验证方式）
        boolean passwordMatches = verifyPassword(req.getCurrentPassword(), ua);
        if (!passwordMatches) {
            throw BizException.of(ErrorCode.UNAUTHORIZED, "当前密码不正确");
        }
        // 生成新盐并计算新哈希
        byte[] newSalt = PasswordHasher.generateSalt(16);
        String newHash = PasswordHasher.sha256WithSaltHex(req.getNewPassword(), newSalt);
        ua.setPasswordSalt(newSalt);
        ua.setPasswordHash(newHash);
        ua.setPasswordAlgo("sha256_salt");
        ua.setIsInitialPassword(0);
        ua.setPasswordUpdatedAt(LocalDateTime.now());
        ua.setUpdatedAt(LocalDateTime.now());
        userAccountMapper.updateById(ua);
    }

    @Override
    public void adminResetPassword(String targetAccountNo, String targetRole, String newPassword) {
        if (!StringUtils.hasText(targetAccountNo) || !StringUtils.hasText(newPassword)) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "参数不能为空");
        }
        validatePasswordPolicy(newPassword);
        UserAccount ua = locateUser(targetAccountNo, targetRole);
        byte[] newSalt = PasswordHasher.generateSalt(16);
        String newHash = PasswordHasher.sha256WithSaltHex(newPassword, newSalt);
        ua.setPasswordSalt(newSalt);
        ua.setPasswordHash(newHash);
        ua.setPasswordAlgo("sha256_salt");
        ua.setIsInitialPassword(0);
        ua.setPasswordUpdatedAt(LocalDateTime.now());
        ua.setUpdatedAt(LocalDateTime.now());
        userAccountMapper.updateById(ua);
    }

    private static final Pattern HAS_LETTER = Pattern.compile(".*[A-Za-z].*");
    private void validatePasswordPolicy(String pwd) {
        if (pwd.length() < 6 || pwd.length() > 12) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "新密码长度需在6-12位");
        }
        if (!HAS_LETTER.matcher(pwd).matches()) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "新密码需包含字母");
        }
    }

    private UserAccount locateUser(String accountNo, String role) {
        if (StringUtils.hasText(role)) {
            UserAccount ua = userAccountMapper.findByAccountAndRole(accountNo, role);
            if (ua == null) throw BizException.of(ErrorCode.NOT_FOUND, "账号不存在或角色不匹配");
            return ua;
        }
        List<UserAccount> list = userAccountMapper.findByAccount(accountNo);
        if (list == null || list.isEmpty()) throw BizException.of(ErrorCode.NOT_FOUND, "账号不存在");
        if (list.size() > 1) throw BizException.of(ErrorCode.INVALID_PARAM, "该账号存在多个角色，请指定 role");
        return list.get(0);
    }

    /**
     * 验证密码是否匹配（根据密码算法动态选择验证方式）
     * @param plainPassword 明文密码
     * @param ua 用户账号信息
     * @return true=密码匹配，false=密码不匹配
     */
    private boolean verifyPassword(String plainPassword, UserAccount ua) {
        String algo = ua.getPasswordAlgo();
        if ("sha256_salt".equalsIgnoreCase(algo)) {
            // 带盐的SHA256
            String calc = PasswordHasher.sha256WithSaltHex(plainPassword, ua.getPasswordSalt());
            return calc.equalsIgnoreCase(ua.getPasswordHash());
        } else if ("sha256_nosalt".equalsIgnoreCase(algo)) {
            // 无盐的SHA256
            String calc = PasswordHasher.sha256Hex(plainPassword);
            return calc.equalsIgnoreCase(ua.getPasswordHash());
        } else {
            // 其他算法：明文比较（仅用于调试）
            return plainPassword.equals(ua.getPasswordHash());
        }
    }

    /**
     * 忘记密码 - 验证学生信息
     */
    @Override
    public void verifyStudentInfo(String studentId, String name) {
        if (!StringUtils.hasText(studentId) || !StringUtils.hasText(name)) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "学号和姓名不能为空");
        }

        // 查询学生信息
        QueryWrapper<Student> wrapper = new QueryWrapper<>();
        wrapper.eq("student_no", studentId).eq("name", name);
        Student student = studentMapper.selectOne(wrapper);

        if (student == null) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "学号或姓名不匹配，请检查后重试");
        }
    }

    /**
     * 忘记密码 - 验证手机号
     */
    @Override
    public void verifyPhone(String studentId, String phone) {
        if (!StringUtils.hasText(studentId) || !StringUtils.hasText(phone)) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "学号和手机号不能为空");
        }

        // 验证手机号格式
        if (!phone.matches("^1[3-9]\\d{9}$")) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "手机号格式不正确");
        }

        // 查询学生信息
        QueryWrapper<Student> wrapper = new QueryWrapper<>();
        wrapper.eq("student_no", studentId).eq("mobile", phone);
        Student student = studentMapper.selectOne(wrapper);

        if (student == null) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "手机号与学号不匹配，请检查后重试");
        }
    }

    /**
     * 忘记密码 - 验证邮箱
     */
    @Override
    public void verifyEmail(String studentId, String email) {
        if (!StringUtils.hasText(studentId) || !StringUtils.hasText(email)) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "学号和邮箱不能为空");
        }

        // 验证邮箱格式
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "邮箱格式不正确");
        }

        // 查询学生信息
        QueryWrapper<Student> wrapper = new QueryWrapper<>();
        wrapper.eq("student_no", studentId).eq("email", email);
        Student student = studentMapper.selectOne(wrapper);

        if (student == null) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "邮箱与学号不匹配，请检查后重试");
        }
    }

    /**
     * 忘记密码 - 重置密码
     */
    @Override
    public void resetPasswordByForgot(String studentId, String newPassword) {
        if (!StringUtils.hasText(studentId) || !StringUtils.hasText(newPassword)) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "学号和新密码不能为空");
        }

        // 验证密码长度
        if (newPassword.length() < 6 || newPassword.length() > 20) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "密码长度必须在6-20位之间");
        }

        // 查询用户账号
        UserAccount ua = userAccountMapper.findByAccountAndRole(studentId, "student");
        if (ua == null) {
            throw BizException.of(ErrorCode.NOT_FOUND, "账号不存在");
        }

        // 更新密码
        String algo = ua.getPasswordAlgo();
        if ("sha256_salt".equalsIgnoreCase(algo)) {
            // 生成新的盐值（16字节）
            byte[] newSalt = PasswordHasher.generateSalt(16);
            String newHash = PasswordHasher.sha256WithSaltHex(newPassword, newSalt);
            ua.setPasswordSalt(newSalt);
            ua.setPasswordHash(newHash);
        } else if ("sha256_nosalt".equalsIgnoreCase(algo)) {
            // 无盐SHA256
            String hash = PasswordHasher.sha256Hex(newPassword);
            ua.setPasswordHash(hash);
        } else {
            // 明文存储（不推荐，仅用于测试）
            ua.setPasswordHash(newPassword);
        }

        ua.setUpdatedAt(LocalDateTime.now());
        userAccountMapper.updateById(ua);
    }
}
