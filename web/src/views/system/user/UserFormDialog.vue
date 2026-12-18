<template>
  <el-dialog
    :model-value="props.visible"
    @update:model-value="emit('update:visible', $event)"
    :title="mode === 'add' ? '新增用户' : '编辑用户'"
    width="520px"
    :close-on-click-modal="false"
    destroy-on-close
    @close="handleClose"
  >
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="80px"
    >
      <el-form-item label="账号" prop="username">
        <el-input
          v-model="form.username"
          :disabled="mode === 'edit'"
          placeholder="请输入账号（登录用）"
          maxlength="50"
          show-word-limit
        />
      </el-form-item>
      <el-form-item label="昵称" prop="nickname">
        <el-input v-model="form.nickname" placeholder="请输入昵称（展示用）" maxlength="50" />
      </el-form-item>
      <el-form-item label="邮箱" prop="email">
        <el-input v-model="form.email" placeholder="请输入邮箱" maxlength="100" />
      </el-form-item>
      <el-form-item label="角色" prop="roles">
        <el-select v-model="form.roles" placeholder="请选择角色" style="width: 100%">
          <el-option label="普通用户 (user)" value="user" />
          <el-option label="管理员 (admin)" value="admin" />
        </el-select>
      </el-form-item>
      <el-form-item :label="mode === 'add' ? '密码' : '新密码'" prop="password">
        <el-input
          v-model="form.password"
          type="password"
          show-password
          :placeholder="mode === 'add' ? '请输入密码' : '不填写则不修改密码'"
          autocomplete="new-password"
        />
      </el-form-item>
      <el-form-item label="状态">
        <el-switch
          v-model="form.is_active"
          active-text="启用"
          inactive-text="禁用"
        />
      </el-form-item>
      <el-form-item label="备注" prop="remark">
        <el-input
          v-model="form.remark"
          type="textarea"
          :rows="2"
          placeholder="请输入备注（选填）"
          maxlength="200"
          show-word-limit
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">
        {{ mode === 'add' ? '确认新增' : '保存修改' }}
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, watch } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import { ElMessage } from 'element-plus'
import { createUser, updateUser, type UserListItem } from '@/api/user'

// ---- Props & Emits ----
const props = defineProps<{
  visible: boolean
  mode: 'add' | 'edit'
  rowData: UserListItem | null
}>()

const emit = defineEmits<{
  (e: 'update:visible', val: boolean): void
  (e: 'success'): void
}>()

// ---- 表单 ----
const formRef = ref<FormInstance>()
const submitting = ref(false)

interface FormModel {
  username: string
  nickname: string
  email: string
  roles: string
  password: string
  is_active: boolean
  remark: string
}

const form = reactive<FormModel>({
  username: '',
  nickname: '',
  email: '',
  roles: 'user',
  password: '',
  is_active: true,
  remark: '',
})

const rules: FormRules = {
  username: [
    { required: true, message: '账号不能为空', trigger: 'blur' },
    { min: 3, max: 50, message: '账号长度 3-50 位', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]+$/, message: '账号只能包含字母、数字和下划线', trigger: 'blur' },
  ],
  password: [
    {
      validator: (_rule, value, callback) => {
        if (props.mode === 'add' && !value) {
          callback(new Error('新增时密码不能为空'))
        } else if (value && value.length < 6) {
          callback(new Error('密码长度不能少于 6 位'))
        } else {
          callback()
        }
      },
      trigger: 'blur',
    },
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' },
  ],
}

// ---- 监听 rowData 回填表单 ----
watch(
  () => props.rowData,
  (row) => {
    if (row && props.mode === 'edit') {
      form.username = row.username
      form.nickname = row.nickname ?? ''
      form.email = row.email ?? ''
      form.roles = row.roles?.[0] ?? 'user'
      form.password = ''
      form.is_active = row.is_active
      form.remark = ''
    } else {
      resetForm()
    }
  },
  { immediate: true },
)

function resetForm() {
  form.username = ''
  form.nickname = ''
  form.email = ''
  form.roles = 'user'
  form.password = ''
  form.is_active = true
  form.remark = ''
}

// ---- 提交 ----
async function handleSubmit() {
  await formRef.value?.validate()
  submitting.value = true
  try {
    if (props.mode === 'add') {
      await createUser({
        username: form.username,
        password: form.password,
        nickname: form.nickname || form.username,
        email: form.email || undefined,
        roles: form.roles,
        is_active: form.is_active,
        remark: form.remark,
      })
      ElMessage.success('用户新增成功')
    } else {
      const updateData: Record<string, unknown> = {
        nickname: form.nickname,
        email: form.email || undefined,
        roles: form.roles,
        is_active: form.is_active,
        remark: form.remark,
      }
      if (form.password) updateData.password = form.password
      await updateUser(props.rowData!.id, updateData)
      ElMessage.success('用户更新成功')
    }
    emit('success')
    handleClose()
  } finally {
    submitting.value = false
  }
}

function handleClose() {
  formRef.value?.clearValidate()
  resetForm()
  emit('update:visible', false)
}
</script>
