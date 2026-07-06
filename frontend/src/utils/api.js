import axios from 'axios'

const instance = axios.create({
  baseURL: '/api',
  timeout: 10000
})

instance.interceptors.response.use(
  response => {
    if (response.data.code === 200) {
      return response.data.data
    } else {
      return Promise.reject(new Error(response.data.message))
    }
  },
  error => {
    return Promise.reject(error)
  }
)

export const buildingApi = {
  list: (activeOnly = false) => instance.get('/buildings', { params: { activeOnly } }),
  get: (id) => instance.get(`/buildings/${id}`),
  create: (data) => instance.post('/buildings', data),
  update: (id, data) => instance.put(`/buildings/${id}`, data),
  delete: (id) => instance.delete(`/buildings/${id}`),
  activate: (id) => instance.post(`/buildings/${id}/activate`)
}

export const shedApi = {
  list: () => instance.get('/sheds'),
  listByBuilding: (buildingId, activeOnly = false) => 
    instance.get(`/sheds/building/${buildingId}`, { params: { activeOnly } }),
  get: (id) => instance.get(`/sheds/${id}`),
  create: (data) => instance.post('/sheds', data),
  update: (id, data) => instance.put(`/sheds/${id}`, data),
  delete: (id) => instance.delete(`/sheds/${id}`),
  activate: (id) => instance.post(`/sheds/${id}/activate`)
}

export const pileApi = {
  list: () => instance.get('/charging-piles'),
  listByBuilding: (buildingId) => instance.get(`/charging-piles/building/${buildingId}`),
  listByShed: (shedId) => instance.get(`/charging-piles/shed/${shedId}`),
  get: (id) => instance.get(`/charging-piles/${id}`),
  create: (data) => instance.post('/charging-piles', data),
  update: (id, data) => instance.put(`/charging-piles/${id}`, data),
  delete: (id) => instance.delete(`/charging-piles/${id}`),
  activate: (id) => instance.post(`/charging-piles/${id}/activate`)
}

export const classificationApi = {
  get: () => instance.get('/power-classification'),
  update: (data) => instance.put('/power-classification', data),
  clear: () => instance.delete('/power-classification')
}