import { NextApiRequest, NextApiResponse } from 'next'
import api from '../../../services/commonRequestServices'

const handler = async (req: NextApiRequest, res: NextApiResponse) => {
  const { currentPage, totalPage, tabSearch, xsrfToken, cookie } = req.body
  console.log('/cast/api/message-light/', { 'X-XSRF-TOKEN': xsrfToken, cookie })

  const host = req.headers['host'] ?? ''

  const response: any = await api.get(`/cast/api/message-light/${currentPage}/${totalPage}?searchType=${tabSearch}`, {
    headers: { host, 'X-HOST': host, 'X-XSRF-TOKEN': xsrfToken, cookie },
  })

  return res.status(response.status).json(response.data)
}

export default handler
