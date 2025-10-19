import { NextApiRequest, NextApiResponse } from 'next'
import api from '../../../services/commonRequestServices'

const handler = async (req: NextApiRequest, res: NextApiResponse) => {
  const { jobId, jobType, xsrfToken, cookie } = req.body

  const host = req.headers['host'] ?? ''

  console.log({ jobId, jobType, xsrfToken, cookie })

  console.log(`/cast/api/message/detail/${jobId}/${jobType}`)

  const response: any = await api.get(`/cast/api/message/detail/${jobId}/${jobType}`, {
    headers: { host, 'X-HOST': host, 'x-xsrf-token': xsrfToken, cookie },
  })

  return res.status(response.status).json(response.data)
}

export default handler
