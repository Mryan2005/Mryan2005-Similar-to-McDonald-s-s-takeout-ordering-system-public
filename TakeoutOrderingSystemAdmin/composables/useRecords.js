import { ref, computed, watch } from 'vue'
import { filterRows, paginate } from '../services/records.js'

export function useRecords(fetchRows, fields) {
  const rows = ref([])
  const loading = ref(false)
  const saving = ref(false)
  const error = ref('')
  const searchText = ref('')
  const currentPage = ref(1)
  const pageSize = ref(20)
  const filtered = computed(() => filterRows(rows.value, fields, searchText.value))
  const page = computed(() => paginate(filtered.value, currentPage.value, pageSize.value))
  watch([searchText, pageSize], () => { currentPage.value = 1 })
  watch(() => page.value.current, current => { currentPage.value = current })

  async function load() {
    if (loading.value) return
    loading.value = true
    error.value = ''
    try {
      const result = await fetchRows()
      if (!Array.isArray(result)) throw new Error('列表数据格式有误')
      rows.value = result
    } catch (e) {
      error.value = e.message || '加载失败'
    } finally {
      loading.value = false
    }
  }

  async function save(action, message) {
    if (saving.value || loading.value) return
    saving.value = true
    try {
      await action()
      uni.showToast({ title: message, icon: 'success' })
    } catch (e) {
      uni.showToast({ title: e.message || '保存失败', icon: 'none' })
    } finally {
      saving.value = false
    }
  }

  return { rows, loading, saving, error, load, save, searchText, page, filtered, currentPage, pageSize }
}
