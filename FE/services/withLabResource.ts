import API from './commonRequestServices'
import { NextApiRequest, NextApiResponse } from 'next'
import Cookies from 'js-cookie'

const withLabResource: any = {
  getRegistrationWithLab: async (
    withLabMail: string,
    cloudCastingMail: string,
    profileCode: string,
    firstName: string,
    lastName: string
  ) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    const dataRequest = {
      "externalSystemMail" : withLabMail,
      cloudCastingMail,
      profileCode,
      firstName,
      lastName
    }
    try {
      const response = await API({
        method: 'POST',
        url: '/api/registration/withlab',
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-HOST': subdomain,
        },
        data: dataRequest
      })

      return response
    } catch (err) {
      return null
    }
  },

  getRegistrationAnehime: async (
    anehimeMail: string,
    ccMail: string,
    profileCodeAnehime: string,
    firstNameAnehime: string,
    lastNameAnehime: string
  ) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    const dataRequest = {
      "externalSystemMail" : anehimeMail,
      "cloudCastingMail" : ccMail,
      "profileCode" : profileCodeAnehime,
      "firstName" : firstNameAnehime,
      "lastName" : lastNameAnehime
    }
    try {
      const response = await API({
        method: 'POST',
        url: '/api/registration/anehime',
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-HOST': subdomain,
        },
        data: dataRequest
      })

      return response
    } catch (err) {
      return null
    }
  },
}

export default withLabResource
