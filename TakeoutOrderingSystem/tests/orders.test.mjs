import assert from 'node:assert/strict'
import test from 'node:test'
import request from '../utils/request.js'
import {orderState, receiptProducts} from '../utils/orders.js'
import {receiptPage} from '../utils/receipt.js'

function mockUni(t, respond) {
    const storage = new Map([['token', 'first'], ['userInfo', {}]])
    globalThis.uni = {
        getStorageSync: key => storage.get(key),
        removeStorageSync: key => storage.delete(key),
        request: respond
    }
    t.after(() => delete globalThis.uni)
    return storage
}

test('待付款、待接单、配送中及已取消的订单归入对应标签', () => {
    assert.deepEqual(orderState({status: 'pending', isPaid: false}), {tab: 1, text: '待付款'})
    assert.deepEqual(orderState({status: 'pending', isPaid: true}), {tab: 2, text: '待接单'})
    assert.equal(orderState({status: 'delivering'}).tab, 2)
    assert.equal(orderState({status: 'completed'}).tab, 3)
    assert.equal(orderState({status: 'cancelled', isPaid: false}).tab, 4)
})

test('商品下架、改名或调价后仍展示下单快照', () => {
    const [product, legacy] = receiptProducts([
        {orderItem: {productName: '套餐', purchasePrice: 11.5, quantity: 2}, menuItem: {name: '新品', price: 15}},
        {orderItem: {purchasePrice: 3, quantity: 1}}
    ], '/public')
    assert.equal(product.name, '套餐')
    assert.equal(product.quantity, 2)
    assert.equal(product.discountPrice, '11.50')
    assert.equal(legacy.name, '已下架商品')
})

test('下单接受 201，业务失败不会误判为成功', async t => {
    const responses = [{statusCode: 201, data: {code: 200, data: {id: 7}}},
        {statusCode: 200, data: {code: 403, message: '原密码错误'}}]
    mockUni(t, async options => {
        assert.equal(options.header.Authorization, 'Bearer first')
        return responses.shift()
    })
    assert.equal((await request({url: '/public/orders/create', auth: true})).data.id, 7)
    await assert.rejects(request({url: '/user/change-password', auth: true}), /原密码错误/)
})

test('过期登录清理缓存，迟到的请求不会清除新账号', async t => {
    const storage = mockUni(t, async () => ({statusCode: 401}))
    const call = () => request({url: '/user/info', auth: true})
    const pending = call()
    storage.set('token', 'second')
    await assert.rejects(pending, /登录已失效/)
    assert.equal(storage.get('token'), 'second')
    await assert.rejects(call(), /登录已失效/)
    assert.equal(storage.size, 0)
    await assert.rejects(call(), /请先登录/)
})

test('连续点击支付只发送一次请求，并跳转到同一订单详情', async t => {
    const calls = []
    mockUni(t, async options => {
        calls.push(options)
        return {statusCode: 200, data: {code: 200}}
    })
    const page = receiptPage(true)
    const vm = {...page.data(), ...page.methods, order: {status: 'pending', isPaid: false}}
    Object.defineProperty(vm, 'canPay', {get: page.computed.canPay})
    page.onLoad.call(vm, {orderId: '9'})
    let redirect
    uni.redirectTo = options => redirect = options.url
    await Promise.all([vm.payOrder(), vm.payOrder()])
    assert.equal(calls.length, 1)
    assert.equal(calls[0].method, 'PUT')
    assert.equal(calls[0].data.orderId, 9)
    assert.equal(redirect, '/pages/orderDetail/orderDetail?id=9')
})

test('详情页加载失败可以重试，之后点击去支付只跳转，不直接扣款', async t => {
    const responses = [{statusCode: 500}, {statusCode: 200, data: {
        order: {id: 3, status: 'pending', isPaid: false, totalPrice: '13.5'}, items: []
    }}]
    mockUni(t, async () => responses.shift())
    const page = receiptPage(false)
    const vm = {...page.data(), ...page.methods}
    for (const [name, get] of Object.entries(page.computed)) Object.defineProperty(vm, name, {get})
    let destination
    uni.navigateTo = ({url}) => { destination = url }
    uni.showToast = () => {}
    page.onLoad.call(vm, {id: '3'})
    await page.onShow.call(vm)
    assert.equal(vm.orderInfo.failed, true)
    assert.equal(vm.orderInfo.canPay, false)
    await Promise.all([vm.fetchOrderDetail(), vm.fetchOrderDetail()])
    assert.equal(vm.orderInfo.failed, false)
    assert.equal(vm.orderInfo.totalAmount, '13.50')
    assert.equal(vm.orderInfo.orderNo, 'DD00000003')
    assert.equal(vm.orderInfo.canPay, true)
    await vm.payOrder()
    assert.equal(destination, '/pages/PayIt/PayIt?orderId=3')
})
