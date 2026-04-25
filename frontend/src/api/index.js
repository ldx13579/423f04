import request from '@/utils/request'

export const authApi = {
  login: (data) => request.post('/auth/login', data),
  register: (data) => request.post('/auth/register', data),
  logout: () => request.post('/auth/logout'),
  getUserInfo: () => request.get('/auth/info')
}

export const farmerApi = {
  getPage: (params) => request.get('/farmer/page', { params }),
  getById: (id) => request.get(`/farmer/${id}`),
  create: (data) => request.post('/farmer', data),
  update: (data) => request.put('/farmer', data),
  delete: (id) => request.delete(`/farmer/${id}`),
  updateStatus: (id, status) => request.put(`/farmer/status/${id}`, null, { params: { status } }),
  getStats: () => request.get('/farmer/stats')
}

export const assistanceApi = {
  getPage: (params) => request.get('/assistance/page', { params }),
  getById: (id) => request.get(`/assistance/${id}`),
  getByFarmer: (farmerId) => request.get(`/assistance/farmer/${farmerId}`),
  create: (data) => request.post('/assistance', data),
  update: (data) => request.put('/assistance', data),
  delete: (id) => request.delete(`/assistance/${id}`),
  getStats: (farmerId) => request.get(`/assistance/stats/${farmerId}`)
}

export const productApi = {
  getPage: (params) => request.get('/product/page', { params }),
  getById: (id) => request.get(`/product/detail/${id}`),
  getRecommend: (limit) => request.get('/product/recommend', { params: { limit } }),
  getHot: (limit) => request.get('/product/hot', { params: { limit } }),
  getNew: (limit) => request.get('/product/new', { params: { limit } }),
  create: (data) => request.post('/product', data),
  update: (data) => request.put('/product', data),
  delete: (id) => request.delete(`/product/${id}`),
  updateStatus: (id, status) => request.put(`/product/status/${id}`, null, { params: { status } }),
  audit: (id, auditStatus, auditComment) => request.put(`/product/audit/${id}`, null, { params: { auditStatus, auditComment } }),
  updateStock: (id, stock) => request.put(`/product/stock/${id}`, null, { params: { stock } }),
  batchOnSale: (ids) => request.post('/product/batch/on-sale', ids),
  batchOffSale: (ids) => request.post('/product/batch/off-sale', ids)
}

export const categoryApi = {
  getAll: () => request.get('/product/category/all'),
  getParent: () => request.get('/product/category/parent'),
  getChildren: (parentId) => request.get(`/product/category/children/${parentId}`),
  getPage: (params) => request.get('/product/category/page', { params }),
  getById: (id) => request.get(`/product/category/${id}`),
  create: (data) => request.post('/product/category', data),
  update: (data) => request.put('/product/category', data),
  delete: (id) => request.delete(`/product/category/${id}`),
  updateStatus: (id, status) => request.put(`/product/category/status/${id}`, null, { params: { status } })
}

export const projectApi = {
  getPage: (params) => request.get('/project/page', { params }),
  getById: (id) => request.get(`/project/${id}`),
  getStats: () => request.get('/project/stats'),
  getByType: (projectType) => request.get(`/project/type/${projectType}`),
  create: (data) => request.post('/project', data),
  update: (data) => request.put('/project', data),
  delete: (id) => request.delete(`/project/${id}`),
  updateStatus: (id, status) => request.put(`/project/status/${id}`, null, { params: { status } }),
  updateProgress: (id, progress) => request.put(`/project/progress/${id}`, null, { params: { progress } }),
  approve: (id) => request.post(`/project/approve/${id}`),
  start: (id) => request.post(`/project/start/${id}`),
  complete: (id) => request.post(`/project/complete/${id}`),
  cancel: (id) => request.post(`/project/cancel/${id}`)
}

