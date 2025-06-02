/**
 * 菜品接口定义
 */
export interface MenuItem {
    id: number; // 菜品项的唯一标识符
    name: string; // 菜品项的名称
    description: string; // 菜品项的描述
    price: number; // 菜品项的价格
    category: string; // 菜品项所属的类别（如：主菜、饮料、甜点等）
    isAvailable: boolean; // 菜品项是否可用（是否在菜品上显示）
    imageUrl?: string; // 菜品项的图片URL，可选属性
    createdAt: Date; // 菜品项的创建时间
    updatedAt?: Date; // 菜品项的最后更新时间，可选属性
    isFeatured?: boolean; // 菜品项是否为特色菜，可选属性
    ingredients?: string[]; // 菜品项的成分列表，可选属性
    Count?: number; // 菜品项的数量，可选属性
}
