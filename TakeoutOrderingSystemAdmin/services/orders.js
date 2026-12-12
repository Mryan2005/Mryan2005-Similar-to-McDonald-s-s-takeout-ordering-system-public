import { imageUrl } from './client.js'

const labels = {
  unpaid: '未支付', pending: '待接单', confirmed: '已接单', preparing: '制作中',
  delivering: '配送中', completed: '已完成', cancelled: '已取消'
}
const next = { pending: 'confirmed', confirmed: 'preparing', preparing: 'delivering', delivering: 'completed' }

export function orderState(order) {
  const status = order.status
  const filter = status === 'pending' && !order.isPaid ? 'unpaid' : status
  return {
    filter,
    label: labels[filter] || '未知状态',
    next: order.isPaid ? next[status] : undefined,
    cancellable: Object.hasOwn(next, status)
  }
}

export function formatOrder(result) {
  const order = result.order || result
  return {
    ...order,
    orderNumber: order.orderNumber || 'DD' + String(order.id).padStart(8, '0'),
    customerName: order.customerName || (order.userId == null ? '未知客户' : '用户' + order.userId),
    customerPhone: order.customerPhone || '',
    orderType: order.orderType || 'delivery',
    createTime: order.createdAt || order.createTime,
    totalAmount: Number(order.totalPrice ?? order.totalAmount ?? 0),
    deliveryFee: Number(order.deliveryFee || 0),
    items: (result.items || []).map(item => ({
      ...item,
      price: Number(item.price ?? 0),
      quantity: Number(item.quantity ?? 1),
      image: imageUrl(item.imageUrl || item.image)
    }))
  }
}
