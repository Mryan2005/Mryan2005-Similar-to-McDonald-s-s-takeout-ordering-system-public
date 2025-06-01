/**
 * 订单类
 */
export interface Order {
    id: number; // 订单的唯一标识符
    userId: number; // 下单用户的ID
    items: { id: number; quantity: number }[]; // 订单包含的菜品项及其数量
    totalPrice: number; // 订单总价
    status: 'pending' | 'completed' | 'cancelled'; // 订单状态
    createdAt: Date; // 订单创建时间
    updatedAt?: Date; // 最后更新时间，可选属性
    isPaid?: boolean; // 是否已支付，可选属性
    paymentMethod?: string; // 支付方式，可选属性
}
