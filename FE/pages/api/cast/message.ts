import { NextApiRequest, NextApiResponse } from 'next'
import api from '../../../services/commonRequestServices'

const handler = async (req: NextApiRequest, res: NextApiResponse) => {
  const { xsrfToken, cookie } = req.body

  const host = req.headers['host'] ?? ''
  //  host, 'X-HOST': host
  const response: any = await api.get('/cast/api/message', { headers: { 'X-XSRF-TOKEN': xsrfToken, cookie } })

  return res.status(response.status).json(response.data)
}

export default handler