export const fundAllocationApi = {
  getPage: (params) => request.get('/fund/allocation/page', { params }),
  getById: (id) => request.get(`/fund/allocation/${id}`),
  getByProject: (projectId) => request.get(`/fund/allocation/project/${projectId}`),
  create: (data) => request.post('/fund/allocation', data),
  update: (data) => request.put('/fund/allocation', data),
  delete: (id) => request.delete(`/fund/allocation/${id}`),
  approve: (id, approver, approvalComment, isApproved) => request.post(`/fund/allocation/approve/${id}`, null, { params: { approver, approvalComment, isApproved } }),
  getTotal: (projectId) => request.get(`/fund/allocation/total/${projectId}`)
}

export const fundUsageApi = {
  getPage: (params) => request.get('/fund/usage/page', { params }),
  getById: (id) => request.get(`/fund/usage/${id}`),
  getByProject: (projectId) => request.get(`/fund/usage/project/${projectId}`),
  getByAllocation: (allocationId) => request.get(`/fund/usage/allocation/${allocationId}`),
  create: (data) => request.post('/fund/usage', data),
  update: (data) => request.put('/fund/usage', data),
  delete: (id) => request.delete(`/fund/usage/${id}`),
  getTotalByProject: (projectId) => request.get(`/fund/usage/total/project/${projectId}`),
  getTotalByAllocation: (allocationId) => request.get(`/fund/usage/total/allocation/${allocationId}`)
}

export const progressApi = {
  getPage: (params) => request.get('/project/progress/page', { params }),
  getById: (id) => request.get(`/project/progress/${id}`),
  getByProject: (projectId) => request.get(`/project/progress/project/${projectId}`),
  create: (data) => request.post('/project/progress', data),
  update: (data) => request.put('/project/progress', data),
  delete: (id) => request.delete(`/project/progress/${id}`)
}

export const cartApi = {
  getList: () => request.get('/cart/list'),
  getCount: () => request.get('/cart/count'),
  getSummary: () => request.get('/cart/summary'),
  add: (productId, quantity) => request.post('/cart/add', null, { params: { productId, quantity } }),
  updateQuantity: (cartId, quantity) => request.put('/cart/quantity', null, { params: { cartId, quantity } }),
  updateSelected: (cartId, selected) => request.put('/cart/selected', null, { params: { cartId, selected } }),
  updateAllSelected: (selected) => request.put('/cart/selected/all', null, { params: { selected } }),
  remove: (cartIds) => request.delete('/cart', { data: cartIds }),
  clearSelected: () => request.delete('/cart/clear-selected')
}

export const addressApi = {
  getList: () => request.get('/address/list'),
  getDefault: () => request.get('/address/default'),
  getById: (id) => request.get(`/address/${id}`),
  create: (data) => request.post('/address', data),
  update: (data) => request.put('/address', data),
  delete: (id) => request.delete(`/address/${id}`),
  setDefault: (id) => request.post(`/address/default/${id}`)
}

export const orderApi = {
  getPage: (params) => request.get('/order/page', { params }),
  getById: (id) => request.get(`/order/${id}`),
  getByNo: (orderNo) => request.get(`/order/no/${orderNo}`),
  getItems: (orderId) => request.get(`/order/items/${orderId}`),
  getLogs: (orderId) => request.get(`/order/logs/${orderId}`),
  create: (data) => request.post('/order/create', data),
  pay: (orderId, payType) => request.post(`/order/pay/${orderId}`, null, { params: { payType } }),
  ship: (orderId, logisticsCompany, logisticsNo) => request.post(`/order/ship/${orderId}`, null, { params: { logisticsCompany, logisticsNo } }),
  receive: (orderId) => request.post(`/order/receive/${orderId}`),
  cancel: (orderId, cancelReason) => request.post(`/order/cancel/${orderId}`, null, { params: { cancelReason } }),
  applyRefund: (orderId, reason) => request.post(`/order/refund/apply/${orderId}`, null, { params: { reason } }),
  processRefund: (orderId, approved, comment) => request.post(`/order/refund/process/${orderId}`, null, { params: { approved, comment } }),
  getStats: () => request.get('/order/stats')
}
