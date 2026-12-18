<template>
  <div class="error-container">
    <div class="error-content">
      <h1 class="error-code">404</h1>
      <p class="error-msg">抱歉，您访问的页面不存在</p>
      <el-button type="primary" @click="router.push('/')">返回首页</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
const router = useRouter()
</script>

<style scoped lang="scss">
.error-container {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  text-align: center;

  .error-code {
    font-size: 120px;
    font-weight: 800;
    color: #dcdfe6;
    margin: 0;
    line-height: 1;
  }

  .error-msg {
    font-size: 16px;
    color: #909399;
    margin: 16px 0 32px;
  }
}
</style>
