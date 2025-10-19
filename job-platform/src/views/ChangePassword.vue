<template>
  <div class="cpw">
    <h2>修改密码</h2>
    <div class="form">
      <label>
        账号（学号）
        <input v-model.trim="form.accountNo" placeholder="请输入账号/学号" />
      </label>
      <label>
        角色（可选）
        <select v-model="form.role">
          <option value="">自动识别</option>
          <option value="student">学生</option>
          <option value="teacher">教师</option>
        </select>
      </label>
      <label>
        当前密码
        <input type="password" v-model.trim="form.currentPassword" placeholder="请输入当前密码" />
      </label>
      <label>
        新密码（6-12位，需含字母）
        <input type="password" v-model.trim="form.newPassword" placeholder="请输入新密码" />
      </label>
      <label>
        账号校验码（账号后六位）
        <input v-model.trim="form.verifyCode" placeholder="请输入账号后六位" />
      </label>
      <div class="actions">
        <button :disabled="loading" @click="submit">{{ loading ? '提交中...' : '提交' }}</button>
        <button @click="$router.back()">返回</button>
      </div>
    </div>
  </div>
</template>

<script>
import { changePassword } from "@/api/auth";
export default {
  name: "ChangePassword",
  data() {
    return {
      loading: false,
      form: {
        accountNo: "",
        role: "",
        currentPassword: "",
        newPassword: "",
        verifyCode: "",
      },
    };
  },
  methods: {
    async submit() {
      if (!this.form.accountNo) return alert("请输入账号");
      if (!this.form.currentPassword) return alert("请输入当前密码");
      if (!this.form.newPassword) return alert("请输入新密码");
      if (!this.form.verifyCode) return alert("请输入账号后六位");
      this.loading = true;
      try {
        const resp = await changePassword(this.form);
        if (resp?.data?.code === 0) {
          alert("密码修改成功，请使用新密码登录");
          this.$router.push("/login");
        } else {
          alert(resp?.data?.message || "修改失败");
        }
      } catch (e) {
        alert("网络异常或服务器未响应");
      } finally {
        this.loading = false;
      }
    },
  },
};
</script>

<style scoped>
.cpw {
  max-width: 480px;
  margin: 40px auto;
}
.form label {
  display: block;
  margin-bottom: 12px;
}
.form input, .form select {
  width: 100%;
  padding: 8px;
  margin-top: 6px;
  box-sizing: border-box;
}
.actions {
  margin-top: 16px;
}
.actions button {
  margin-right: 8px;
}
</style>
