import { NextApiRequest, NextApiResponse } from 'next'
const handler = async (req: NextApiRequest, res: NextApiResponse) => {
  let params = JSON.parse(req.body)
  const headers = {
    'X-XSRF-TOKEN': params.xsrfToken,
    cookie: req.headers.cookie as string,
    host: req.headers.host as string,
    'X-HOST': req.headers.host as string,
  }

  let response = await fetch(
    `${process.env.BACKEND_API_URL}client/api/model-like?modelIds=${params.modelId}&status=${params.status}`,
    {
      headers,
      method: 'PUT',
    }
  )
  let responseText = await response.text()
  return res.status(response.status).json(responseText)
}

export default handler
