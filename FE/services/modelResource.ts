import api from './commonRequestServices'

const modelResourceApi = {
  fetchCountAdminPaymentRecord: async (config: any) => {
    try {
      const response = await api.get('cast/api/payment/receipt', { headers: config })
      return response
    } catch (error) {
      return null
    }
  },
  fetchAuth: async (config: any) => {
    try {
      const response = await api.get('/cast/api/auth', { headers: config })

      return response
    } catch (error) {
      return null
    }
  },
  fetchCheckJobCancel: async (config: any, jobId: any) => {
    try {
      const response = await api.get(`/cast/api/job/cancel/check/${jobId}`, {
        headers: config,
      })

      return response?.data
    } catch (err) {
      return null
    }
  },
}

export default modelResourceApi
