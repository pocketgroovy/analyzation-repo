import { conTentType } from 'utils/jobConstant/fileChecker'
import api from './commonRequestServices'

const castSettingApi = {
  getCastSettingMailMagazine: async (authCookie: any) => {
    try {
      const response = await api({
        method: 'GET',
        url: `/cast/api/mail-magazine`,
        headers: {
          cookie: authCookie,
        },
      })

      return response
    } catch (err) {
      return null
    }
  },

  updateCastSettingMailMagazine: async (authCookie: any, mailMagazine: number) => {
    try {
      const response = await api({
        method: 'POST',
        url: `/cast/api/mail-magazine`,
        headers: {
          cookie: authCookie,
        },
        params: {
          mailMagazine: mailMagazine,
        },
      })

      return response
    } catch (err) {
      return null
    }
  },
}
export default castSettingApi
