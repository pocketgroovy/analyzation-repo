import { NextApiRequest, NextApiResponse } from 'next'
import api from '../../../services/commonRequestServices'

const handler = async (req: NextApiRequest, res: NextApiResponse) => {
  const { id, status, xsrfToken, cookie } = JSON.parse(req.body)

  const host = req.headers['host'] ?? ''

  const response: any = await api.get(`/cast/api/acknowledgment/${id}?status=${status}`, {
    headers: { host, 'X-HOST': host, 'x-xsrf-token': xsrfToken, cookie },
  })

  return res.status(response.status).json(response.data)
}
export default handler
