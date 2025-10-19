import api from './commonRequestServices'
import Cookies from 'js-cookie'
import API from './commonRequestServices'

const castTopApi = {
  fetchDataPage: async (config: any) => {
    try {
      const response = await api.get('cast/api/top', { headers: config })
      return response
    } catch (error) {
      return null
    }
  },
  getProductionIcon: async () => {
    try {
      const response = await api.get('/cast/api/production/icon')
      return response
    } catch (error) {
      return null
    }
  },
  getPublicPopup: async (config: any) => {
    try {
      const res = await api.get('/cast/api/popup_notification_public', { headers: config })
      return res
    } catch (err) {
      return null
    }
  },
  hideNotificationPopup: async (config: any) => {
    try {
      const res = await api.post('/cast/api/popup_notification_hide', { headers: config })
      return res
    } catch (err) {
      return null
    }
  },
}

export default castTopApi
