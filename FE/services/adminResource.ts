import API from './commonRequestServices'
import { NextApiRequest, NextApiResponse } from 'next'
import Cookies from 'js-cookie'

const adminResource: any = {
  isLogin: async (authCookie: any, subdomain: any) => {
    try {
      const response = await API({
        method: 'GET',
        url: '/calculator/api/is-login',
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

  getCastCount: async (xsrfToken: any) => {
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    try {
      const res = await API({
        method: 'GET',
        url: `/api/cast/castCount`,
        headers: {
          'XSRF-TOKEN': xsrfToken,
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return res
    } catch (err) {
      return err
    }
  },

  getSearchWikiResult: async (name: any, isGroup: any, authCookie: any, subdomain: any) => {
    const _name = encodeURI(name?.trim())
    try {
      const res = await API({
        method: 'POST',
        url: `/calculator/api/wiki/search?castName=${_name}&isGroup=${isGroup}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return res
    } catch (err) {
      return err
    }
  },

  wikiAccept: async (googleSearchCastId: any, profileCode: any, wikiUrl: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
    let url = `/calculator/api/wiki/accept?googleSearchCastId=${googleSearchCastId}&wikiUrl=${wikiUrl}`
    if (profileCode && profileCode != 'null' && profileCode != 'undefined') {
      url += `&profileCode=${profileCode}`
    }

    try {
      const res = await API({
        method: 'POST',
        url: url,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return res
    } catch (err) {
      return err
    }
  },

  getCastRank: async (ggId: any, wkId: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    try {
      const res = await API({
        method: 'GET',
        url: `/calculator/api/cast/rank?ggId=${ggId}&wkId=${wkId}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return res
    } catch (err) {
      return err
    }
  },

  castUpdate: async (request: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    try {
      const res = await API({
        method: 'POST',
        url: '/calculator/api/wiki/cast-update',
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
        data: request,
      })

      return res
    } catch (err) {
      return err
    }
  },

  getListGenre: async () => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    try {
      const res = await API({
        method: 'GET',
        url: '/calculator/api/genre-score/list',
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return res
    } catch (err) {
      return err
    }
  },

  getConstraintTime: async () => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    try {
      const res = await API({
        method: 'GET',
        url: '/calculator/api/constain/constraint-time',
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return res
    } catch (err) {
      return err
    }
  },

  getAmountTravelList: async () => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    try {
      const res = await API({
        method: 'GET',
        url: '/calculator/api/constain/amount-of-travel-list',
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return res
    } catch (err) {
      return err
    }
  },

  getConstraintTimeUseImage: async () => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    try {
      const res = await API({
        method: 'GET',
        url: '/calculator/api/constain/constraint-time-use-image',
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return res
    } catch (err) {
      return err
    }
  },

  getOperatingTime: async () => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    try {
      const res = await API({
        method: 'GET',
        url: '/calculator/api/constain/operating-time',
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return res
    } catch (err) {
      return err
    }
  },

  getImagePromote: async () => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    try {
      const res = await API({
        method: 'GET',
        url: '/calculator/api/constain/option-use-image-promote-event',
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return res
    } catch (err) {
      return err
    }
  },

  getNumberPostSNS: async () => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    try {
      const res = await API({
        method: 'GET',
        url: '/calculator/api/constain/number-of-posts-on-sns',
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return res
    } catch (err) {
      return err
    }
  },

  getSecondaryUseSNS: async () => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    try {
      const res = await API({
        method: 'GET',
        url: '/calculator/api/constain/secondary-use-sns',
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return res
    } catch (err) {
      return err
    }
  },

  getOfferEventResult: async (
    constraintTimeId: any,
    placeOfEventId: any,
    amountOfTravelId: any,
    mediaAttractionId: any,
    optionUseImageId: any,
    ggId: any,
    wkId: any
  ) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    let url = `/calculator/api/remuneration/offer-event?constraintTimeId=${constraintTimeId}&placeOfEventId=${placeOfEventId}&mediaAttractionId=${mediaAttractionId}&optionUseImageId=${optionUseImageId}&ggId=${ggId}&wkId=${wkId}`
    url += placeOfEventId == 2 ? `&amountOfTravelId=${amountOfTravelId}` : ''

    try {
      const res = await API({
        method: 'GET',
        url: url,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return res
    } catch (err) {
      return err
    }
  },

  getOfferAgreementResult: async (
    constraintTimeUseImageId: any,
    monopolisticCompetitionId: any,
    scopeOfUseId: any,
    operatingTimeId: any,
    ggId: any,
    wkId: any
  ) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    try {
      const res = await API({
        method: 'GET',
        url: `/calculator/api/remuneration/offer-image?constraintTimeUseImageId=${constraintTimeUseImageId}&monopolisticCompetitionId=${monopolisticCompetitionId}&scopeOfUseId=${scopeOfUseId}&operatingTimeId=${operatingTimeId}&ggId=${ggId}&wkId=${wkId}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return res
    } catch (err) {
      return err
    }
  },

  getOfferSNSResult: async (
    wkId: any,
    profileCode: any,
    ggId: any,
    existsInstagram: any,
    existsTwitter: any,
    existsTiktok: any,
    snsOperationId: any,
    secondaryUseSnsId: any,
    numberOfPostsOnSnsId: any
  ) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    let url = `/calculator/api/remuneration/offer-with-instagram-or-twitter?wkId=${wkId}&ggId=${ggId}&existsInstagram=${existsInstagram}&existsTwitter=${existsTwitter}&existsTiktok=${existsTiktok}&snsOperationId=${snsOperationId}&secondaryUseSnsId=${secondaryUseSnsId}&numberOfPostsOnSnsId=${numberOfPostsOnSnsId}`
    url += profileCode ? `&profileCode=${profileCode}` : ''

    try {
      const res = await API({
        method: 'GET',
        url: url,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return res
    } catch (err) {
      return err
    }
  },

  getOfferSNSResultYoutube: async (
    wkId: any,
    profileCode: any,
    ggId: any,
    snsOperationId: any,
    secondaryUseSnsId: any,
    youtubeAvgPlayCountInput: any,
    numberOfPostsOnSnsId: any
  ) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    let url = `/calculator/api/remuneration/offer-with-youtube?wkId=${wkId}&ggId=${ggId}&snsOperationId=${snsOperationId}&secondaryUseSnsId=${secondaryUseSnsId}&numberOfPostsOnSnsId=${numberOfPostsOnSnsId}&youtubeAvgPlayCountInput=${youtubeAvgPlayCountInput}`
    url += profileCode ? `&profileCode=${profileCode}` : ''

    try {
      const res = await API({
        method: 'GET',
        url: url,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return res
    } catch (err) {
      return err
    }
  },

  updateSnsFollower: async (wkId: any, instagramFollower: any, twitterFollower: any) => {
    const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
    const sessionToken = Cookies.get('SESSION') ?? ''
    const subdomain = Cookies.get('host') ?? ''

    const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

    try {
      const res = await API({
        method: 'POST',
        url: `/calculator/api/wiki/updateSnsFollower?wkId=${wkId}&instagramFollower=${instagramFollower}&twitterFollower=${twitterFollower}`,
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return res
    } catch (err) {
      return err
    }
  },

  getSettlementData: async (endcodeKey: string, config: any) => {
    try {
      const response = await API.get(`/admin/api/settlement/detail/${endcodeKey}`, {
        headers: config,
      })
      return response
    } catch (error) {
      return null
    }
  },
  getPaymentDetail: async (params: {
    config: any
    param: {
      jobId: number
      modelId: number
    }
  }) => {
    try {
      const { config, param } = params
      const response = await API.get(`/admin/api/payment-detail`, {
        headers: config,
        params: param,
      })
      return response.data
    } catch (error) {
      throw error
    }
  },
}

export default adminResource
