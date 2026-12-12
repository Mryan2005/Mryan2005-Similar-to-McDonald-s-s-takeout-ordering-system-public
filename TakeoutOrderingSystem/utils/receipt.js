import request, { BASE_URL } from './request.js'
import { orderState, receiptProducts } from './orders.js'

export function receiptPage(paymentPage) {
  return {
    data() {
      return {
        loading: false, submitting: false, orderId: null, order: null, products: [],
        paymentMethods: ['微信支付', '支付宝', '银行卡', '余额支付'],
        paymentMethodIndex: 0
      }
    },
    computed: {
      canPay() { return !!this.order && orderState(this.order).tab === 1 && !this.loading },
      orderInfo() {
        return {
          canPay: this.canPay,
          failed: !this.order && !this.loading,
          statusText: this.loading ? '正在加载' : this.order ? orderState(this.order).text : '订单加载失败',
          totalAmount: this.order ? Number(this.order.totalPrice).toFixed(2) : '--',
          orderNo: this.order ? 'DD' + String(this.order.id).padStart(8, '0') : '--',
          orderTime: this.order?.createdAt ? new Date(this.order.createdAt).toLocaleString() : '--',
          paymentMethod: this.order?.paymentMethod || (paymentPage && this.canPay
            ? this.paymentMethods[this.paymentMethodIndex] : '未支付')
        }
      }
    },
    onLoad(options) {
      this.orderId = Number(options.id || options.orderId)
    },
    onShow() { return this.fetchOrderDetail() },
    methods: {
      onPaymentMethodChange(e) { this.paymentMethodIndex = Number(e.detail.value) },
      async fetchOrderDetail() {
        if (this.loading) return
        this.loading = true
        try {
          if (!Number.isSafeInteger(this.orderId) || this.orderId <= 0) throw new Error('订单编号无效')
          const receipt = await request({ url: '/public/orders/' + this.orderId, auth: true })
          this.products = receiptProducts(receipt.items, BASE_URL)
          this.order = receipt.order
        } catch (e) {
          this.order = null
          this.products = []
          if (!uni.getStorageSync('token')) uni.redirectTo({ url: '/pages/login/login' })
          else uni.showToast({ title: e.message || '获取订单失败', icon: 'none' })
        } finally {
          this.loading = false
        }
      },
      async payOrder() {
        if (!this.canPay || this.submitting) return
        if (!paymentPage) {
          uni.navigateTo({ url: '/pages/PayIt/PayIt?orderId=' + this.orderId })
          return
        }
        this.submitting = true
        try {
          await request({ url: '/order/pay', method: 'PUT', auth: true,
            data: { orderId: this.orderId, paymentMethod: this.paymentMethods[this.paymentMethodIndex] } })
          uni.redirectTo({ url: '/pages/orderDetail/orderDetail?id=' + this.orderId })
        } catch (e) {
          uni.showToast({ title: e.message || '请核对订单支付状态', icon: 'none' })
          await this.fetchOrderDetail()
        } finally {
          this.submitting = false
        }
      }
    }
  }
}
