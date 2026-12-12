import { computed, ref } from 'vue'
import { useRecords } from './useRecords.js'
import { editProduct, productPayload } from '../services/records.js'
import { comboApi, menuApi } from '../services/admin.js'

export function useCatalog(kind) {
  const combo = kind === 'combo'
  const api = combo ? comboApi : menuApi
  const records = useRecords(api.list, ['name', 'description', 'category', 'ingredients'])
  const { rows, load, save, saving } = records
  const availableCount = computed(() => rows.value.filter(item => item.isAvailable).length)
  const featuredCount = computed(() => rows.value.filter(item => item.isFeatured).length)
  const draft = ref(null)
  const isEditMode = computed(() => draft.value?.id != null)

  function edit(item) {
    if (!saving.value) draft.value = editProduct(item)
  }

  function closeModal() {
    if (!saving.value) draft.value = null
  }

  function submit() {
    return save(async () => {
      await api.save(productPayload(draft.value, combo))
      draft.value = null
      await load()
    }, isEditMode.value ? '修改成功' : '添加成功')
  }

  function toggle(item, field) {
    return save(async () => {
      const saved = await api.save({ ...item, [field]: !item[field] })
      Object.assign(item, saved)
    }, '状态已更新')
  }

  async function remove(item) {
    const result = await uni.showModal({ title: '确认删除', content: '确定删除“' + item.name + '”吗？' })
    if (!result.confirm) return
    await save(async () => {
      await api.remove(item.id)
      rows.value = rows.value.filter(row => row.id !== item.id)
    }, '删除成功')
  }

  return { ...records, availableCount, featuredCount, draft, isEditMode, edit, closeModal, submit, toggle, remove }
}
