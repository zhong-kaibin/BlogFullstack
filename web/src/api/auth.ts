import request from '@/utils/request'

// ------------------- Types -------------------
export interface LoginParams {
  username: string
  password: string
  // captcha?: string  // 暂不需要验证码
}

export interface UserInfo {
  id: number | string
  username: string
  nickname: string
  avatar: string
  email: string
  roles: string[]
  is_active: boolean
  is_superuser: boolean
}

export interface LoginResult {
  token: string
  expires: number
}

// ------------------- API -------------------

/** 登录 */
export function login(data: LoginParams) {
  return request<LoginResult>({
    url: '/v1/auth/login',
    method: 'post',
    data,
  })
}

/** 登出 */
export function logout() {
  return request({
    url: '/v1/auth/logout',
    method: 'post',
  })
}

/** 获取当前用户信息 */
export function getUserInfo() {
  return request<UserInfo>({
    url: '/v1/auth/userinfo',
    method: 'get',
  })
}
