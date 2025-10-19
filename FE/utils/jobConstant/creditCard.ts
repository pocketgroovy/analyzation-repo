export const checkCreditCardBrand = function (number: any) {
  const visa = /^4[0-9]{12}(?:[0-9]{3})?$/
  const master = /^5[1-5][0-9]{14}$/
  const amex = /^3[47][0-9]{13}$/
  const diners = /^3(?:0[0-5]|[68][0-9])[0-9]{11}$/
  const jcb = /^(?:2131|1800|35\d{3})\d{11}$/

  if (visa.test(number)) {
    return 'VISA'
  } else if (master.test(number)) {
    return 'MasterCard'
  } else if (amex.test(number)) {
    return 'AMEX'
  } else if (diners.test(number)) {
    return 'DinersClub'
  } else if (jcb.test(number)) {
    return 'JCB'
  } else {
    return 'その他'
  }
}
