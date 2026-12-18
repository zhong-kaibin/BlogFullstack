<template>
  <div class="login-container">
    <!-- 背景装饰 -->
    <div class="login-bg">
      <div class="circle circle-1"></div>
      <div class="circle circle-2"></div>
      <div class="circle circle-3"></div>
    </div>

    <!-- 登录卡片 -->
    <el-card class="login-card" shadow="always">
      <!-- Logo & 标题 -->
      <div class="login-header">
        <div class="logo">
          <el-icon size="36" color="#409eff"><Monitor /></el-icon>
        </div>
        <h1 class="title">后台管理系统</h1>
        <p class="subtitle">Admin Management System</p>
      </div>

      <!-- 登录表单 -->
      <el-form
        ref="loginFormRef"
        :model="loginForm"
        :rules="loginRules"
        class="login-form"
        size="large"
        @keyup.enter="handleLogin"
      >
        <el-form-item prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入用户名"
            clearable
            :prefix-icon="User"
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            show-password
            clearable
            :prefix-icon="Lock"
          />
        </el-form-item>

        <div class="login-options">
          <el-checkbox v-model="rememberMe">记住我</el-checkbox>
          <el-link type="primary" :underline="false">忘记密码？</el-link>
        </div>

        <el-form-item>
          <el-button
            type="primary"
            class="login-btn"
            :loading="loading"
            @click="handleLogin"
          >
            {{ loading ? '登录中...' : '登 录' }}
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 底部提示 -->
      <div class="login-footer">
        <span>测试账号：admin / Admin@123</span>
      </div>
    </el-card>

    <!-- 版权信息 -->
    <div class="copyright">
      Copyright © {{ new Date().getFullYear() }} Admin System. All Rights Reserved.
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { User, Lock, Monitor } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loginFormRef = ref<FormInstance>()
const loading = ref(false)
const rememberMe = ref(false)

const loginForm = reactive({
  username: 'admin',
  password: 'Admin@123',
})

const loginRules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度在 2 到 20 个字符', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 30, message: '密码长度在 6 到 30 个字符', trigger: 'blur' },
  ],
}

async function handleLogin() {
  if (!loginFormRef.value) return
  await loginFormRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      await userStore.loginAction({
        username: loginForm.username,
        password: loginForm.password,
      })
      ElMessage.success('登录成功，欢迎回来！')
      const redirect = (route.query.redirect as string) || '/'
      router.push(redirect)
    } catch (err: any) {
      ElMessage.error(err?.message || '登录失败，请检查用户名或密码')
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped lang="scss">
.login-container {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #1a237e 0%, #283593 40%, #1565c0 100%);
  overflow: hidden;
}

// 背景装饰圆
.login-bg {
  position: absolute;
  inset: 0;
  pointer-events: none;

  .circle {
    position: absolute;
    border-radius: 50%;
    background: rgba(255, 255, 255, 0.05);
  }
  .circle-1 { width: 400px; height: 400px; top: -100px; left: -100px; }
  .circle-2 { width: 300px; height: 300px; bottom: -80px; right: -80px; }
  .circle-3 { width: 200px; height: 200px; top: 50%; left: 60%; }
}

// 登录卡片
.login-card {
  position: relative;
  z-index: 1;
  width: 420px;
  border-radius: 16px;
  border: none;

  :deep(.el-card__body) {
    padding: 40px 48px;
  }
}

// 头部
.login-header {
  text-align: center;
  margin-bottom: 32px;

  .logo {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    width: 64px;
    height: 64px;
    background: #ecf5ff;
    border-radius: 16px;
    margin-bottom: 16px;
  }

  .title {
    font-size: 22px;
    font-weight: 700;
    color: #303133;
    margin: 0 0 6px;
  }

  .subtitle {
    font-size: 13px;
    color: #909399;
    margin: 0;
  }
}

// 表单
.login-form {
  .el-form-item { margin-bottom: 22px; }

  .el-input { border-radius: 8px; }
}

// 记住我 / 忘记密码
.login-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: -8px;
  margin-bottom: 16px;
}

// 登录按钮
.login-btn {
  width: 100%;
  height: 44px;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 4px;
}

// 底部提示
.login-footer {
  margin-top: 16px;
  text-align: center;
  font-size: 12px;
  color: #c0c4cc;
}

// 版权
.copyright {
  position: absolute;
  bottom: 24px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
}
</style>
