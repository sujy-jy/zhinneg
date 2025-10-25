<template>
  <div class="register-container">
    <el-card class="register-card">
      <div slot="header">
        <h2>用户注册</h2>
      </div>
      <el-form :model="registerForm" :rules="registerRules" ref="registerForm" class="register-form">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="registerForm.username" placeholder="请输入用户名"></el-input>
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="registerForm.password" type="password" placeholder="请输入密码"></el-input>
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="registerForm.confirmPassword" type="password" placeholder="请再次输入密码"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleRegister" :loading="loading">注册</el-button>
          <el-button @click="goToLogin">返回登录</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { userAPI } from '@/api/garbage'

export default {
  name: 'Register',
  data() {
    // 确认密码验证规则
    const validateConfirmPassword = (rule, value, callback) => {
      if (value !== this.registerForm.password) {
        callback(new Error('两次输入的密码不一致'))
      } else {
        callback()
      }
    }
    
    return {
      registerForm: {
        username: '',
        password: '',
        confirmPassword: ''
      },
      registerRules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
        ],
        confirmPassword: [
          { required: true, message: '请再次输入密码', trigger: 'blur' },
          { validator: validateConfirmPassword, trigger: 'blur' }
        ]
      },
      loading: false
    }
  },
  methods: {
    handleRegister() {
      this.$refs.registerForm.validate(async (valid) => {
        if (valid) {
          this.loading = true
          try {
            const response = await userAPI.register(this.registerForm)
            if (response.data.success) {
              this.$message.success('注册成功')
              // 注册成功后自动登录
              localStorage.setItem('isLoggedIn', 'true')
              localStorage.setItem('username', this.registerForm.username)
              // 跳转到主页
              this.$router.push('/home')
            } else {
              this.$message.error(response.data.errorMsg || '注册失败')
            }
          } catch (error) {
            this.$message.error('注册失败: ' + (error.response?.data?.errorMsg || error.message))
          } finally {
            this.loading = false
          }
        }
      })
    },
    goToLogin() {
      this.$router.push('/login')
    }
  }
}
</script>

<style scoped>
.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
}

.register-card {
  width: 400px;
  border-radius: 12px;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
}

.register-card :deep(.el-card__header) {
  text-align: center;
  border-bottom: 1px solid #ebeef5;
}

.register-form {
  padding: 20px;
}

.register-form .el-form-item:last-child {
  text-align: center;
  margin-top: 30px;
}

.register-form .el-button {
  width: 100px;
  margin: 0 10px;
}
</style>