import _ from 'lodash'
import { NextApiRequest, NextApiResponse } from 'next'
import api from '../../../services/commonRequestServices'

const handler = async (req: NextApiRequest, res: NextApiResponse) => {
  const { messageForm, xsrfToken, cookie } = JSON.parse(req.body)
  const host = req.headers['host'] ?? ''

  const formData = new URLSearchParams()
  if (!_.isEmpty(messageForm)) {
    Object.keys(messageForm).forEach((key: any) => {
      formData.append(`${key}`, messageForm[key])
    })
  }
  console.log('messageForm', { messageForm, xsrfToken, cookie })

  const response: any = await api.post('/cast/api/message', formData, {
    headers: {
      // host, 'X-HOST': host,
      'x-xsrf-token': xsrfToken,
      cookie,
      'Content-Type': 'application/x-www-form-urlencoded',
    },
  })

  return res.status(response.status).json(response.data)
}

export default handler
