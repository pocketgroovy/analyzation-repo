import { county } from '../themes'
import { differenceInDays, differenceInHours, isBefore, addDays } from 'date-fns';
const BASE_URL = '/'
const FACEBOOK = 'FACEBOOK'
const TWITTER = 'TWITTER'
const LINE = 'LINE'

import moment from 'moment'

const formatShareUrl = (url: string, social: string) => {
  const newUrl = BASE_URL + url

  switch (social) {
    case FACEBOOK:
      return 'https://www.facebook.com/sharer/sharer.php?u=' + newUrl
      break
    case TWITTER:
      return 'https://twitter.com/intent/tweet?url=' + newUrl
      break
    case LINE:
      return ''
      // code block
      break
    default:
      ''
    // code block
  }
}

const formtSilderImageUrl = (url: string) => {
  if (url && url.charAt(0) !== '/') {
    return BASE_URL + url
  }
  return url
}

const formtCountMember = (member: any) => {
  if (!member) return 'なし'
  return member?.toString()?.replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}

const getAge = (dateString: string) => {
  if (dateString == null) return '--- ( --- 歳 )'
  else {
    var today = new Date()
    var birthDate = new Date(dateString)
    var age = today.getFullYear() - birthDate.getFullYear()
    var m = today.getMonth() - birthDate.getMonth()
    if (m < 0 || (m === 0 && today.getDate() < birthDate.getDate())) {
      age--
    }

    return `${dateString} (${age}歳)`
  }
}

const getCountry = (country: any, idCounty: any) => {
  const converId = parseInt(idCounty)
  switch (country) {
    case 'JP':
      if (idCounty) {
        return '日本 ' + county[parseInt(String(converId))]
      } else {
        return '日本'
      }
      break
    case null:
      if (idCounty) {
        return county[parseInt(String(converId))]
      } else {
        return '---'
      }
      break
    default:
      return 'その他 海外'
  }
}

const formatAge = (dateString: string) => {
  if (dateString == null) return null
  else {
    var today = new Date()
    var birthDate = new Date(dateString)
    var age = today.getFullYear() - birthDate.getFullYear()
    var m = today.getMonth() - birthDate.getMonth()
    if (m < 0 || (m === 0 && today.getDate() < birthDate.getDate())) {
      age--
    }

    return `(${age}歳)`
  }
}

const formatDate = (date: any, format: string = 'YYYY/MM/DD HH:mm') => {
  return moment(date).format(format)
}

const formatShortDate = (date: any, format: string = 'YYYY/MM/DD') => {
  var moment = require('moment-timezone')
  if (date == null) return null
  return moment(date).tz('Asia/Tokyo').format(format)
}

const formatBirthdayToJP = (date: any) => {
  if (date == '' || date == null || date == undefined) {
    return ''
  }

  let dateTime = date.split(' ')
  let yearMonthDay = dateTime[0]
  let time = dateTime[1]
  let year = yearMonthDay.split('/')[0]
  let month = yearMonthDay.split('/')[1]
  if (yearMonthDay.split('/')[1][0] == '0') {
    month = yearMonthDay.split('/')[1][1]
  }
  let day = yearMonthDay.split('/')[2]
  if (yearMonthDay.split('/')[2][0] == '0') {
    day = yearMonthDay.split('/')[2][1]
  }

  return `${year}年${month}月${day}日`
}

const adjustCastName = (text: string) => {
  if (text != null) {
    if (text.length > 20) {
      return text?.substring(0, 20) + '...'
    } else {
      return text
    }
  } else {
    return ''
  }
}

const formatAuthToken = (sessionToken: string, xsrfToken: string) => {
  return `SESSION=${sessionToken};XSRF-TOKEN=${xsrfToken}`
}

const formatCurrency = (value: string | number) => value?.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ',')

const formatShortNumber = (value: number) => {
  if (value >= 10000) {
    const result = value / 10000
    const _result = result.toFixed(1)
    const check = _result[_result.length - 1] || '0'

    if (+check > 0) {
      return result.toFixed(1)
    } else {
      return result.toFixed(0)
    }
  }
  return value
}

const changeUrlImageToIcon = (url: string) => {
  if (url && url.indexOf('/model/') >= 0 && url.indexOf('smallImage') < 0) {
    var arrUrl = url.split('/')
    var urlToIcon = ''
    for (var i = 0; i < arrUrl.length; i++) {
      if (i == arrUrl.length - 1) {
        urlToIcon += 'smallImage/' + arrUrl[i]
      } else {
        urlToIcon += arrUrl[i] + '/'
      }
    }
    return urlToIcon
  }
  return url
}

const paddingZero = (num: any, digit: any) => {
  return ('0000' + num).slice(-1 * digit)
}

const calcAge = (date: any) => {
  if (date) {
    var birth = new Date(date) // ここに誕生日を書いてください
    var y2 = paddingZero(birth.getFullYear(), 4)
    var m2 = paddingZero(birth.getMonth() + 1, 2)
    var d2 = paddingZero(birth.getDate(), 2)

    var today = new Date()
    var y1 = paddingZero(today.getFullYear(), 4)
    var m1 = paddingZero(today.getMonth() + 1, 2)
    var d1 = paddingZero(today.getDate(), 2)

    return Math.floor((Number(y1 + m1 + d1) - Number(y2 + m2 + d2)) / 10000) + '歳'
  } else {
    return ''
  }
}

const getExtendWebsiteUrls = (url: string, index: number) => {
  return url.split(',')[index]
}

const getExtendWebsiteFollowerCounts = (followCount: string, index: number) => {
  return parseFloat(followCount.split(',')[index])
}

const getCountExtendWebsites = (url: string) => {
  return url?.split(',').length
}

const endCodeString = (str: string) => {
  const binString = Array.from(new TextEncoder().encode(str), (x) => String.fromCodePoint(x)).join('')
  return window.btoa(binString)
}

const decodeString = (str: string) => {
  return window.atob(str)
}

const formatFloorNumber = (num: number) => {
  return new Intl.NumberFormat('ja-JP').format(Math.floor(num))
}

const countTime = (deadline: any) => {
  const now = new Date();
  const daysDifference = differenceInDays(deadline, now);

  if (daysDifference > 30) {
    return null; // Hidden if more than 30 days
  } else if (daysDifference >= 1) {
    return `残り${daysDifference}日`;
  } else {
    const hoursDifference = differenceInHours(deadline, now);
    return `残り${hoursDifference}時間`;
  }
}
export {
  formatAuthToken,
  formatShareUrl,
  formtSilderImageUrl,
  formtCountMember,
  getAge,
  formatAge,
  getCountry,
  formatDate,
  formatShortDate,
  formatBirthdayToJP,
  adjustCastName,
  formatShortNumber,
  formatCurrency,
  changeUrlImageToIcon,
  paddingZero,
  calcAge,
  getExtendWebsiteUrls,
  getExtendWebsiteFollowerCounts,
  getCountExtendWebsites,
  endCodeString,
  decodeString,
  formatFloorNumber,
  countTime,
}
