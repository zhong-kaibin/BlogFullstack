<template>
  <div class="sidebar-wrapper">
    <!-- Logo -->
    <div class="sidebar-logo">
      <el-icon size="24" color="#409eff"><Monitor /></el-icon>
      <span class="logo-text">Admin System</span>
    </div>

    <!-- 菜单 -->
    <el-scrollbar class="sidebar-scroll">
      <el-menu
        :default-active="activeMenu"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409eff"
        :collapse="isCollapse"
        :unique-opened="true"
        router
      >
        <template v-for="route in menuRoutes" :key="route.path">
          <!-- 有多个子菜单 OR 设置了 alwaysShow：展示折叠父菜单 -->
          <el-sub-menu
            v-if="route.meta?.alwaysShow || (route.children && route.children.length > 1)"
            :index="route.path"
          >
            <template #title>
              <el-icon v-if="route.meta?.icon">
                <component :is="route.meta.icon" />
              </el-icon>
              <span>{{ route.meta?.title }}</span>
            </template>
            <el-menu-item
              v-for="child in route.children"
              :key="child.path"
              :index="resolvePath(route.path, child.path)"
            >
              <el-icon v-if="child.meta?.icon">
                <component :is="child.meta.icon" />
              </el-icon>
              <template #title>{{ child.meta?.title }}</template>
            </el-menu-item>
          </el-sub-menu>

          <!-- 单层菜单（只有1个子项且未设置 alwaysShow）-->
          <el-menu-item
            v-else-if="route.children && route.children.length === 1"
            :index="resolvePath(route.path, route.children[0].path)"
          >
            <el-icon v-if="route.children[0].meta?.icon">
              <component :is="route.children[0].meta.icon" />
            </el-icon>
            <template #title>{{ route.children[0].meta?.title }}</template>
          </el-menu-item>
        </template>
      </el-menu>
    </el-scrollbar>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { Monitor } from '@element-plus/icons-vue'
import { constantRoutes } from '@/router'

const route = useRoute()

// 过滤出需要在菜单中展示的路由
const menuRoutes = computed(() =>
  constantRoutes.filter((r) => !r.meta?.hidden && r.children?.length),
)

// 当前激活菜单
const activeMenu = computed(() => route.path)

// 计算父子路径
const isCollapse = inject('isCollapse', ref(false))

function resolvePath(parentPath: string, childPath: string) {
  if (childPath.startsWith('/')) return childPath
  return `${parentPath}/${childPath}`.replace('//', '/')
}
</script>

<script lang="ts">
import { inject, ref } from 'vue'
</script>

<style scoped lang="scss">
.sidebar-wrapper {
  height: 100%;
  display: flex;
  flex-direction: column;
  background-color: $sidebar-bg;
  overflow: hidden;
}

.sidebar-logo {
  display: flex;
  align-items: center;
  gap: 10px;
  height: $header-height;
  padding: 0 20px;
  cursor: pointer;
  overflow: hidden;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);

  .logo-text {
    font-size: 16px;
    font-weight: 700;
    color: #fff;
    white-space: nowrap;
  }
}

.sidebar-scroll {
  flex: 1;

  .el-menu {
    border-right: none;
  }
}
</style>
