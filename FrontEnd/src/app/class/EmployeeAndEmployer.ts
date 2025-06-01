/**
 * 雇员和雇主类
 */
export interface EmployeeAndEmployer {
    uid: number   // 用户的唯一标识符
    name: string; // 姓名
    username: string; // 用户名
    password: string; // 密码
    email: string; // 电子邮件地址
    role: number | string; // 角色（1: 雇员, 2: 雇主）
    createdAt: Date; // 创建时间
    isActive: boolean; // 是否激活
    updatedAt?: Date; // 最后更新时间，可选属性
}
