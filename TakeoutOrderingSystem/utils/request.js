export const BASE_URL = 'http://127.0.0.1:8081';

export function clearSession() {
    uni.removeStorageSync('token');
    uni.removeStorageSync('userInfo');
}

// 先检查 HTTP，再检查业务码。兼容订单明细等直接返回 JSON 的接口。
export default async function request({ url, method = 'GET', data, auth = false }) {
    const token = auth ? uni.getStorageSync('token') : '';
    if (auth && !token) throw new Error('请先登录');
    const response = await uni.request({
        url: BASE_URL + url, method, data, timeout: 15000,
        header: token ? { Authorization: `Bearer ${token}` } : {}
    });
    const body = response.data;
    if (auth && (response.statusCode === 401 || body?.code === 401)) {
        if (uni.getStorageSync('token') === token) clearSession();
        throw new Error('登录已失效，请重新登录');
    }
    if (response.statusCode < 200 || response.statusCode >= 300 || !body ||
        (body.code != null && body.code !== 200)) {
        throw new Error(body?.message || '请求失败，请稍后重试');
    }
    return body;
}
