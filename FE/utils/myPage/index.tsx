export const MenuCastProfItem: any = [
  {
    content: 'トップ',
    href: '/cast/top',
  },
  {
    content: 'マイページ',
    href: '/cast/mypage',
  },
  {
    content: 'ToDo',
    href: '/cast/todo',
  },
  {
    content: 'メッセージ',
    href: '/cast/message',
  },
  {
    content: '出演履歴',
    href: '/cast/history',
  },
  {
    content: 'お知らせ一覧',
    href: '/cast/notice',
  },
  {
    content: '各種設定',
    href: '/cast/setting',
  },
  {
    content: 'ヘルプ・ご利用ガイド',
    href: 'https://cast-guide.cloudcasting.jp/',
    target: '_blank',
  },
  {
    content: 'キャンセルポリシー',
    href: '/cast/cancel-policy',
    target: '_blank',
  },
]

export const birthplaceValue: any = [
  { key: 1, value: '北海道' },
  { key: 2, value: '青森県' },
  { key: 3, value: '岩手県' },
  { key: 4, value: '宮城県' },
  { key: 5, value: '秋田県' },
  { key: 6, value: '山形県' },
  { key: 7, value: '福島県' },
  { key: 8, value: '茨城県' },
  { key: 9, value: '栃木県' },
  { key: 10, value: '群馬県' },
  { key: 11, value: '埼玉県' },
  { key: 12, value: '千葉県' },
  { key: 13, value: '東京都' },
  { key: 14, value: '神奈川県' },
  { key: 15, value: '新潟県' },
  { key: 16, value: '富山県' },
  { key: 17, value: '石川県' },
  { key: 18, value: '福井県' },
  { key: 19, value: '山梨県' },
  { key: 20, value: '長野県' },
  { key: 21, value: '岐阜県' },
  { key: 22, value: '静岡県' },
  { key: 23, value: '愛知県' },
  { key: 24, value: '三重県' },
  { key: 25, value: '滋賀県' },
  { key: 26, value: '京都府' },
  { key: 27, value: '大阪府' },
  { key: 28, value: '兵庫県' },
  { key: 29, value: '奈良県' },
  { key: 30, value: '和歌山県' },
  { key: 31, value: '鳥取県' },
  { key: 32, value: '島根県' },
  { key: 33, value: '岡山県' },
  { key: 34, value: '広島県' },
  { key: 35, value: '山口県' },
  { key: 36, value: '徳島県' },
  { key: 37, value: '香川県' },
  { key: 38, value: '愛媛県' },
  { key: 39, value: '高知県' },
  { key: 40, value: '福岡県' },
  { key: 41, value: '佐賀県' },
  { key: 42, value: '長崎県' },
  { key: 43, value: '熊本県' },
  { key: 44, value: '大分県' },
  { key: 45, value: '宮崎県' },
  { key: 46, value: '鹿児島県' },
  { key: 47, value: '沖縄県' },
  { key: 99, value: '海外' },
]

export const castGenreValue: any = {
  1: 'モデル',
  2: 'インフルエンサー',
  3: 'タレント・著名人',
  4: '専門家・スペシャリスト',
  5: 'キャンペーンモデル',
  6: 'アーティスト',
  7: '芸人',
  8: 'アスリート',
  9: 'ライター',
  10: '声優',
  11: 'クリエイター',
  12: '俳優・女優',
  13: 'DJ',
}

export const prefectureValue: any = {
  0: '',
  1: '北海道',
  2: '青森県',
  3: '岩手県',
  4: '宮城県',
  5: '秋田県',
  6: '山形県',
  7: '福島県',
  8: '茨城県',
  9: '栃木県',
  10: '群馬県',
  11: '埼玉県',
  12: '千葉県',
  13: '東京都',
  14: '神奈川県',
  15: '新潟県',
  16: '富山県',
  17: '石川県',
  18: '福井県',
  19: '山梨県',
  20: '長野県',
  21: '岐阜県',
  22: '静岡県',
  23: '愛知県',
  24: '三重県',
  25: '滋賀県',
  26: '京都府',
  27: '大阪府',
  28: '兵庫県',
  29: '奈良県',
  30: '和歌山県',
  31: '鳥取県',
  32: '島根県',
  33: '岡山県',
  34: '広島県',
  35: '山口県',
  36: '徳島県',
  37: '香川県',
  38: '愛媛県',
  39: '高知県',
  40: '福岡県',
  41: '佐賀県',
  42: '長崎県',
  43: '熊本県',
  44: '大分県',
  45: '宮崎県',
  46: '鹿児島県',
  47: '沖縄県',
}

export const whichGenreName = (type: number, data: any) => {
  for (var key in data?.skillGenre) {
    if (data?.skillGenre[key]?.id == type) {
      return data?.skillGenre[key]?.name
    }
  }
}

export const displayCastGenre = (cast: any) => {
  var castGenreText = ''
  for (var i = 0; i < cast.castGenreIdList.length; i++) {
    if (i == cast.castGenreIdList.length - 1) {
      castGenreText += castGenreValue[cast.castGenreIdList[i]]
    } else {
      castGenreText += castGenreValue[cast.castGenreIdList[i]] + ' / '
    }
  }
  return castGenreText
}

export const genderJa = (gender: any) => {
  if (gender == 'male') {
    return '男性'
  } else if (gender == 'female') {
    return '女性'
  } else if (gender == 'extra') {
    return 'その他'
  } else {
    return '未設定'
  }
}

export const paddingZero = (num: any, digit: any) => {
  return ('0000' + num).slice(-1 * digit)
}

export const calcAge = (date: any) => {
  if (date) {
    var birth = new Date(date) // ここに誕生日を書いてください
    var y2 = paddingZero(birth.getFullYear(), 4)
    var m2 = paddingZero(birth.getMonth() + 1, 2)
    var d2 = paddingZero(birth.getDate(), 2)

    var today = new Date()
    var y1 = paddingZero(today.getFullYear(), 4)
    var m1 = paddingZero(today.getMonth() + 1, 2)
    var d1 = paddingZero(today.getDate(), 2)

    return '（' + Math.floor((Number(y1 + m1 + d1) - Number(y2 + m2 + d2)) / 10000) + '歳）'
  } else {
    return ''
  }
}

export const getBirthplace = (code: any) => {
  for (var index in birthplaceValue) {
    if (birthplaceValue[index].key == code) {
      return birthplaceValue[index].value
    }
  }
}

export const getEvaluationClass = (cast: any) => {
  var evaluation = parseInt(cast.averageEvaluation) * 10
  if (evaluation === 0) return 'rate00';
  return 'rate' + evaluation
}

export const productionCheck = (isProductionAffiliation: any, data: any) => {
  if (isProductionAffiliation) {
    if (data.modelOne.productionName) {
      return data.modelOne.productionName
    } else {
      return '---'
    }
  } else {
    return 'なし'
  }
}

export const openNewTab = (url: string) => {
  const link =  document.createElement('a')
  link.setAttribute("href", url);
  link.setAttribute("target", "_blank");
  link.click();
  link.remove();
}
 