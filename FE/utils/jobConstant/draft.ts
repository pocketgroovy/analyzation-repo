export const convertDateToJp = (timeInput: string) => {
  if (timeInput == '' || timeInput == null || timeInput == undefined) {
    return ''
  }

  let dateTime = timeInput?.split(' ')
  let yearMonthDay = dateTime[0]
  let time = dateTime[1]
  let month = yearMonthDay.split('-')[1]
  let day = yearMonthDay.split('-')[2]
  let hour = time.split(':')[0]
  let minute = time.split(':')[1]

  return `${month}月${day}日 ${hour}:${minute}`
}
