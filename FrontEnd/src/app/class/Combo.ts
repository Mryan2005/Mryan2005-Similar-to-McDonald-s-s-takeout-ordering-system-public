/**
 * 套餐定义
 */
export interface Combo {
    id: number; // 套餐的唯一标识符
    name: string; // 套餐名称
    description: string; // 套餐描述
    price: number; // 套餐价格
    items: number[]; // 套餐包含的菜品项ID列表
    isAvailable: boolean; // 套餐是否可用（是否在菜单上显示）
    imageUrl?: string; // 套餐图片URL，可选属性
    createdAt: Date; // 套餐创建时间
    updatedAt?: Date; // 最后更新时间，可选属性
    isFeatured?: boolean; // 是否为特色套餐，可选属性
    isActive?: boolean; // 是否激活套餐，可选属性
}
