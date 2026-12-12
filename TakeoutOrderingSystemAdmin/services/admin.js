import { request } from './client.js'

export const menuApi = {
  list: () => request('/api/menu/getAll'),
  save: dish => dish.id == null
    ? request('/api/menu/add', 'POST', dish)
    : request('/api/menu/update', 'PUT', dish),
  remove: id => request('/api/menu/delete/' + id, 'DELETE')
}

export const comboApi = {
  list: () => request('/api/combos'),
  save: combo => combo.id == null
    ? request('/api/combos/add', 'POST', combo)
    : request('/api/combos/' + combo.id, 'PUT', combo),
  remove: id => request('/api/combos/' + id, 'DELETE')
}

export const employeeApi = {
  list: () => request('/api/employees'),
  save: employee => employee.id == null
    ? request('/api/employees/add', 'POST', employee)
    : request('/api/employees/update', 'PUT', employee),
  reset: (id, password) => request('/api/employees/reset-password', 'PUT', { id, password })
}

export const orderApi = {
  list: () => request('/api/orders/getAll'),
  recent: () => request('/api/orders/getTop5'),
  transition: (id, status) => request('/api/orders/' + id + '/status', 'PUT', status)
}

export const statsApi = {
  available: () => request('/api/menu/countAvailable'),
  employees: () => request('/api/employees/active'),
  completed: () => request('/api/orders/countFinshed'),
  sales: () => request('/api/orders/countTodayFinshed')
}
