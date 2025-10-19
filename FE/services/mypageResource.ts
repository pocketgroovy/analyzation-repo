import api from './commonRequestServices'
const myPageApi = {
  fetchMyPageData: async (config: any) => {
    try {
      const response = await api.get('/cast/api/mypage', { headers: config })
      return response
    } catch (error) {
      return null
    }
  },

  fetchProfileData: async (config: any) => {
    try {
      const response = await api.get('/cast/api/mypage/profile', { headers: config })
      return response
    } catch (error) {
      return null
    }
  },

  getbankResource: async (config: any) => {
    try {
      const response = await api.get('/cast/api/has_bank', { headers: config })
      return response
    } catch (error) {
      return null
    }
  },
  getBanks: async (config: any, params?: any) => {
    try {
      if (config.host === 'localhost:3000') {
        return {
          data: [
            {
              code: '0482',
              name: 'アイエヌジー バンク エヌ・ヴィ',
            },
            {
              code: '1206',
              name: 'アイオー信用金庫',
            },
            {
              code: '7316',
              name: '相生市農業協同組合',
            },
            {
              code: '6466',
              name: 'あいち尾東農業協同組合',
            },
            {
              code: '6514',
              name: 'あいち海部農業協同組合',
            },
            {
              code: '6470',
              name: '愛知北農業協同組合',
            },
            {
              code: '0542',
              name: '愛知銀行',
            },
            {
              code: '2447',
              name: '愛知県医師信用組合',
            },
            {
              code: '2446',
              name: '愛知県医療信用組合',
            },
            {
              code: '2443',
              name: '愛知県警察信用組合',
            },
            {
              code: '3022',
              name: '愛知県信用農業協同組合連合会',
            },
            {
              code: '2451',
              name: '愛知県中央信用組合',
            },
            {
              code: '2442',
              name: '愛知商銀信用組合',
            },
            {
              code: '1550',
              name: '愛知信用金庫',
            },
            {
              code: '6531',
              name: 'あいち知多農業協同組合',
            },
            {
              code: '6552',
              name: 'あいち中央農業協同組合',
            },
            {
              code: '6582',
              name: 'あいち豊田農業協同組合',
            },
            {
              code: '6483',
              name: '愛知西農業協同組合',
            },
            {
              code: '6591',
              name: '愛知東農業協同組合',
            },
            {
              code: '6572',
              name: 'あいち三河農業協同組合',
            },
          ],
          metadata: {
            pageNumber: 1,
            pageSize: 20,
            total: 41,
          },
        }
      }
      const response = await api.get('/cast/api/banks', { headers: config, params })
      return response?.data
    } catch (error) {
      console.log(error)
      return null
    }
  },
  getBranches: async (config: any, params?: any) => {
    try {
      if (config.host === 'localhost:3000') {
        return {
          data: [
            {
              branchCode: '019',
              branchName: 'TBSハウジング支店',
              bankName: 'アイオー信用金庫',
              bankCode: '1206',
            },
            {
              branchCode: '011',
              branchName: '赤堀支店',
              bankName: 'アイオー信用金庫',
              bankCode: '1206',
            },
          ],
          metadata: {
            pageNumber: 1,
            pageSize: 20,
            total: 20,
          },
        }
      }
      const response = await api.get('/cast/api/branches', { headers: config, params })
      return response?.data
    } catch (error) {
      console.log(error)
      return null
    }
  },
}

export default myPageApi
