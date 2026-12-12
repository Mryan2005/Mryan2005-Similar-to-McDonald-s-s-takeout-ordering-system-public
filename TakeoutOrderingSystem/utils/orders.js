export function orderState(order) {
    if (order.status === 'pending' && !order.isPaid) return { tab: 1, text: '待付款' };
    const active = { pending: '待接单', confirmed: '已接单', preparing: '制作中', delivering: '配送中' };
    if (active[order.status]) return { tab: 2, text: active[order.status] };
    if (order.status === 'completed') return { tab: 3, text: '已完成' };
    if (order.status === 'cancelled') return { tab: 4, text: '已取消' };
    return { tab: -1, text: '状态未知' };
}

export function receiptProducts(items, baseURL) {
    return items.map(({ menuItem, orderItem }) => {
        const image = orderItem.imageUrl || menuItem?.imageUrl;
        return {
            name: orderItem.productName || menuItem?.name || '已下架商品',
            description: menuItem?.description || '',
            picture: !image ? '/static/imgs/product1.jpg' :
                /^https?:\/\//i.test(image) ? image : baseURL + '/uploads/' + image,
            quantity: orderItem.quantity,
            discountPrice: Number(orderItem.purchasePrice).toFixed(2)
        };
    });
}
