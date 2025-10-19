import api from './commonRequestServices'
const castTopApi = {
  fetchMessageList: (params: any) => {
    const { currentPage, totalPage, tabSearch, xsrfToken, cookie, host } = params

    return api.get(`/cast/api/message-light/${currentPage}/${totalPage}?searchType=${tabSearch}`, {
      headers: { 'X-XSRF-TOKEN': xsrfToken, cookie, host, 'X-HOST': host },
    })
  },
  fetchMessageData: (params: any) => {
    const { xsrfToken, cookie, host } = params

    return api.get('/cast/api/message', { headers: { 'X-XSRF-TOKEN': xsrfToken, cookie, host, 'X-HOST': host } })
  },
}

export default castTopApi
