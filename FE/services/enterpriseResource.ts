import api from './commonRequestServices'

const enterpriseResource = {
  getPaymentDetail: async (params: { config: any; jobId: string; modelId: string }) => {
    try {
      const { config, ...restParams } = params
      const response = await api.get('/enterprise/api/payment-detail', {
        headers: config,
        params: restParams,
      })
      return response.data
    } catch (error) {
      console.log(error)
      throw error
    }
  },
}

export default enterpriseResource
