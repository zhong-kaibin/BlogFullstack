<template>
  <div class="dashboard-container">
    <!-- 欢迎横幅 -->
    <el-card class="welcome-card" shadow="never">
      <div class="welcome-content">
        <div class="welcome-text">
          <h2>你好，{{ userStore.username || '管理员' }} 👋</h2>
          <p>欢迎回到后台管理系统，今天是 {{ today }}</p>
        </div>
        <el-icon size="80" color="#e8f4ff" class="welcome-icon"><HomeFilled /></el-icon>
      </div>
    </el-card>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col v-for="stat in stats" :key="stat.label" :xs="24" :sm="12" :lg="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-info">
              <p class="stat-label">{{ stat.label }}</p>
              <h3 class="stat-value">{{ stat.value }}</h3>
              <span class="stat-change" :class="stat.rise ? 'rise' : 'fall'">
                {{ stat.rise ? '↑' : '↓' }} {{ stat.change }}
              </span>
            </div>
            <div class="stat-icon" :style="{ background: stat.color + '20', color: stat.color }">
              <el-icon size="28"><component :is="stat.icon" /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 快捷入口 -->
    <el-card class="quick-card" shadow="never" header="快捷操作">
      <el-row :gutter="12">
        <el-col v-for="item in quickActions" :key="item.label" :xs="12" :sm="8" :md="4">
          <div class="quick-item" @click="item.action?.()">
            <el-icon size="24" :color="item.color"><component :is="item.icon" /></el-icon>
            <span>{{ item.label }}</span>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import {
  HomeFilled, User, Setting, TrendCharts,
  DataAnalysis, ShoppingCart, Money, Bell,
} from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const today = computed(() =>
  new Date().toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' }),
)

const stats = [
  { label: '今日访问量', value: '12,580', change: '12.5%', rise: true,  icon: TrendCharts,   color: '#409eff' },
  { label: '注册用户数', value: '8,246',  change: '3.2%',  rise: true,  icon: User,          color: '#67c23a' },
  { label: '今日订单数', value: '1,024',  change: '5.1%',  rise: false, icon: ShoppingCart,  color: '#e6a23c' },
  { label: '今日收入',   value: '¥52,368', change: '8.7%', rise: true,  icon: Money,         color: '#f56c6c' },
]

const quickActions = [
  { label: '用户管理', icon: User,         color: '#409eff', action: () => {} },
  { label: '系统设置', icon: Setting,      color: '#67c23a', action: () => {} },
  { label: '数据报表', icon: DataAnalysis, color: '#e6a23c', action: () => {} },
  { label: '消息通知', icon: Bell,         color: '#f56c6c', action: () => {} },
]
</script>

<style scoped lang="scss">
.dashboard-container {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

// 欢迎横幅
.welcome-card {
  background: linear-gradient(135deg, #409eff 0%, #1677ff 100%);
  border: none;

  :deep(.el-card__body) { padding: 24px 32px; }

  .welcome-content {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .welcome-text {
    h2 { font-size: 22px; font-weight: 700; color: #fff; margin: 0 0 8px; }
    p  { font-size: 14px; color: rgba(255,255,255,0.85); margin: 0; }
  }

  .welcome-icon { opacity: 0.3; }
}

// 统计卡片
.stat-row { margin-top: 0; }

.stat-card {
  :deep(.el-card__body) { padding: 20px; }
}

.stat-content {
  display: flex;
  align-items: center;
  justify-content: space-between;

  .stat-label  { font-size: 13px; color: #909399; margin: 0 0 8px; }
  .stat-value  { font-size: 26px; font-weight: 700; color: #303133; margin: 0 0 8px; }
  .stat-change { font-size: 12px; }
  .rise  { color: #67c23a; }
  .fall  { color: #f56c6c; }

  .stat-icon {
    width: 56px; height: 56px;
    border-radius: 12px;
    display: flex; align-items: center; justify-content: center;
    flex-shrink: 0;
  }
}

// 快捷入口
.quick-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 20px 8px;
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.2s;
  font-size: 13px;
  color: #606266;

  &:hover { background: #f5f7fa; }
}
</style>
