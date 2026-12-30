<template>
  <div class="login-page">
    <div class="login-box">
      <div class="login-intro">
        <h1>校园图书借阅管理系统</h1>
        <p>图书管理 · 读者管理 · 借还书 · 借阅记录统计</p>
        <p class="tips">软件工程项目实训作品 · Spring Boot 3 + Vue 3</p>
      </div>

      <el-card class="login-card" shadow="always">
        <h2>管理员登录</h2>
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @keyup.enter="handleLogin">
          <el-form-item label="账号" prop="username">
            <el-input v-model="form.username" placeholder="请输入账号" :prefix-icon="User" clearable />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>
          <el-button type="primary" class="login-btn" :loading="loading" @click="handleLogin">
            登 录
          </el-button>
        </el-form>
        <div class="account-tip">管理员：admin / 123456　普通用户：reader / 123456</div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { login } from '../api'

const router = useRouter()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: 'admin',
  password: '123456'
})

const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const res = await login(form)
      localStorage.setItem('token', res.data.token)
      localStorage.setItem('realName', res.data.realName)
      localStorage.setItem('role', res.data.role || 'ADMIN')
      ElMessage.success('登录成功')
      router.push('/dashboard')
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.login-page {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 55%, #4b79c8 100%);
}

.login-box {
  display: flex;
  align-items: center;
  gap: 60px;
  padding: 40px;
}

.login-intro {
  color: #fff;
  max-width: 420px;
}

.login-intro h1 {
  font-size: 34px;
  margin: 0 0 16px 0;
  letter-spacing: 2px;
}

.login-intro p {
  font-size: 15px;
  opacity: 0.9;
  margin: 8px 0;
}

.login-intro .tips {
  font-size: 13px;
  opacity: 0.7;
  margin-top: 24px;
}

.login-card {
  width: 360px;
  border-radius: 12px;
  padding: 8px 6px;
}

.login-card h2 {
  margin: 0 0 20px 0;
  font-size: 20px;
  text-align: center;
  color: #1e3c72;
}

.login-btn {
  width: 100%;
  margin-top: 6px;
  letter-spacing: 4px;
}

.account-tip {
  margin-top: 16px;
  font-size: 12px;
  color: #909399;
  text-align: center;
}
</style>
