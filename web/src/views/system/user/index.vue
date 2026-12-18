<template>
  <div class="user-container">
    <!-- 搜索栏 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="queryForm" inline>
        <el-form-item label="账号">
          <el-input
            v-model="queryForm.username"
            placeholder="请输入账号"
            clearable
            style="width: 180px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input
            v-model="queryForm.nickname"
            placeholder="请输入昵称"
            clearable
            style="width: 180px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryForm.is_active" placeholder="全部" clearable style="width: 120px">
            <el-option label="启用" :value="true" />
            <el-option label="禁用" :value="false" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格区域 -->
    <el-card shadow="never" class="table-card">
      <!-- 工具栏 -->
      <div class="toolbar">
        <el-button type="primary" :icon="Plus" @click="handleAdd">新增用户</el-button>
      </div>

      <!-- 表格 -->
      <el-table
        v-loading="loading"
        :data="tableData"
        border
        stripe
        highlight-current-row
        style="width: 100%"
      >
        <el-table-column type="index" label="#" width="55" align="center" />
        <el-table-column prop="username" label="账号" min-width="120" show-overflow-tooltip />
        <el-table-column prop="nickname" label="昵称" min-width="120" show-overflow-tooltip />
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
        <el-table-column label="角色" min-width="130">
          <template #default="{ row }">
            <el-tag
              v-for="role in row.roles"
              :key="role"
              :type="role === 'admin' ? 'danger' : 'primary'"
              size="small"
              style="margin-right: 4px"
            >{{ role }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.is_active ? 'success' : 'danger'" size="small">
              {{ row.is_active ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="超管" width="80" align="center">
          <template #default="{ row }">
            <el-icon v-if="row.is_superuser" color="#f56c6c"><CircleCheckFilled /></el-icon>
            <el-icon v-else color="#c0c4cc"><CircleCloseFilled /></el-icon>
          </template>
        </el-table-column>
        <el-table-column prop="created_at" label="创建时间" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">{{ formatDate(row.created_at) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="160" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" :icon="Edit" @click="handleEdit(row)">编辑</el-button>
            <el-button
              type="danger"
              link
              size="small"
              :icon="Delete"
              :disabled="row.is_superuser"
              @click="handleDelete(row)"
            >删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="queryForm.page"
          v-model:page-size="queryForm.page_size"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <UserFormDialog
      v-model:visible="dialogVisible"
      :mode="dialogMode"
      :row-data="currentRow"
      @success="onDialogSuccess"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete, CircleCheckFilled, CircleCloseFilled } from '@element-plus/icons-vue'
import { getUserList, deleteUser, type UserListItem, type UserListQuery } from '@/api/user'
import UserFormDialog from './UserFormDialog.vue'

// ---- 查询表单 ----
const queryForm = reactive<UserListQuery & { page: number; page_size: number }>({
  page: 1,
  page_size: 10,
  username: '',
  nickname: '',
  is_active: '',
})

// ---- 表格数据 ----
const loading = ref(false)
const tableData = ref<UserListItem[]>([])
const total = ref(0)

async function fetchList() {
  loading.value = true
  try {
    const params: UserListQuery = { page: queryForm.page, page_size: queryForm.page_size }
    if (queryForm.username) params.username = queryForm.username
    if (queryForm.nickname) params.nickname = queryForm.nickname
    if (queryForm.is_active !== '') params.is_active = queryForm.is_active as boolean
    const res = await getUserList(params)
    tableData.value = res.items
    total.value = res.total
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  queryForm.page = 1
  fetchList()
}

function handleReset() {
  queryForm.username = ''
  queryForm.nickname = ''
  queryForm.is_active = ''
  queryForm.page = 1
  fetchList()
}

function handleSizeChange() {
  queryForm.page = 1
  fetchList()
}

function handleCurrentChange() {
  fetchList()
}

// ---- 日期格式化 ----
function formatDate(val: string) {
  if (!val) return '-'
  return val.replace('T', ' ').substring(0, 19)
}

// ---- 弹窗控制 ----
const dialogVisible = ref(false)
const dialogMode = ref<'add' | 'edit'>('add')
const currentRow = ref<UserListItem | null>(null)

function handleAdd() {
  dialogMode.value = 'add'
  currentRow.value = null
  dialogVisible.value = true
}

function handleEdit(row: UserListItem) {
  dialogMode.value = 'edit'
  currentRow.value = { ...row }
  dialogVisible.value = true
}

function onDialogSuccess() {
  fetchList()
}

// ---- 删除 ----
async function handleDelete(row: UserListItem) {
  await ElMessageBox.confirm(`确定要删除用户「${row.username}」吗？`, '删除确认', {
    confirmButtonText: '确定删除',
    cancelButtonText: '取消',
    type: 'warning',
  })
  await deleteUser(row.id)
  ElMessage.success('删除成功')
  // 如果当前页只剩1条且不是第一页，回到上一页
  if (tableData.value.length === 1 && queryForm.page > 1) {
    queryForm.page--
  }
  fetchList()
}

onMounted(fetchList)
</script>

<style scoped lang="scss">
.user-container {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.search-card {
  :deep(.el-card__body) { padding: 18px 20px 4px; }
}

.table-card {
  :deep(.el-card__body) { padding: 16px 20px; }
}

.toolbar {
  margin-bottom: 12px;
}

.pagination-wrap {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
