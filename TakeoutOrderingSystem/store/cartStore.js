// store/cartStore.js

// 1. 从 uniapp-x 的内置模块中导入 reactive
import { reactive } from 'vue';

// 2. 使用 reactive() 函数来创建响应式的 store 对象
const cartStore = reactive({
	/**
	 * 购物车商品列表
	 * Map 结构在 reactive 中本身就是响应式的
	 */
	items: new Map(),

	/**
	 * 计算属性：购物车中的商品总数
	 * 在 Uniapp X 中，我们可以继续使用 getter 语法
	 */
	get totalCount() {
		let count = 0;
		// 遍历 Map 的 values
		for (let item of this.items.values()) {
			count += item.quantity;
		}
		return count;
	},

	/**
	 * 计算属性：购物车的总金额
	 */
	get totalPrice() {
		let total = 0;
		for (let item of this.items.values()) {
			total += item.price * item.quantity;
		}
		return total;
	},

	/**
	 * 添加商品到购物车
	 * @param {Object} product - 要添加的商品对象
	 */
	addItem(product) {
		const existingItem = this.items.get(product.uniqueId);

		if (existingItem) {
			// 如果商品已存在，则数量加 1
			existingItem.quantity++;
		} else {
			// 如果商品不存在，则直接使用 map.set 添加
			// reactive 会自动处理新增属性的响应式
			this.items.set(product.uniqueId, {
				...product, // 复制商品的所有信息
				quantity: 1,
			});
		}
		console.log('Cart updated:', Array.from(this.items.values()));
	},

	/**
	 * 从购物车减少商品
	 * @param {Object} product - 要减少的商品对象
	 */
	removeItem(product) {
		const existingItem = this.items.get(product.uniqueId);

		if (existingItem) {
			existingItem.quantity--;
			// 如果数量减少到 0，则从购物车中移除该商品
			if (existingItem.quantity <= 0) {
				this.items.delete(product.uniqueId);
			}
		}
		console.log('Cart updated:', Array.from(this.items.values()));
	},

	/**
	 * 获取指定商品的数量
	 * @param {Object} product - 要查询的商品对象
	 * @returns {number} - 商品在购物车中的数量，如果不存在则为 0
	 */
	getProductQuantity(product) {
		const existingItem = this.items.get(product.uniqueId);
		return existingItem ? existingItem.quantity : 0;
	},

	/**
	 * 清空购物车
	 */
	clearCart() {
		this.items.clear();
		console.log('Cart cleared');
	}
});

// 默认导出 store 对象
export default cartStore;