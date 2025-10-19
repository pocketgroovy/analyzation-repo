import { put } from 'redux-saga/effects'
import _ from 'lodash'
import api from './commonRequestServices'

const castTopApi = {
  fetchListMessage: (params: any) => {
    const { jobId, jobType, xsrfToken, cookie, host } = params
    return api.get(`/cast/api/message/detail/${jobId}/${jobType}`, {
      headers: { host, 'X-HOST': host, 'x-xsrf-token': xsrfToken, cookie },
    })
  },
  updateAcknowledgment: (params: any) => {
    const { id, status, xsrfToken, cookie, host } = params
    return api.put(`/cast/api/acknowledgment/${id}?status=${status}`, {
      headers: { host, 'X-HOST': host, 'x-xsrf-token': xsrfToken, cookie },
    })
  },
  sendMessage: (params: any) => {
    const { callJob = true, cookie, host, ...data } = params

    const formData = new FormData()
    if (!_.isEmpty(data?.message)) {
      formData.append(`message`, new Blob([JSON.stringify(data?.message)], { type: 'application/json' }) as any)
    }

    if (data?.file) {
      formData.append(`file`, data.file)
    }

    return api.post(callJob ? '/cast/api/message' : '/cast/api/offer-message', formData, {
      headers: {
        host,
        'X-HOST': host,
        // 'x-xsrf-token': xsrfToken,
        cookie,
        'Content-Type': 'application/json',
      },
    })
  },
  fetchDetailJob: (params: any) => {
    const { xsrfToken, cookie, host, id, callJob = true } = params
    return api.get(callJob ? `/cast/api/message/job/${id}` : `/cast/api/message/offer/${id}`, {
      headers: { cookie, 'X-HOST': host, 'x-xsrf-token': xsrfToken },
    })
  },
}

export default castTopApi
