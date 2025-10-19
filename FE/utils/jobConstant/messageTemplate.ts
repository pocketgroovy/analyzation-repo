export const templateType: any = {
  1: '最終確認用（検討中用）',
  2: '合格者への連絡（撮影案件など）',
  3: '合格者への連絡（SNS投稿案件など）',
  4: 'オーディションのご案内（決済後送信用）',
  5: '不合格にする時（検討中）',
}

export const getMessageTemplate = function (tempNo: string, jobName: string, castName: any) {
  if (tempNo == '1') {
    var template1 = ''
    template1 += '★☆★ご返信ください★☆★\n\n';
    if (castName) {
      template1 += castName + 'さん\n\n'
    }
    template1 +=
      'この度は、' +
      jobName +
      'へご応募いただきまして誠にありがとうございます。\n' +
      'さて、お送りいただいた内容をもとに選考をさせていただいており、現在最終選考に残っています。\n\n'
    template1 +=
      'スケジュール等に問題ないか改めてご確認したくメッセージ致しました。\n' +
      'こちらのメッセージをご確認いただけましたら、ご参加の意思を必ずご返信ください。\n' +
      '（※参加OKの方の中から最終選考となりますので、起用をお約束するものではございません）\n' +
      'ご返信後は選考結果が出るまで引き続きお待ちください。\n\n' +
      '【返信期限：◯月◯日（◯）まで】\n\n' +
      '───────────────\n' +
      '▼詳細\n' +
      '───────────────\n' +
      '◆日程：◯月◯日（◯）\n' +
      '◆稼働時間：◯◯：◯◯～◯◯：◯◯\n' +
      '◆集合場所：\n' +
      '◆集合時間：\n' +
      '◆お仕事場所：◯◯◯◯◯◯◯◯◯◯\n\n' +
      '◆持ち物、服装指定\n' +
      '・\n' +
      '・\n\n' +
      '◆ヘアスタイルやメイクの注意点\n' +
      '・\n' +
      '・\n' +
      '───────────────\n\n' +
      'こちらのメッセージをご確認いただけましたら、ご参加の意思を必ずご返信ください。\n\n' +
      '宜しくお願い致します。'
    return template1
  }

  if (tempNo == '2') {
    var template2 = '★☆★ご返信ください★☆★\n\n'
    if (castName) {
      template2 += castName + 'さん\n\n'
    }
    template2 +=
      'この度は、' +
      jobName +
      'へご応募いただきまして誠にありがとうございます。\n' +
      'さて、お送りいただいた内容をもとに選考をさせていただいた結果、'
    if (castName) {
      template2 += castName + 'さんは'
    }
    template2 +=
      '【合格】となりました。\n' +
      'おめでとうございます！\n\n' +
      '※当日は遅刻・欠席はNGです。\n' +
      '※体調管理等、よろしくお願いいたします。\n\n' +
      'こちらのメッセージをご確認いただけましたら、「了解」の旨返信をお願いします。\n' +
      'ご質問がある場合はお気軽にメッセージをお送りください。\n\n' +
      '宜しくお願い致します。'
    return template2
  }

  if (tempNo == '3') {
    var template3 =
      '。:*:★。:*:★───────────\n\n' +
      '投稿が完了したら投稿したInstagramの投稿URLをご返信ください。\n' +
      '【投稿＆返信期限：◯月◯日（◯）まで】\n' +
      '────────────★:*:。★:*:。\n\n'
    if (castName) {
      template3 += castName + 'さん\n\n'
    }
    template3 +=
      'この度は、' +
      jobName +
      'へご応募いただきまして誠にありがとうございます。\n' +
      'さて、お送りいただいた内容をもとに選考をさせていただいた結果、'
    if (castName) {
      template3 += castName + 'さんは'
    }
    template3 +=
      '【合格】となりました。\n' +
      'おめでとうございます！\n\n' +
      '───────────────\n' +
      '▼投稿について\n' +
      '───────────────\n' +
      '●投稿＆投稿報告期間＜重要＞\n' +
      '◯月◯日〜◯月◯日まで\n\n' +
      '●投稿内容\n' +
      '◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯\n\n' +
      '●投稿回数\n' +
      '◯回\n\n' +
      '●投稿写真について\n' +
      '◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯\n\n' +
      '●必須ハッシュタグ\n' +
      '#◯◯◯◯ #◯◯◯◯ #◯◯◯◯\n\n' +
      '●禁止事項＜重要＞\n' +
      '◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯\n\n' +
      '●注意事項＜重要＞\n' +
      '◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯◯\n\n' +
      '●投稿が完了したら\n' +
      '投稿したInstagramの投稿URLをご返信ください。\n' +
      '＜Instagram投稿URLの確認方法＞\n' +
      '■iPhoneの方\n' +
      '投稿した写真右上の【・・・】をクリック→シェアする→リンクをコピー\n\n' +
      '■Androidの方\n' +
      '投稿した写真の【・・・】をクリック→URLをコピー\n\n' +
      '───────────────\n\n' +
      'ご質問がある場合はお気軽にメッセージをお送りください。\n' +
      'それでは最後まで宜しくお願い致します。'
    return template3
  }

  if (tempNo == '4') {
    var template4 = '＜オーディションのご案内（要返信）＞\n\n'
    if (castName) {
      template4 += castName + 'さん\n\n'
    }
    template4 +=
      'この度は、' +
      jobName +
      'へご応募いただきまして誠にありがとうございます。\n' +
      'さて、お送りいただいた内容をもとに1次選考をさせていただいた結果、'
    if (castName) {
      template4 += castName + 'さんには'
    }
    template4 +=
      'ぜひオーディションにお越しいただきたくご案内いたします。\n\n' +
      'つきましては、オーディションの調整をさせていただきたいと思いますので、\n' +
      '以下の候補からご都合のよろしい日時をご返信下さい。\n' +
      '【返信期限：◯月◯日（◯）まで】\n\n' +
      '●候補日①：◯月◯日（◯）　◯◯：◯◯～\n' +
      '●候補日②：◯月◯日（◯）　◯◯：◯◯～\n' +
      '●候補日③：◯月◯日（◯）　◯◯：◯◯～\n\n' +
      'もしご都合が合わないようでしたら、ご希望日時を2〜3いただければ再度調整させていただきます。\n' +
      'それでは、ご連絡お待ちしております。\n' +
      'よろしくお願いいたします。'
    return template4
  }

  if (tempNo == '5') {
    var template5 = ''
    if (castName) {
      template5 += castName + 'さん\n\n'
    }
    template5 +=
      'この度は、' +
      jobName +
      'へご応募いただきまして誠にありがとうございました。\n' +
      '最終選考の結果今回は残念ながら起用のお見送りとなりましたので、ステータスを【不合格】に変更いたします。\n' +
      'またのご応募を心よりお待ちしております。'
    return template5
  }
}

export const replaceURLs = function replaceURLs(message: string) {
  if (!message) {
    return ''
  }

  let urlRegex = /(((https?:\/\/)|(http\.))[^\s]+)/g
  return message.replace(urlRegex, function (url) {
    if (url.includes('[/link]')) {
      return url
    }
    return '[link]' + url + '[/link]'
  })
}

export const generateRandomString = function (length = 8) {
  const cand = 'abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789'

  let generated = ''
  for (let i = 0; i < length; i++) {
    generated += cand[Math.floor(Math.random() * cand.length)]
  }
  return generated
}
