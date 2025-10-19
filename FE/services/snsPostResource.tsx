import API from './commonRequestServices'
import { NextApiRequest, NextApiResponse } from 'next'
import Cookies from 'js-cookie'

const snsPostResource: any = {
  getListPostDraft: async (id: number | string, modelId: number | string) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    try {
      const response = await API({
        method: 'GET',
        url: `/sns-post-draft/api/at-first-list?jobId=${id}&modelId=${modelId}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-HOST': subdomain,
        },
      })

      return response
    } catch (err) {
      return null
    }
  },

  getListReport: async (id: number | string, modelId: number | string) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    try {
      const response = await API({
        method: 'GET',
        url: `/sns-post-report/api/at-first-list?jobId=${id}&modelId=${modelId}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-HOST': subdomain,
        },
      })

      return response
    } catch (err) {
      return null
    }
  },

  addPostDraft: async (id: number | string, modelId: number | string) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    try {
      const response = await API({
        method: 'POST',
        url: `/sns-post-draft/api/create-at-first?modelId=${modelId}&jobId=${id}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-HOST': subdomain,
        },
      })

      return response
    } catch (err) {
      return null
    }
  },

  addReport: async (id: number | string, modelId: number | string) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    try {
      const response = await API({
        method: 'POST',
        url: `/sns-post-report/api/create-at-first?modelId=${modelId}&jobId=${id}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-HOST': subdomain,
        },
      })

      return response
    } catch (err) {
      return null
    }
  },

  updateDraftView: async (id: number | string, isView: boolean) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    try {
      const response = await API({
        method: 'GET',
        url: `/sns-post-draft/api/update-view?snsPostDraftId=${id}&isView=${isView}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-HOST': subdomain,
        },
      })

      return response
    } catch (err) {
      return null
    }
  },

  getDetailPostDraft: async (snsPostDraftId: number, id: number, modelId: number) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    try {
      const response = await API({
        method: 'GET',
        url: `/sns-post-draft/api/detail?snsPostDraftId=${snsPostDraftId}&jobId=${id}&modelId=${modelId}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-HOST': subdomain,
        },
      })

      return response
    } catch (err) {
      return null
    }
  },

  getDetailReport: async (snsPostReportId: number, id: number, modelId: number) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    try {
      const response = await API({
        method: 'GET',
        url: `/sns-post-report/api/detail?snsPostReportId=${snsPostReportId}&jobId=${id}&modelId=${modelId}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-HOST': subdomain,
        },
      })

      return response
    } catch (err) {
      return null
    }
  },

  saveImageDraft: async (registrationForm: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    try {
      const response = await API({
        method: 'POST',
        url: '/sns-post-draft/api/update-draft/images',
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-HOST': subdomain,
        },
        data: registrationForm,
      })

      return response
    } catch (err) {
      return null
    }
  },

  saveVideoDraft: async (registrationForm: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    try {
      const response = await API({
        method: 'POST',
        url: '/sns-post-draft/api/update-draft/video',
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-HOST': subdomain,
        },
        data: registrationForm,
      })

      return response
    } catch (err) {
      return null
    }
  },

  saveTextDraft: async (registrationForm: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    try {
      const response = await API({
        method: 'POST',
        url: '/sns-post-draft/api/update-draft/caption',
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-HOST': subdomain,
        },
        data: registrationForm,
      })

      return response
    } catch (err) {
      return null
    }
  },

  saveNoteDraft: async (registrationForm: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    try {
      const response = await API({
        method: 'POST',
        url: '/sns-post-draft/api/update-draft/note',
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-HOST': subdomain,
        },
        data: registrationForm,
      })

      return response
    } catch (err) {
      return null
    }
  },

  deletePostDraft: async (snsPostDraftId: number, id: number, modelId: number) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    try {
      const response = await API({
        method: 'DELETE',
        url: `/sns-post-draft/api/delete-draft?snsPostDraftId=${snsPostDraftId}&jobId=${id}&modelId=${modelId}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-HOST': subdomain,
        },
      })

      return response
    } catch (err) {
      return null
    }
  },

  registerPostDraft: async (snsPostDraftId: number) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    try {
      const response = await API({
        method: 'POST',
        url: `/sns-post-draft/api/register-draft?snsPostDraftId=${snsPostDraftId}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-HOST': subdomain,
        },
      })

      return response
    } catch (err) {
      return null
    }
  },

  registerReport: async (formData: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    try {
      const response = await API({
        method: 'POST',
        url: '/sns-post-report/api/register-report',
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-HOST': subdomain,
        },
        data: formData
      })

      return response
    } catch (err) {
      return null
    }
  },

  registerInsight: async (formData: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    try {
      const response = await API({
        method: 'POST',
        url: '/sns-post-insight/api/register-insight',
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-HOST': subdomain,
          'content-type': 'multipart/form-data',
        },
        data: formData
      })

      return response
    } catch (err) {
      return null
    }
  },

  copyPostDraft: async (snsPostDraftId: number, jobId: number, modelId: number) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    try {
      const response = await API({
        method: 'POST',
        url: `/sns-post-draft/api/copy-draft?snsPostDraftId=${snsPostDraftId}&jobId=${jobId}&modelId=${modelId}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-HOST': subdomain,
        },
      })

      return response
    } catch (err) {
      return null
    }
  },

  fetchListDetailDraft: async (jobId: number, modelId: number) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    try {
      const response = await API({
        method: 'GET',
        url: `/sns-post-draft/api/response-draft-list?jobId=${jobId}&modelId=${modelId}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-HOST': subdomain,
        },
      })

      return response
    } catch (err) {
      return null
    }
  },

  clientResponse: async (data: any, url: string) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    try {
      const response = await API({
        method: 'PUT',
        url: url,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-HOST': subdomain,
        },
        data: data
      })

      return response
    } catch (err) {
      return null
    }
  },
}

export default snsPostResource
