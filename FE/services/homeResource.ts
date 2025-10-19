import API from './commonRequestServices'
import api from './commonRequestServices'
import Cookies from 'js-cookie'

const homeResource: any = {
  getSearchResult: async (param: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''
    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    try {
      const response = await api.post('/client/api/home/search', JSON.stringify(param), {
        headers: {
          cookie: authCookie,
          // 'X-XSRF-TOKEN': xsrfToken,
          host: subdomain,
          'Content-Type': 'application/json',
        },
      })
      return response
    } catch (err) {
      return null
    }
  },
  getTagCount: async () => {
    try {
      const response = await API({
        method: 'GET',
        url: `/client/api/home/search/count`,
      })
      return response
    } catch (err) {
      return null
    }
  },
  updateModelLike: async (status: any, modelIds: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    try {
      const response = await API({
        method: 'PUT',
        url: `/client/api/model-like?modelIds=${modelIds}&status=${status}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return response
    } catch (err) {
      return null
    }
  },
  getGenreTags: async (authCookie: any, alliance: any) => {
    try {
      const response = await API({
        method: 'GET',
        url: '/home/search/genreTags',
        headers: {
          cookie: authCookie,
          host: alliance,
          'X-HOST': alliance,
        },
      })

      return response
    } catch (err) {
      return null
    }
  },
  getGenreTagsBySubDomain: async (authCookie: any, alliance: any) => {
    try {
      const response = await API({
        method: 'GET',
        url: '/home/search/genreTagsBySubDomain',
        headers: {
          cookie: authCookie,
          host: alliance,
          'X-HOST': alliance,
        },
      })

      return response
    } catch (err) {
      return null
    }
  },
}

export default homeResource
