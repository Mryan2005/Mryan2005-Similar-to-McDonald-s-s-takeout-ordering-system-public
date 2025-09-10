// 微信登录函数
export function loginFn() {
    return new Promise((resolve, reject) => {
        // #ifdef MP-WEIXIN
        wx.login({
            success: (res) => {
                if (res.code) {
                    // 发送 res.code 到后台换取 openId, sessionKey, unionId
                    // 这里需要替换为您的实际后端接口
                    uni.request({
                        url: 'https://your-api.com/wx-login',
                        method: 'POST',
                        data: {
                            code: res.code
                        },
                        success: (response) => {
                            resolve(response.data)
                        },
                        fail: (error) => {
                            reject(error)
                        }
                    })
                } else {
                    reject(new Error('登录失败'))
                }
            },
            fail: (error) => {
                reject(error)
            }
        })
        // #endif
    })
}

// 获取手机号函数
export function getPhoneNumberFn(code, openid) {
    return new Promise((resolve, reject) => {
        uni.request({
            url: 'https://your-api.com/get-phone-number',
            method: 'POST',
            data: {
                code: code,
                openid: openid
            },
            success: (res) => {
                resolve(res.data)
            },
            fail: (error) => {
                reject(error)
            }
        })
    })
}
