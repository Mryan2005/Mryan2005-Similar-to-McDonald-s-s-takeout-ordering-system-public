import assert from 'node:assert/strict'
import test from 'node:test'
import { comboApi, orderApi, statsApi } from '../services/admin.js'
import { login, verifyEmployee } from '../services/client.js'
import { formatOrder, orderState } from '../services/orders.js'
import { editProduct, filterRows, paginate, productPayload } from '../services/records.js'

function mockUni(t, respond) {
  const storage = new Map([['token', 'old']])
  const redirects = []
  globalThis.uni = {
    getStorageSync: key => storage.get(key),
    removeStorageSync: key => storage.delete(key),
    setStorageSync: (key, value) => storage.set(key, value),
    reLaunch: ({ url }) => redirects.push(url),
    request: respond
  }
  t.after(() => delete globalThis.uni)
  return { storage, redirects }
}

test('列表搜索忽略大小写，删除最后一条后回到有效页', () => {
  const rows = [{ name: 'Tea' }, { name: '牛奶', category: 'Tea' }, { name: '鸡翅' }]
  assert.deepEqual(filterRows(rows, ['category', 'name'], ' TEA '), rows.slice(0, 2))
  assert.deepEqual(paginate(rows, 2, 2).rows, [rows[2]])
  assert.equal(paginate(rows.slice(0, 2), 2, 2).current, 1)
  assert.deepEqual(paginate([], 3, 2), { current: 1, pages: 1, rows: [] })
})

test('编辑草稿与原记录分离，菜品和套餐只提交各自需要的字段', () => {
  const item = { id: 3, name: '餐', price: '12.5', originalPrice: '15', count: 0, items: ['1', '2'] }
  const draft = editProduct(item)
  draft.items = ' 2, 3，4, '
  const combo = productPayload(draft, true)
  assert.deepEqual(item.items, ['1', '2'])
  assert.deepEqual(combo.items, ['2', '3', '4'])
  assert.ok(!('count' in combo))
  const dish = productPayload(draft, false)
  assert.equal(dish.originalPrice, 15)
  assert.equal(dish.count, 0)
  assert.ok(!('items' in dish))
  assert.throws(() => productPayload({ ...draft, count: 1.5 }, false), /库存/)
  assert.throws(() => productPayload({ ...draft, price: '' }, true), /价格/)
})

test('概览和订单页共用金额、订单号及收款后的状态规则', () => {
  const order = { id: 8, status: 'pending', totalPrice: '12.50', isPaid: false }
  const row = formatOrder({ order, items: [{ price: '12.5', quantity: 1 }] })
  assert.equal(row.orderNumber, 'DD00000008')
  assert.equal(row.orderNumber, formatOrder(order).orderNumber)
  assert.equal(row.totalAmount, 12.5)
  assert.equal(orderState(row).filter, 'unpaid')
  assert.equal(orderState(row).next, undefined)
  row.isPaid = true
  for (const status of ['confirmed', 'preparing', 'delivering', 'completed']) {
    assert.equal(orderState(row).next, status)
    row.status = status
  }
  assert.equal(orderState(row).cancellable, false)
  assert.equal(orderState({ ...row, status: 'cancelled' }).next, undefined)
})

test('统计数据保留零值，删除接受空响应，更新订单发送纯文本', async t => {
  const responses = [{ statusCode: 200, data: 0 }, { statusCode: 200, data: { code: 200, data: 0 } },
    { statusCode: 204 }, { statusCode: 200, data: { status: 'confirmed' } }]
  const calls = []
  mockUni(t, async options => {
    calls.push(options)
    return responses.shift()
  })
  assert.equal(await statsApi.sales(), 0)
  assert.equal(await statsApi.available(), 0)
  await comboApi.remove(3)
  assert.equal((await orderApi.transition(7, 'confirmed')).status, 'confirmed')
  assert.equal(calls[2].method, 'DELETE')
  assert.match(calls[3].url, /orders\/7\/status$/)
  assert.equal(calls[3].header['Content-Type'], 'text/plain')
  assert.equal(calls[3].data, 'confirmed')
})

test('登录不附带旧凭据，临近过期时刷新，其余时间只验证身份', async t => {
  const employee = { id: 4, admin: true }
  const results = [{ employee, token: 'first', expiration: 60000 },
    { employee, token: 'next', expiration: 3600000 }, { UserClass: employee }]
  const calls = []
  const { storage } = mockUni(t, async options => {
    calls.push(options)
    return { statusCode: 200, data: { code: 200, data: results.shift() } }
  })
  await login(4, 'example')
  assert.equal(calls[0].header.Authorization, undefined)
  await verifyEmployee()
  assert.match(calls[1].url, /refreshToken$/)
  assert.equal(calls[1].header.Authorization, 'Bearer first')
  assert.equal(storage.get('token'), 'next')
  assert.deepEqual(await verifyEmployee(), employee)
  assert.match(calls[2].url, /validate-token$/)
  assert.equal(calls[2].header.Authorization, 'Bearer next')
})

test('权限不足保留登录，迟到的 401 不会注销新会话', async t => {
  const responses = [{ statusCode: 200, data: { code: 403, message: '无权访问' } },
    { statusCode: 401 }, { statusCode: 200, data: { code: 401 } }]
  const { storage, redirects } = mockUni(t, async () => responses.shift())
  await assert.rejects(statsApi.sales(), /无权访问/)
  const old = statsApi.sales()
  storage.set('token', 'new')
  await assert.rejects(old, /登录状态已变化/)
  assert.equal(storage.get('token'), 'new')
  assert.equal(redirects.length, 0)
  await assert.rejects(statsApi.sales(), /登录已失效/)
  assert.equal(storage.has('token'), false)
  assert.deepEqual(redirects, ['/pages/login/login'])
})
