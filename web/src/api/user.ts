import request from '@/utils/request'

// ------------------- Types -------------------

export interface UserListItem {
  id: number
  username: string
  nickname: string
  email: string
  avatar: string
  roles: string[]
  is_active: boolean
  is_superuser: boolean
  created_at: string
}

export interface UserPageResult {
  total: number
  page: number
  page_size: number
  items: UserListItem[]
}

export interface UserListQuery {
  page?: number
  page_size?: number
  username?: string
  nickname?: string
  is_active?: boolean | ''
}

export interface UserCreateParams {
  username: string
  password: string
  nickname?: string
  email?: string
  roles?: string
  is_active?: boolean
  is_superuser?: boolean
  remark?: string
}

export interface UserUpdateParams {
  nickname?: string
  email?: string
  roles?: string
  is_active?: boolean
  remark?: string
  password?: string
}

// ------------------- API -------------------

/** 获取用户列表（真分页） */
export function getUserList(params: UserListQuery) {
  return request<UserPageResult>({
    url: '/v1/users/',
    method: 'get',
    params,
  })
}

/** 获取用户详情 */
export function getUserById(id: number) {
  return request<UserListItem>({
    url: `/v1/users/${id}`,
    method: 'get',
  })
}

/** 创建用户 */
export function createUser(data: UserCreateParams) {
  return request<{ id: number }>({
    url: '/v1/users/',
    method: 'post',
    data,
  })
}

/** 更新用户 */
export function updateUser(id: number, data: UserUpdateParams) {
  return request<{ id: number }>({
    url: `/v1/users/${id}`,
    method: 'put',
    data,
  })
}

/** 删除用户 */
export function deleteUser(id: number) {
  return request({
    url: `/v1/users/${id}`,
    method: 'delete',
  })
}
