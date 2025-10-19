import api from './commonRequestServices'

const castInvoiceResourceApi = {
  postBankAccount: (params: any) => {
    const { config, data } = params

    return api.post('/cast/api/bank-account', data, {
      headers: config,
    })
  },
  getBankAccount: async (config: any) => {
    try {
      const response = await api.get('/cast/api/bank-account', { headers: config })

      return response.data
    } catch (error) {
      return null
    }
  },
  getCastInfo: async (config: any) => {
    try {
      const response = await api.get('/cast/api/info', { headers: config })

      return response.data
    } catch (error) {
      return null
    }
  },

  postTaxCode: async (params: any) => {
    const { config, data } = params
    return api.post('/cast/api/tax-code', data, {
      headers: config,
    })
  },
  getTaxCode: async (params: any) => {
    const { config, data } = params
    const response = await api.get('/cast/api/tax', {
      params: data,
      headers: config,
    })
    return response.data
  },
  getPaymentDetail: async (params: { config: any; jobId: string }) => {
    try {
      const { config, jobId } = params
      const response = await api.get(`/cast/api/payment-detail/${jobId}`, {
        headers: config,
      })
      return response.data
    } catch (error) {
      // return {
      //   jobId: 0,
      //   jobName: 'string',
      //   jobToken: 'string',
      //   jobType: 'string',
      //   subscriberId: 0,
      //   offerId: 0,
      //   clientName: 'string',
      //   clientUrl: 'string',
      //   castFeeRatio: 0,
      //   approvalDate: '2023-07-13',
      //   serviceCastFee: 0,
      //   operationEndDatetime: '2023-07-13',
      //   paymentDueDate: '2023-07-13',
      //   accountHolderName: 'string',
      //   accountHolderNameKana: 'string',
      //   accountNameType: 'PERSONAL',
      //   appearanceFee: 0,
      //   hasTaxCode: true,
      //   remuneration: 0,
      //   serviceFee: 0,
      //   balance: 0,
      //   modelName: 'string',
      //   profileCode: 'string',
      //   inProduction: true,
      //   remunerationId: 0,
      //   addFee: 0,
      //   increaseFlag: true,
      //   increaseCondition: 'string',
      //   updateOrderId: 0,
      //   increaseRemunerations: [
      //     {
      //       remunerationId: 0,
      //       addFee: 0,
      //       increaseFlag: true,
      //       increaseCondition: 'string',
      //       updateOrderId: 0,
      //       remuneration: 0,
      //       serviceFee: 0,
      //       balance: 0,
      //     },
      //   ],
      // }
      throw error
    }
  },
}

export default castInvoiceResourceApi
