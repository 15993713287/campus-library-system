import request from './request'

/* ---------------- 登录 ---------------- */
export const login = (data) => request.post('/auth/login', data)
export const logout = () => request.post('/auth/logout')

/* ---------------- 图书 ---------------- */
export const getBookPage = (params) => request.get('/book/page', { params })
export const getBook = (id) => request.get(`/book/${id}`)
export const addBook = (data) => request.post('/book', data)
export const updateBook = (data) => request.put('/book', data)
export const deleteBook = (id) => request.delete(`/book/${id}`)
export const getBookOptions = () => request.get('/book/options')
export const getCategories = () => request.get('/book/categories')

/* ---------------- 读者 ---------------- */
export const getReaderPage = (params) => request.get('/reader/page', { params })
export const addReader = (data) => request.post('/reader', data)
export const updateReader = (data) => request.put('/reader', data)
export const deleteReader = (id) => request.delete(`/reader/${id}`)
export const getReaderOptions = () => request.get('/reader/options')

/* ---------------- 借还书 ---------------- */
export const borrowBook = (data) => request.post('/borrow', data)
export const returnBook = (id) => request.post(`/borrow/return/${id}`)
export const getRecordPage = (params) => request.get('/borrow/page', { params })

/* ---------------- 统计 ---------------- */
export const getOverview = () => request.get('/stat/overview')
export const getHotBooks = (limit = 5) => request.get('/stat/hot-books', { params: { limit } })
export const getTrend = (days = 7) => request.get('/stat/trend', { params: { days } })

/* ---------------- 操作日志 ---------------- */
export const getLogPage = (params) => request.get('/log/page', { params })
