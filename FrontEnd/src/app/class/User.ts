/**
 * 用户类
 */
export interface User {
    id: number; // 用户的唯一标识符
    username: string; // 用户名
    password: string; // 密码
    email: string; // 电子邮件地址
    level: number; // 会员等级
    createdAt: Date; // 用户创建时间
    updatedAt?: Date; // 用户信息最后更新时间，可选属性
}
