<template>
  <div class="login-container">
    <el-card class="login-card">
      <div slot="header">
        <h2>用户登录</h2>
      </div>
      <el-form :model="loginForm" :rules="loginRules" ref="loginForm" class="login-form">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="loginForm.username" placeholder="请输入用户名"></el-input>
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="loginForm.password" type="password" placeholder="请输入密码"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleLogin" :loading="loading">登录</el-button>
          <el-button @click="goToRegister">注册</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { userAPI } from '@/api/garbage'

export default {
  name: 'Login',
  data() {
    return {
      loginForm: {
        username: '',
        password: ''
      },
      loginRules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' }
        ]
      },
      loading: false
    }
  },
  methods: {
    handleLogin() {
      this.$refs.loginForm.validate(async (valid) => {
        if (valid) {
          this.loading = true
          try {
            const response = await userAPI.login(this.loginForm)
            if (response.data.success) {
              this.$message.success('登录成功')
              // 保存登录状态
              localStorage.setItem('isLoggedIn', 'true')
              localStorage.setItem('username', this.loginForm.username)
              localStorage.setItem('userId', response.data.userId)
              // 跳转到主页
              this.$router.push('/home')
            } else {
              this.$message.error(response.data.errorMsg || '登录失败')
            }
          } catch (error) {
            this.$message.error('登录失败: ' + (error.response?.data?.errorMsg || error.message))
          } finally {
            this.loading = false
          }
        }
      })
    },
    goToRegister() {
      this.$router.push('/register')
    }
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
}

.login-card {
  width: 400px;
  border-radius: 12px;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
}

.login-card :deep(.el-card__header) {
  text-align: center;
  border-bottom: 1px solid #ebeef5;
}

.login-form {
  padding: 20px;
}

.login-form .el-form-item:last-child {
  text-align: center;
  margin-top: 30px;
}

.login-form .el-button {
  width: 100px;
  margin: 0 10px;
}
</style>