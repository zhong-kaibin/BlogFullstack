import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login, logout, getUserInfo } from '@/api/auth'
import type { LoginParams, UserInfo } from '@/api/auth'
import router from '@/router'

export const useUserStore = defineStore(
  'user',
  () => {
    // State
    const token = ref<string>('')
    const userInfo = ref<UserInfo | null>(null)

    // Getters
    const isLoggedIn = computed(() => !!token.value)
    const username = computed(() => userInfo.value?.username || '')
    const avatar = computed(() => userInfo.value?.avatar || '')
    const roles = computed(() => userInfo.value?.roles || [])

    // Actions
    async function loginAction(loginData: LoginParams) {
      const res = await login(loginData)
      token.value = res.token
      return res
    }

    async function getUserInfoAction() {
      // request 拦截器已解包 data，res 即 UserInfo
      const res = await getUserInfo()
      userInfo.value = res
      return res
    }

    async function logoutAction() {
      try {
        await logout()
      } catch {
        // ignore logout error
      } finally {
        token.value = ''
        userInfo.value = null
        router.push('/login')
      }
    }

    function resetState() {
      token.value = ''
      userInfo.value = null
    }

    return {
      token,
      userInfo,
      isLoggedIn,
      username,
      avatar,
      roles,
      loginAction,
      getUserInfoAction,
      logoutAction,
      resetState,
    }
  },
  {
    persist: {
      key: 'admin-user',
      storage: localStorage,
      pick: ['token'],
    },
  },
)
