import api from './commonRequestServices'

const offerTypeApi = {
  fetchDataCast: async (config: any) => {
    try {
      const response = await api.get('/cast/api/offer-type-list', { headers: config })
      return response
    } catch (error) {
      return null
    }
  }
  
}

export default offerTypeApi
