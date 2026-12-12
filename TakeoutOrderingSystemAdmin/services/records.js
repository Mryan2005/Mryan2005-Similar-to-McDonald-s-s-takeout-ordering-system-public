export function filterRows(rows, fields, query) {
  const term = query.trim().toLowerCase()
  if (!term) return rows
  return rows.filter(row => fields.some(field => String(row[field] ?? '').toLowerCase().includes(term)))
}

export function paginate(rows, page, size) {
  const pages = Math.max(1, Math.ceil(rows.length / size))
  const current = Math.max(1, Math.min(page, pages))
  return { pages, current, rows: rows.slice((current - 1) * size, current * size) }
}

export function formatDate(value) {
  if (!value) return ''
  const time = /^\d{13}$/.test(value) ? Number(value) : value
  const date = new Date(time)
  return Number.isNaN(date.valueOf()) ? '' : date.toLocaleDateString('zh-CN')
}

export function editProduct(item = {}) {
  return {
    name: '', price: null, description: '', imageUrl: '', isAvailable: true, isFeatured: false,
    count: 0, category: '', ingredients: '', originalPrice: null, ...item,
    items: (item.items || []).join(', ')
  }
}

// 菜品和套餐共用编辑动作，但写入各自接口的字段不同。
export function productPayload(form, combo) {
  const product = {
    id: form.id, name: form.name.trim(), price: Number(form.price),
    description: form.description || null, imageUrl: form.imageUrl || null,
    isAvailable: !!form.isAvailable, isFeatured: !!form.isFeatured
  }
  if (!product.name) throw new Error('请填写名称')
  if (!Number.isFinite(product.price) || product.price <= 0) throw new Error('请输入有效价格')
  if (combo) {
    return { ...product, items: form.items.split(/[,，]/).map(item => item.trim()).filter(Boolean) }
  }
  const count = Number(form.count)
  if (!Number.isInteger(count) || count < 0) throw new Error('库存必须为非负整数')
  const originalPrice = form.originalPrice === '' || form.originalPrice == null ? null : Number(form.originalPrice)
  if (originalPrice != null && (!Number.isFinite(originalPrice) || originalPrice < 0)) throw new Error('请检查原价')
  return { ...product, count, originalPrice, category: form.category || null, ingredients: form.ingredients || null }
}
