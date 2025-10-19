import API from './commonRequestServices'
import { NextApiRequest, NextApiResponse } from 'next'
import Cookies from 'js-cookie'
import { CancelRequestBody } from '../pages/client/settlement/cancel'

const clientResource: any = {
  getProfileById: async ({ profileId }: any) => {
    try {
      const res = await API({
        method: 'GET',
        url: `/profile/${profileId}`,
      })

      return res
    } catch (err) {
      return err
    }
  },
  getAllProfile: async () => {
    try {
      const res = await API({
        method: 'GET',
        url: `/profile`,
      })

      return res
    } catch (err) {
      return err
    }
  },
  getCastCount: async (subdomain: any) => {
    try {
      const res = await API({
        method: 'GET',
        url: `/api/cast/castCount`,
        headers: {
          'X-HOST': subdomain,
          host: subdomain,
        },
      })

      return res
    } catch (err) {
      return err
    }
  },
  getAllCastCount: async (subdomain: any) => {
    try {
      const res = await API({
        method: 'GET',
        url: `/api/cast/allCastCount`,
        headers: {
          'X-HOST': subdomain,
          host: subdomain,
        },
      })

      return res
    } catch (err) {
      return err
    }
  },
  getCastByTagId: async (tagId: any, subdomain: any) => {
    try {
      const res = await API({
        method: 'GET',
        url: `/api/cast/${tagId}`,
        headers: {
          'X-HOST': subdomain,
          host: subdomain,
        },
      })

      return res
    } catch (err) {
      return err
    }
  },
  getAgent: async (code: any, subdomain: any) => {
    try {
      const res = await API({
        method: 'GET',
        url: `/api/agent/${code}`,
        headers: {
          'X-HOST': subdomain,
          host: subdomain,
        },
      })

      return res
    } catch (err) {
      return err
    }
  },
  getUserById: async ({ profileId, req }: any) => {
    const xsrfToken = req.cookies['XSRF-TOKEN'] ?? ''
    const sessionToken = req.cookies['SESSION'] ?? ''
    const subdomain = req.headers['host'] ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    try {
      const response = await API({
        method: 'GET',
        url: `profile/api/${profileId}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return response
    } catch (err) {
      return err
    }
  },
  getJobById: async ({ jobId, req }: any) => {
    const xsrfToken = req.cookies['XSRF-TOKEN'] ?? ''
    const sessionToken = req.cookies['SESSION'] ?? ''
    const subdomain = req.headers['host'] ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    try {
      const response = await API({
        method: 'GET',
        url: `/client/api/job/${jobId}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return response
    } catch (err) {
      return err
    }
  },

  getOfferTypeList: async ({ req }: any) => {
    const xsrfToken = req.cookies['XSRF-TOKEN'] ?? ''
    const sessionToken = req.cookies['SESSION'] ?? ''
    const subdomain = req.headers['host'] ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    try {
      const response = await API({
        method: 'GET',
        url: '/client/api/offer-type-list',
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return response
    } catch (err) {
      return null
    }
  },

  getPaymentValue: async ({ req }: any) => {
    const xsrfToken = req.cookies['XSRF-TOKEN'] ?? ''
    const sessionToken = req.cookies['SESSION'] ?? ''
    const subdomain = req.headers['host'] ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    try {
      const response = await API({
        method: 'GET',
        url: '/client/api/payment-value',
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return response
    } catch (err) {
      return null
    }
  },

  getCastRecommendDetail: async (castId: number, jobId: number) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    try {
      const response = await API({
        method: 'GET',
        url: `/client/api/cast-recommend/getCastRecommendDetail?jobId=${jobId}&modelId=${castId}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return response
    } catch (err) {
      return null
    }
  },

  jobSubscriberSendAllMessage: async (sendMessageData: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    try {
      const response = await API({
        method: 'POST',
        url: `/client/api/job/broadcast/${sendMessageData.id}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
        data: sendMessageData,
      })

      return response
    } catch (err) {
      return err
    }
  },

  getCaluculateJob: async (id: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    try {
      const response = await API({
        method: 'GET',
        url: `/settlement-order/api/jobs/${id}/calculate`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return response
    } catch (err) {
      return err
    }
  },

  getCaluculateOffer: async (id: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    try {
      const response = await API({
        method: 'GET',
        url: `/settlement-order/api/offers/${id}/calculate`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return response
    } catch (err) {
      return err
    }
  },

  pay: async (jobId: any, credit: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    try {
      const response = await API({
        method: 'POST',
        url: '/settlement-order/api/pay',
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
        data: {
          credit: credit,
          jobId: jobId,
        },
      })

      return response
    } catch (err) {
      return err
    }
  },

  createCastRecommendDetail: async ( jobId: number, castId: number) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    var formData = new FormData()
    formData.append('jobId', jobId + '')
    formData.append('modelId', castId + '')
    try {
      const response = await API({
        method: 'POST',
        url: '/client/api/cast-recommend/createOfferRecommend',
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
        data: formData,
      })
      return response
    } catch (err) {
      return null
    }
  },

  createRecommendOffer: async ( jobId: number, castId: number) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    var formData = new FormData()
    formData.append('jobId', jobId + '')
    formData.append('modelId', castId + '')
    try {
      const response = await API({
        method: 'POST',
        url: '/client/api/cast-recommend/new-job',
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
        data: formData,
      })
      return response
    } catch (err) {
      return null
    }
  },

  getProposal: async (jobId: number, modelId: number) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''
    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    try {
      const response = await API({
        method: 'GET',
        url: `/client/api/cast-recommend/sendProposal?jobId=${jobId}&modelId=${modelId}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })
      return response
    } catch (err) {
      return null
    }
  },

  postProposal: async (jobId: number, modelId: number, reason: number, detail: string) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''
    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    const response = API.post(
      `/client/api/cast-recommend/sendProposal?jobId=${jobId}&modelId=${modelId}`,
      JSON.stringify({ reasonSendingProposal: reason, detailedReason: detail }),
      {
        headers: {
          cookie: authCookie,
          'X-XSRF-TOKEN': xsrfToken,
          host: subdomain,
          'Content-Type': 'application/json',
        },
      }
    )
    return response
  },

  updateModelLike: async (modelIds: any, statusValuea: number) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    try {
      const response = await API({
        method: 'PUT',
        url: `/client/api/model-like?modelIds=${modelIds}&status=${statusValuea}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return response
    } catch (err) {
      return null
    }
  },

  updateStatusListJob: async (id: any, data: any) => {
    try {
      const response = await API({
        method: 'POST',
        url: `/client/api/job/status-selection/${id}`,
        data: data,
      })

      return response
    } catch (err) {
      return null
    }
  },

  updateStatusJob: async (id: any, data: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    try {
      const response = await API({
        method: 'POST',
        url: `/client/api/subscriber/${id}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
        data: data,
      })

      return response
    } catch (err) {
      return null
    }
  },

  changeOfferStatus: async (id: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    try {
      const response = await API({
        method: 'POST',
        url: `/client/api/offer/${id}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return response
    } catch (err) {
      return null
    }
  },

  disableNotification: async (offerId: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    try {
      const response = await API({
        method: 'POST',
        url: `/client/api/offer/reject/notification/off?offerId=${offerId}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return response
    } catch (err) {
      return null
    }
  },

  updateCandidateFlag: async (updatesubscribers: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    var formData = new FormData()

    var type = 'application/json'
    formData.append('subscribers', new Blob([JSON.stringify(updatesubscribers)], { type: type }))
    try {
      const response = await API({
        method: 'PUT',
        url: '/client/api/subscriber/update/candidateFlag',
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
        data: formData,
      })

      return response
    } catch (err) {
      return null
    }
  },

  getMesssage: async (subscriberId: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    try {
      const response = await API({
        method: 'GET',
        url: `/client/api/message/${subscriberId}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return response
    } catch (err) {
      return err
    }
  },

  extension: async (job: any, id: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    let formData = new FormData()

    let editData = job

    ;['mainImg', 'img1', 'img2', 'img3'].forEach(function (imageName) {
      if (job[imageName]) {
        if (Array.isArray(job[imageName])) {
          formData.append('file', job[imageName][0])
        } else {
          formData.append('file', new Blob([JSON.stringify(job[imageName])], { type: 'application/json' }))
        }
      } else {
        formData.append('file', new Blob([JSON.stringify(null)], { type: 'application/json' }))
      }
      delete editData[imageName]
    })

    formData.append('job', new Blob([JSON.stringify(editData)], { type: 'application/json' }))
    try {
      const response = await API({
        method: 'POST',
        url: `/client/api/job/extension/${id}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
        data: formData,
      })

      return response
    } catch (err) {
      return err
    }
  },

  getOfferMesssage: async (subscriberId: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    try {
      const response = await API({
        method: 'GET',
        url: `/client/api/offer-message/${subscriberId}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return response
    } catch (err) {
      return err
    }
  },

  getIncreaseRemunerationOpenFlag: async (id: any, jobType: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    try {
      const response = await API({
        method: 'GET',
        url: `/client/api/subscriber/isopen/${id}/${jobType}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return response
    } catch (err) {
      return err
    }
  },

  checkCard: async (dataCheckCard: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    try {
      const response = await API({
        method: 'POST',
        url: '/credit/api/check',
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
        data: dataCheckCard,
      })

      return response
    } catch (err) {
      return err
    }
  },

  getPaymentType: async (id: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    try {
      const response = await API({
        method: 'GET',
        url: `/client/api/subscriber/payment/${id}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return response
    } catch (err) {
      return err
    }
  },

  getOfferPaymentType: async (id: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    try {
      const response = await API({
        method: 'GET',
        url: `/client/api/offer/payment/${id}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return response
    } catch (err) {
      return err
    }
  },

  updateFee: async (data: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    var formData = new FormData()
    formData.append('addFee', new Blob([JSON.stringify(data)], { type: 'application/json' }))
    try {
      const response = await API({
        method: 'POST',
        url: `/client/api/subscriber/updatefee/${data.id}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
        data: formData,
      })

      return response
    } catch (err) {
      return err
    }
  },

  updateOfferFee: async (data: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    var formData = new FormData()
    formData.append('addFee', new Blob([JSON.stringify(data)], { type: 'application/json' }))
    try {
      const response = await API({
        method: 'POST',
        url: `/client/api/offer/updatefee/${data.id}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
        data: formData,
      })

      return response
    } catch (err) {
      return err
    }
  },

  updatePayment: async (credit: any, id: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    var formData = new FormData()
    formData.append('credit', new Blob([JSON.stringify(credit)], { type: 'application/json' }))
    try {
      const response = await API({
        method: 'POST',
        url: `/client/api/updatePayment/${id}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
        data: formData,
      })

      return response
    } catch (err) {
      return err
    }
  },

  editJobMessage: async (message: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    var formData = new FormData()
    const { fileName, img, ...messageData } = message
    if (message.file == 'undefined') {
      formData.append('filename', fileName)
      formData.append('message', new Blob([JSON.stringify(messageData)], { type: 'application/json' }))
      return formData
    }
    formData.append('filename', fileName)
    formData.append('file', img)
    formData.append('message', new Blob([JSON.stringify(messageData)], { type: 'application/json' }))
    try {
      const response = await API({
        method: 'POST',
        url: '/client/api/message',
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
        data: formData,
      })

      return response
    } catch (err) {
      return err
    }
  },

  editOfferMessage: async (message: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    var formData = new FormData()
    const { fileName, img, ...messageData } = message
    if (message.file == 'undefined') {
      formData.append('filename', fileName)
      formData.append('message', new Blob([JSON.stringify(messageData)], { type: 'application/json' }))
      return formData
    }
    formData.append('filename', fileName)
    formData.append('file', img)
    formData.append('message', new Blob([JSON.stringify(messageData)], { type: 'application/json' }))

    try {
      const response = await API({
        method: 'POST',
        url: '/client/api/offer-message',
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
        data: formData,
      })

      return response
    } catch (err) {
      return err
    }
  },

  getUpdateCaluculateJob: async (id: any, messageId: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    try {
      const response = await API({
        method: 'POST',
        url: `/settlement-order/api/updatejobs/${id}/calculate/${messageId}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
        data: {
          id: id,
          messageId: messageId,
        },
      })

      return response
    } catch (err) {
      return null
    }
  },

  getUpdateCaluculateOffer: async (id: any, messageId: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    try {
      const response = await API({
        method: 'POST',
        url: `/settlement-order/api/updateoffers/${id}/calculate/${messageId}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return response
    } catch (err) {
      return null
    }
  },

  getClientInfo: async (authCookie: any, subdomain: any) => {
    try {
      const response = await API({
        method: 'GET',
        url: '/client/api/client-header-info',
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return response
    } catch (err) {
      return null
    }
  },
  isLogin: async (authCookie: any, subdomain: any) => {
    try {
      const response = await API({
        method: 'GET',
        url: '/api/is-login',
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return response
    } catch (err) {
      return null
    }
  },
  getCastgenreList: async (subdomain: any) => {
    try {
      const response = await API({
        method: 'GET',
        url: '/client/api/client/castgenreList',
        headers: {
          'X-HOST': subdomain,
          host: subdomain,
        },
      })

      return response
    } catch (err) {
      return null
    }
  },
  getSettlementData: async (endcodeKey: string, config: any) => {
    try {
      const response = await API.get(`/client/api/settlement/detail/${endcodeKey}`, {
        headers: config,
      })
      return response
    } catch (error) {
      return null
    }
  },
  getCastData: async (jobId: string, config: any) => {
    try {
      const response = await API.get(`/client/api/job/cancel/${jobId}`, {
        headers: config,
      })
      return response
    } catch (error) {
      return null
    }
  },
  postCancelCast: (data: CancelRequestBody, config: any) => {
    const response = API.post(`/client/api/job/cancel`, data, {
      headers: config,
    })
    return response
  },
  getCheckJobCancelCast: async (jobId: any, modelId: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    try {
      const response = await API({
        method: 'GET',
        url: `/client/api/job/cancel/check?jobId=${jobId}&modelId=${modelId}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return response.data
    } catch (err) {
      return err
    }
  },

  getCsrfToken: async () => {
    try {
      const response = await API({
        method: 'GET',
        url: '/login/api/csrf-token',
      })
      return response
    } catch (err) {
      return null
    }
  },

  postLogin: async (email: any, password: any, csrf: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    var formData = new FormData()
    formData.append('email', email)
    formData.append('password', password)
    formData.append('csrf', csrf)
    try {
      const response = await API({
        method: 'POST',
        url: '/login/api/client',
        headers: {
          cookie: authCookie,
          'X-HOST': subdomain,
          host: subdomain,
        },
        data: formData,
      })
      return response
    } catch (err) {
      return null
    }
  },

  postAllianceLogin: async (email: any, password: any, csrf: any, subdomain: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    var formData = new FormData()

    formData.append('email', email)
    formData.append('password', password)
    formData.append('csrf', csrf)
    formData.append('subdomain', subdomain)
    try {
      const response = await API({
        method: 'POST',
        url: '/login/api/alliance',
        headers: {
          cookie: authCookie,
          'X-HOST': subdomain,
          host: subdomain,
        },
        data: formData,
      })
      return response
    } catch (err) {
      return null
    }
  },

  likeModel: async (modelId: any, status: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    try {
      let response = await fetch('/api/model', {
        method: 'POST',
        body: JSON.stringify({ modelId: modelId, status: status, xsrfToken, sessionToken }),
      })
      return response
    } catch (err) {
      return err
    }
  },

  getSnsLabel: async (profileCode: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    try {
      const response = await API({
        method: 'GET',
        url: `/client/api/sns/label?profileCode=${profileCode}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return response.data
    } catch (err) {
      return err
    }
  },
}

export default clientResource
