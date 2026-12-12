// utils/request.js

// 配置后端服务器的基础地址
// 注意：在HBuilderX中运行到小程序模拟器时，不能使用 127.0.0.1 或 localhost
// 你需要使用你电脑的局域网IP地址。
// 如何查找局域网IP: Windows打开cmd输入ipconfig，macOS打开终端输入ifconfig
const BASE_URL = 'http://127.0.0.1:8081'; // <-- 请将 192.168.x.x 替换为你的电脑IP

/**
 * 封装 uni.request 请求
 * @param {Object} options - uni.request 的参数对象
 */
const request = (options) => {
    return new Promise((resolve, reject) => {
        // 在请求头中可以添加 Token 等认证信息
        // const token = uni.getStorageSync('token');
        // if (token) {
        //     if (!options.header) {
        //         options.header = {};
        //     }
        //     options.header.Authorization = `Bearer ${token}`;
        // }

        uni.request({
            url: BASE_URL + options.url,
            method: options.method || 'GET',
            data: options.data || {},
            header: options.header || {},
            success: (res) => {
                // 简单的状态码判断
                if (res.statusCode >= 200 && res.statusCode < 300 && res.data.code === 200) {
                    // 后端自定义的成功码也是200
                    resolve(res.data); // 返回后端响应的 data 部分
                } else {
                    // 其他情况，视为错误
                    uni.showToast({
                        title: res.data.message || '请求失败',
                        icon: 'none'
                    });
                    reject(res.data);
                }
            },
            fail: (err) => {
                uni.showToast({
                    title: '网络连接错误',
                    icon: 'none'
                });
                reject(err);
            }
        });
    });
};

// 将封装好的 request 函数导出
export default request;