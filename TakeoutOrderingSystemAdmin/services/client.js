const BASE_URL = 'http://127.0.0.1:8083'
const MEDIA_URL = 'http://127.0.0.1:8081'
const LOGIN_PATH = '/auth/employee/login'
const REFRESH_WINDOW = 30 * 60 * 1000

export function imageUrl(path) {
  if (!path || /^https?:\/\//i.test(path)) return path
  return MEDIA_URL + '/uploads/' + path.replace(/^\/?(uploads\/)?/, '')
}

export function logout() {
  for (const key of ['token', 'expiration', 'userInfo']) uni.removeStorageSync(key)
  uni.reLaunch({ url: '/pages/login/login' })
}

// 管理端同时有 ResponseMessage、直接返回的对象、数字和空响应。
export async function request(path, method = 'GET', data) {
  const login = path === LOGIN_PATH
  const token = login ? null : uni.getStorageSync('token')
  if (!login && !token) {
    logout()
    throw new Error('请先登录')
  }
  const header = { 'Content-Type': typeof data === 'string' ? 'text/plain' : 'application/json' }
  if (token) header.Authorization = 'Bearer ' + token
  let response
  try {
    response = await uni.request({ url: BASE_URL + path, method, data, header, timeout: 15000 })
  } catch {
    throw new Error('网络异常，请稍后重试')
  }
  // 旧登录产生的响应不能改写或注销新会话。
  if (token && token !== uni.getStorageSync('token')) throw new Error('登录状态已变化，请刷新')
  const { statusCode, data: body } = response
  if (token && (statusCode === 401 || body?.code === 401)) {
    logout()
    throw new Error('登录已失效，请重新登录')
  }
  if (statusCode < 200 || statusCode >= 300 || (body?.code != null && body.code !== 200)) {
    throw new Error(body?.message || (statusCode === 403 ? '没有操作权限' : '请求失败，请重试'))
  }
  return body?.code === 200 ? body.data : body
}

function saveSession(data, renew) {
  const employee = data?.employee || data?.UserClass
  const duration = Number(data?.expiration)
  if (!employee?.id || (renew && (!data.token || !Number.isFinite(duration) || duration <= 0))) {
    throw new Error('登录信息不完整')
  }
  if (renew) {
    uni.setStorageSync('token', data.token)
    uni.setStorageSync('expiration', String(Date.now() + duration))
  }
  uni.setStorageSync('userInfo', employee)
  return employee
}

export async function login(id, password) {
  return saveSession(await request(LOGIN_PATH, 'POST', { id, password }), true)
}

export async function verifyEmployee() {
  const remaining = Number(uni.getStorageSync('expiration')) - Date.now()
  const renew = !Number.isFinite(remaining) || remaining < REFRESH_WINDOW
  const action = renew ? 'refreshToken' : 'validate-token'
  return saveSession(await request('/auth/employee/' + action, 'POST'), renew)
}
