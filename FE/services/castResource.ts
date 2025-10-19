import api from './commonRequestServices'
import Cookies from 'js-cookie'
import API from './commonRequestServices'

const castApi = {
  fetchCastList: (params: any) => {
    const subdomain = Cookies.get('host') ?? ''
    const xsrfToken1 = Cookies.get('XSRF-TOKEN') ?? ''
    const { paramSearch } = params
    const sessionToken = Cookies.get('SESSION') ?? ''
    const authCookie = `XSRF-TOKEN=${xsrfToken1}; SESSION=${sessionToken}`
    
    const response = api.post('/client/api/home/search', JSON.stringify(paramSearch), {
      headers: {
        cookie: authCookie,
        'X-XSRF-TOKEN': xsrfToken1,
        host: subdomain,
        'Content-Type': 'application/json',
      },
    })
    return response
  },

  fetchCastData: (params: any) => {
    const subdomain = Cookies.get('host') ?? ''
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    const response = api.post('/home/search', JSON.stringify(params), {
      headers: {
        cookie: authCookie,
        'X-XSRF-TOKEN': xsrfToken,
        host: subdomain,
        'Content-Type': 'application/json',
      },
    })
    return response
  },

  getProfileSnsData: async (profileCode: any) => {
    const subdomain = Cookies.get('host') ?? ''
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    try {
      const res = await API({
        method: 'GET',
        url: `/profile/api/sns?profileCode=${profileCode}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return res
    } catch (err) {
      return err
    }
  }
}

export default castApi
