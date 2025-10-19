import {birthplaceValue} from "../myPage";

export const jobStatusGuideTextValue: any = {
  1: '内容を完成させましょう',
  2: '内容を確認してください',
  3: '内容を確認してください',
  4: '事務局審査をお待ちください',
  5: 'オファーが承認されました',
  6: 'キャストを募集中です',
  7: 'キャストの募集が終了しました',
  8: '候補者の判定をしましょう',
  9: '決済へ進んでください',
  10: '評価を入力し完了させてください',
  11: 'このオファーは終了しました',
  12: 'キャストの回答を待ちましょう',
  13: 'オファーは不成立になりました',
  14: 'オファーは不成立になりました',
  15: 'オファーが承諾されました',
}

export const jobStatusDisplayValue: any = {
  1: '下書き',
  2: '取り下げ',
  3: '事務局否認',
  4: '申請中',
  5: '承認済',
  6: '募集中',
  7: '募集終了',
  8: '未選考あり',
  9: '未決済',
  10: 'キャスト評価待ち',
  11: '完了',
  12: 'オファー中',
  13: '不成立（キャスト）',
  14: '不成立（回答期限）',
  15: 'キャスト承諾済み',
}

export const offerStatusForClient: any = {
  0: '申請中',
  1: '取り下げ',
  2: '不成立',
  3: '辞退',
  4: '不成立',
  5: '否認',
  6: 'オファー中', // 回答待ち || 回答期限切れ
  7: 'キャスト検討中',
  8: 'キャスト承諾',
  9: '合格候補（未決済）',
  10: '成立（合格）',
}

export const subscriberStatusForClient: any = {
  0: '未判定',
  1: '辞退', // 未使用
  2: '決済待ち',
  3: '検討中',
  4: '不採用',
  5: '起用確定',
}
export const subscriberStatusForClientCancel: any = {
  CAST: 'キャスト都合キャンセル',
  CLIENT: 'クライアント都合キャンセル',
}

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

export const genderValue: any = {
  female: '女性',
  male: '男性',
  extra: 'その他',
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

export const birthPlace: any = {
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
  99: '海外',
}

export const countryValue: any = {
  JP: '日本',
  US: 'アメリカ',
  CN: '中国',
  TW: '台湾',
  KR: '韓国',
  XX: 'その他 海外',
}

export const searchCastGenreValue: any = [
  {
    label: 'おすすめ',
    hasGenre: [{ id: 553, label: 'プロキャスト' }],
  },
  {
    label: 'モデル',
    hasGenre: [
      { id: 930, label: '女性モデル' },
      { id: 931, label: '男性モデル' },
      { id: 932, label: '外国人・ハーフモデル' },
      { id: 933, label: 'ママモデル' },
      { id: 934, label: 'ティーン・キッズモデル' },
      { id: 935, label: 'ミセス・シニアモデル' },
      { id: 936, label: 'グラビアモデル' },
      { id: 937, label: 'パーツモデル' },
      { id: 938, label: 'その他モデル' },
    ],
  },
  {
    label: '俳優',
    hasGenre: [
      { id: 939, label: '映画・ドラマ' },
      { id: 940, label: '舞台' },
      { id: 941, label: '子役' },
      { id: 942, label: '声優・ナレーター' },
      { id: 943, label: 'その他　俳優' },
    ],
  },
  {
    label: 'タレント・芸人',
    hasGenre: [
      { id: 944, label: 'タレント' },
      { id: 945, label: 'お笑い芸人' },
      { id: 946, label: '落語・漫談・伝統芸能' },
      { id: 947, label: 'ものまね' },
      { id: 948, label: 'その他芸人・タレント' },
    ],
  },
  {
    label: 'アスリート',
    hasGenre: [
      { id: 949, label: '野球' },
      { id: 950, label: 'サッカー' },
      { id: 951, label: 'バスケット' },
      { id: 952, label: '格闘技' },
      { id: 953, label: 'その他 アスリート' },
    ],
  },
  {
    label: 'パフォーマー',
    hasGenre: [
      { id: 954, label: '音楽家・ミュージシャン' },
      { id: 955, label: 'アイドル' },
      { id: 956, label: 'ダンサー・振り付け' },
      { id: 957, label: 'ライバー' },
      { id: 958, label: 'その他 パフォーマー' },
    ],
  },
  {
    label: 'クリエイター',
    hasGenre: [
      { id: 959, label: 'カメラ・映像クリエイター' },
      { id: 960, label: 'ファッション・スタイリスト' },
      { id: 961, label: 'ヘアメイク・メイクアップ' },
      { id: 962, label: '作家・ライター・エディター' },
      { id: 963, label: '漫画家・イラストレーター' },
      { id: 964, label: 'その他クリエイター' },
    ],
  },
  {
    label: 'スペシャリスト',
    hasGenre: [
      { id: 965, label: 'アナウンサー・MC・司会' },
      { id: 966, label: '美容家' },
      { id: 967, label: 'トレーナー・インストラクター' },
      { id: 968, label: '料理家' },
      { id: 969, label: 'ビジネス・経営者' },
      { id: 1056, label: '気象予報・防災' },
      { id: 970, label: 'その他 スペシャリスト' },
    ],
  },
  {
    label: '投稿ジャンル',
    hasGenre: [
      { id: 971, label: '美容・コスメ' },
      { id: 972, label: 'ファッション' },
      { id: 973, label: 'メンズファッション' },
      { id: 974, label: 'ファミリー・キッズ' },
      { id: 975, label: 'インテリア・キッチン' },
      { id: 976, label: '料理・グルメ' },
      { id: 977, label: 'スポーツ' },
      { id: 978, label: 'トレーニング・ダイエット' },
      { id: 979, label: '旅行' },
      { id: 980, label: 'アウトドア' },
      { id: 981, label: '家電・ガジェット' },
      { id: 982, label: 'カメラ・写真' },
      { id: 983, label: '音楽・歌・ダンス' },
      { id: 984, label: 'サブカルチャー' },
      { id: 985, label: '節約・資産運用' },
      { id: 986, label: '勉強・語学' },
      { id: 987, label: 'ペット・動物' },
      { id: 988, label: 'カップル' },
      { id: 989, label: 'グラビア' },
      { id: 990, label: '海外向け' },
    ],
  },
]

export const defaultSearchParam: any = {
  regionIdList: [0],
  minAge: null,
  maxAge: null,
  minHeight: null,
  maxHeight: null,
  minInstagramFollower: null,
  maxInstagramFollower: null,
  minTwitterFollower: null,
  maxTwitterFollower: null,
  minTiktokFollower: null,
  maxTiktokFollower: null,
  minYoutubeFollower: null,
  maxYoutubeFollower: null,
  genderList: null,
  countryList: null,
  currentPrefectureList: null,
  bornPrefectureList: null,
  keyword: null,
  searchType: 1,
  tags: null,
  sortColumn: 'priority',
  order: 'desc',
  regectTag: null,
  pageNumber: 0,
  pageSize: 20,
}

export const defaultSearchBoxData: any = {
  minAge: null,
  maxAge: null,
  minHeight: null,
  maxHeight: null,
  minInstagramFollower: null,
  maxInstagramFollower: null,
  minTwitterFollower: null,
  maxTwitterFollower: null,
  minTiktokFollower: null,
  maxTiktokFollower: null,
  minYoutubeFollower: null,
  maxYoutubeFollower: null,
}

export const getUseSearchValue = (searchParam: any, alliance: any, tagNameAlliance: any) => {
  let searchString: string[] = []
  if (searchParam?.keyword != null && searchParam?.keyword != '') {
    searchString = [...searchString, searchParam.keyword]
  }
  if (searchParam?.minHeight != null && searchParam?.minHeight != '') {
    const text = searchParam.minHeight + 'cm以上'
    searchString = [...searchString, text]
  }
  if (searchParam?.maxHeight != null && searchParam?.maxHeight != '') {
    const text = searchParam.maxHeight + 'cm以下'
    searchString = [...searchString, text]
  }
  if (searchParam?.minAge != null && searchParam?.minAge != '') {
    const text = searchParam.minAge + '歳以上'
    searchString = [...searchString, text]
  }
  if (searchParam?.maxAge != null && searchParam?.maxAge != '') {
    const text = searchParam.maxAge + '歳以下'
    searchString = [...searchString, text]
  }
  // instagram follower
  if (searchParam?.minInstagramFollower != null && searchParam?.minInstagramFollower != '') {
    const text = 'Instagramフォロワー数' + searchParam.minInstagramFollower + '以上'
    searchString = [...searchString, text]
  }
  if (searchParam?.maxInstagramFollower != null && searchParam?.maxInstagramFollower != '') {
    const text = 'Instagramフォロワー数' + searchParam.maxInstagramFollower + '以下'
    searchString = [...searchString, text]
  }
  // twitter follower
  if (searchParam?.minTwitterFollower != null && searchParam?.minTwitterFollower != '') {
    const text = 'Twitterフォロワー数' + searchParam.minTwitterFollower + '以上'
    searchString = [...searchString, text]
  }
  if (searchParam?.maxTwitterFollower != null && searchParam?.maxTwitterFollower != '') {
    const text = 'Twitterフォロワー数' + searchParam.maxTwitterFollower + '以下'
    searchString = [...searchString, text]
  }
  // tiktok follower
  if (searchParam?.minTiktokFollower != null && searchParam?.minTiktokFollower != '') {
    const text = 'Tiktokフォロワー数' + searchParam.minTiktokFollower + '以上'
    searchString = [...searchString, text]
  }
  if (searchParam?.maxTiktokFollower != null && searchParam?.maxTiktokFollower != '') {
    const text = 'Tiktokフォロワー数' + searchParam.maxTiktokFollower + '以下'
    searchString = [...searchString, text]
  }
  // youtube follower
  if (searchParam?.minYoutubeFollower != null && searchParam?.minYoutubeFollower != '') {
    const text = 'Youtubeチャンネル登録者数' + searchParam.minYoutubeFollower + '以上'
    searchString = [...searchString, text]
  }
  if (searchParam?.maxYoutubeFollower != null && searchParam?.maxYoutubeFollower != '') {
    const text = 'Youtubeチャンネル登録者数' + searchParam.maxYoutubeFollower + '以下'
    searchString = [...searchString, text]
  }
  if (!alliance) {
    if (searchParam?.tags != null) {
      searchParam.tags.map((tagId: any) => {
        const text = getTagNameById(tagId)
        searchString = [...searchString, text]
      })
    }
  } else {
    tagNameAlliance.map((name: any) => {
      searchString = [...searchString, name]
    })
  }

  if (searchParam?.genderList != null) {
    searchParam.genderList.map((id: any) => {
      const text = getGenderValue(id)
      if (text != null) searchString = [...searchString, text]
    })
  }
  if (searchParam?.countryList != null) {
    searchParam.countryList?.map((id: any) => {
      const text = getCountryValue(id)
      if (
        (text != null && text != '日本') ||
        (text != null && text == '日本' && searchParam?.currentPrefectureList == null)
      )
        searchString = [...searchString, text]
    })
  }
  if (searchParam?.currentPrefectureList != null) {
    searchParam.currentPrefectureList.map((id: any) => {
      const text = getPrefectureValue(id)
      if (text != null) searchString = [...searchString, text]
    })
  }
  if (searchParam?.bornPrefectureList != null) {
    searchParam.bornPrefectureList.map((id: any) => {
      const text = getPrefectureValue(id)
      if (text != null) searchString = [...searchString, text]
    })
  }
  return searchString
}

export const getGenderValue = (id: any) => {
  if (id == 'male') return '男性'
  if (id == 'female') return '女性'
  if (id == 'extra') return 'その他'
  return null
}

export const getTagNameById = (id: any) => {
  for (const genre of searchCastGenreValue) {
    for (const hasGenre of genre.hasGenre) {
      if (hasGenre.id === id) {
        return hasGenre.label
      }
    }
  }
  return null
}

export const getCountryValue = (id: any) => {
  return countryValue[id]
}

export const getPrefectureValue = (id: any) => {
  return prefectureValue[id]
}

export const getBirthplaceValue = (id: any) => {
  return birthPlace[id]
}

export const hasValue = (value: any) => {
  if (value != null && value != '') return true
  return false
}

export const getTagList = (searchParam: any) => {
  let tagList: string[] = []
  if (searchParam?.tags != null) {
    searchParam.tags.map((tagId: any) => {
      const text = getTagNameById(tagId)
      tagList = [...tagList, text]
    })
  }
  return tagList
}

export const getLivingPlace = (searchParam: any) => {
  let livingPlace: string[] = []
  if (searchParam?.countryList != null) {
    searchParam.countryList.map((id: any) => {
      const text = getCountryValue(id)
      livingPlace = [...livingPlace, text]
    })
  }
  if (searchParam?.currentPrefectureList != null) {
    searchParam.currentPrefectureList.map((id: any) => {
      const text = getPrefectureValue(id)
      livingPlace = [...livingPlace, text]
    })
  }

  return livingPlace
}

export const getBornPlace = (searchParam: any) => {
  let bornPlace: string[] = []
  if (searchParam?.bornPrefectureList != null) {
    searchParam.bornPrefectureList.map((id: any) => {
      const text = getBirthplaceValue(id)
      bornPlace = [...bornPlace, text]
    })
  }
  return bornPlace
}

export const scrollToTop = () => {
  window.scrollTo({
    top: 0,
  })
}

export const scrollToTopSmooth = () => {
  window.scrollTo({
    top: 0,
    behavior: 'smooth',
  })
}

export const encodeQuery = (data: any) => {
  let encodeQueryList = []
  for (let d in data) {
    if (data[d] != null && data[d] != '' && d != 'pageSize' && d != 'regionIdList') {
      if (d == 'pageNumber') encodeQueryList.push(encodeURI('number') + '=' + encodeURI(data[d]))
      else if (d == 'searchType') encodeQueryList.push(encodeURI('search') + '=' + encodeURI(data[d]))
      else encodeQueryList.push(encodeURI(d) + '=' + encodeURI(data[d]))
    }
  }
  return encodeQueryList.join('&')
}

export const getNamesByIds = (ids: any, dataList: any) => {
  const idSet = new Set(ids)
  const names = []

  for (const item of dataList) {
    if (idSet.has(item.id)) {
      names.push(item.name)
    }
  }

  return names
}

export const convertStringToArrayNumber = (inputString: any) => {
  const stringArray = inputString?.split(',')
  const numberArray = stringArray?.map((str: any) => Number(str.trim()))

  return numberArray
}

export const convertStringToArray = (inputString: any) => {
  const stringArray = inputString?.split(',')

  return stringArray
}

interface QueryParameters {
  keyword?: string
  search?: string
  sortColumn?: string
  order?: string
  tags?: any
  number?: any
  minAge?: any
  maxAge?: any
  minHeight?: any
  maxHeight?: any
  minInstagramFollower?: any
  maxInstagramFollower?: any
  minTwitterFollower?: any
  maxTwitterFollower?: any
  minTiktokFollower?: any
  maxTiktokFollower?: any
  minYoutubeFollower?: any
  maxYoutubeFollower?: any
  genderList?: any
  countryList?: any
  currentPrefectureList?: any
  bornPrefectureList?: any
}

export const getData = (queryParam: QueryParameters) => {
  const param = {
    regionIdList: [0],
    minAge: queryParam?.minAge ?? null,
    maxAge: queryParam?.maxAge ?? null,
    minHeight: queryParam?.minHeight ?? null,
    maxHeight: queryParam?.maxHeight ?? null,
    minInstagramFollower: queryParam?.minInstagramFollower ?? null,
    maxInstagramFollower: queryParam?.maxInstagramFollower ?? null,
    minTwitterFollower: queryParam?.minTwitterFollower ?? null,
    maxTwitterFollower: queryParam?.maxTwitterFollower ?? null,
    minTiktokFollower: queryParam?.minTiktokFollower ?? null,
    maxTiktokFollower: queryParam?.maxTiktokFollower ?? null,
    minYoutubeFollower: queryParam?.minYoutubeFollower ?? null,
    maxYoutubeFollower: queryParam?.maxYoutubeFollower ?? null,
    genderList: queryParam.genderList ? convertStringToArray(queryParam.genderList) : null,
    countryList: queryParam.countryList ? convertStringToArray(queryParam.countryList) : null,
    currentPrefectureList: queryParam.currentPrefectureList
      ? convertStringToArray(queryParam.currentPrefectureList)
      : null,
    bornPrefectureList: queryParam.bornPrefectureList ? convertStringToArray(queryParam.bornPrefectureList) : null,
    keyword: queryParam?.keyword ?? null,
    searchType: queryParam?.search ? parseInt(queryParam?.search) : 1,
    tags: queryParam.tags ? convertStringToArrayNumber(queryParam.tags) : null,
    sortColumn: queryParam?.sortColumn ?? 'priority',
    order: queryParam?.order ?? 'desc',
    regectTag: null,
    pageNumber: queryParam?.number ?? 0,
    pageSize: 20,
  }
  return param
}

export const messageReplaceValue: any = {
  link: {
    start: '[link]',
    end: '[/link]',
    search: /(\[link\])(((?!\[\/link\]).)*)(\[\/link\])/g,
    replace: '<a href="$2" target="_blank" >$2</a>',
  },
}

export const edit = (job: any, flag: any) => {
  let link = ''
  if (job.jobType == 0) {
    if (flag) {
      link = '/client/recruitment/' + job.jobToken + '?mode=copy'
    } else {
      link = '/client/recruitment/' + job.jobToken + '?mode=edit'
    }
  } else {
    link = '/client/cast-offer/1/' + job.jobToken
  }
  return link
}

export const setStatusBarImg = (job: any) => {
  var now = new Date()
  // 下書き / 事務局取下げ / 事務局否認 / 完了 / 不成立（キャスト） / 不成立（回答期限）
  if (
    job.jobStatusCode == 1 ||
    job.jobStatusCode == 2 ||
    job.jobStatusCode == 3 ||
    job.jobStatusCode == 11 ||
    job.jobStatusCode == 13 ||
    job.jobStatusCode == 14
  ) {
    return 'status copy 10.png'
  } else {
    if (job.jobType == 0) {
      // 稼働開始日後
      if (job.workStartDatetime < now) {
        return 'status copy 8.png'
        // 掲載終了日後
      } else if (job.recruitmentEndDatetime < now) {
        return 'status copy 6.png'
        // 掲載開始日後
      } else if (job.recruitmentStartDatetime < now) {
        return 'status copy 4.png'
        // 申請中～掲載開始
      } else {
        return 'status copy 2.png'
      }
    } else {
      // 稼働開始日後
      if (job.workStartDatetime < now) {
        return 'status copy 17.png'
        // 掲載終了日後
      } else if (job.recruitmentEndDatetime < now) {
        return 'status copy 15.png'
        // 掲載開始日後
      } else if (job.recruitmentStartDatetime < now) {
        return 'status copy 13.png'
        // 申請中～掲載開始
      } else {
        return 'status copy 11.png'
      }
    }
  }
}

export const addJobStatusText = (job: any) => {
  let classJobStatus = ''

  if (job.jobType == 0) {
    if (job.jobStatusCode == 1) {
      // 下書き
      classJobStatus = 'offer-head-project__status--white'
    } else if (job.jobStatusCode == 2 || job.jobStatusCode == 3 || job.jobStatusCode == 11) {
      // 取下げ / 否認
      classJobStatus = 'offer-head-project__status--gray'
    } else {
      // 進行中の募集
      classJobStatus = 'offer-head-project__status--green'
    }
  } else {
    if (job.jobStatusCode == 1) {
      // 下書き
      classJobStatus = 'offer-head-project__status--white'
    } else if (
      job.jobStatusCode == 2 ||
      job.jobStatusCode == 3 ||
      job.jobStatusCode == 13 ||
      job.jobStatusCode == 14 ||
      job.jobStatusCode == 11
    ) {
      // 取下げ / 否認 / 不成立（キャスト） / 不成立（回答期限） / 完了
      classJobStatus = 'offer-head-project__status--gray'
    } else {
      // 進行中の指名
      classJobStatus = 'offer-head-project__status--orange'
    }
  }
  return classJobStatus
}

export const openJobReportPage = (job: any) => {
  setTimeout(function () {
    window.location.pathname = 'client/job/report/' + job.jobToken
  }, 500)
}

export const getOfferTypeLabel = (type: any, dataOfferTypeList: any[]) => {
  const offerType: any = {}
  dataOfferTypeList.forEach((item: any) => {
    offerType[item?.value] = item?.tagName
  })
  return offerType[type]
}

export const getOfferTypeLabelByOfferType = (type: any, dataOfferTypeList: any[]) => {
  const offerType: any = {}
  dataOfferTypeList.forEach((item: any) => {
    offerType[item?.value] = item?.label
  })
  return offerType[type]
}

export const getAddress = (job: any) => {
  let arrAddrss = [
    '全国',
    '北海道',
    '青森県',
    '岩手県',
    '宮城県',
    '秋田県',
    '山形県',
    '福島県',
    '茨城県',
    '栃木県',
    '群馬県',
    '埼玉県',
    '千葉県',
    '東京都',
    '神奈川県',
    '新潟県',
    '富山県',
    '石川県',
    '福井県',
    '山梨県',
    '長野県',
    '岐阜県',
    '静岡県',
    '愛知県',
    '三重府',
    '滋賀県',
    '京都府',
    '大阪府',
    '兵庫県',
    '奈良県',
    '和歌山県',
    '鳥取県',
    '島根県',
    '岡山県',
    '広島県',
    '山口県',
    '徳島県',
    '香川県',
    '愛媛県',
    '高知県',
    '福岡県',
    '佐賀県',
    '長崎県',
    '熊本県',
    '大分県',
    '宮崎県',
    '鹿児島県',
    '沖縄県',
  ]

  const keys = Object.keys(job)
  let addresses: any[] = []
  if (job['workPrefectureId0']) return `<p>全国</p>`
  keys.forEach((key) => {
    if (key.includes('workPrefectureId') && key.length > 16) {
      if (job[key]) {
        addresses.push(key)
      }
    }
  })
  addresses = addresses.map((address: string) => {
    const index = +address?.substring(16)
    const content = arrAddrss[index]
    return `<p>${content}</p>`
  })
  return addresses.join('')
}

export const adjustCastName = (text: string) => {
  if (text != null) {
    if (text.length > 6) {
      return text?.substring(0, 6) + '...'
    } else {
      return text
    }
  } else {
    return ''
  }
}

export const getSubscriberStatusText = (cancelType: string, subscriberStatus: any, settlementOrder: any) => {
  let status = subscriberStatus
  if (status == 2 && settlementOrder) {
    status = 5
  }
  if (cancelType) {
    return subscriberStatusForClientCancel[cancelType]
  }
  return subscriberStatusForClient[status]
}

export const getOfferStatusText = (recruitmentEndDatetime: any, subscriberStatus: any) => {
  let now = new Date();
  let timestamp = now.getTime();
  if (subscriberStatus == 6) {
    if (recruitmentEndDatetime < timestamp) {
      return '回答期限切れ';
    }
    return '回答待ち';
  }
  return offerStatusForClient[subscriberStatus];
};

export const hasNegativeTag = (cast: any) => {
  for (let i = 0; i < cast?.genretags?.length; i++) {
    if (cast.genretags[i].negativeFlag == 1) {
      return true
    }
  }
  return false
}

export const displayCastGenre = function (cast: any) {
  var castGenreText = ''
  if (cast && cast.castGenreIdList) {
    for (var i = 0; i < cast.castGenreIdList.length; i++) {
      if (i == cast.castGenreIdList.length - 1) {
        castGenreText += castGenreValue[cast.castGenreIdList[i]]
      } else {
        castGenreText += castGenreValue[cast.castGenreIdList[i]] + ' / '
      }
    }
  }
  return castGenreText
}

export const profile = function (urlCode: any) {
  if (urlCode != null) {
    window.open('/castlist/' + urlCode, '_blank')
  }
}

export const copyToClipBoard = (text: string) => {
  const tmp = document.createElement('div')
  tmp.appendChild(document.createElement('pre')).textContent = text

  tmp.style.position = 'fixed'
  tmp.style.left = '-100%'

  document.body.appendChild(tmp)
  document.getSelection()?.selectAllChildren(tmp)

  const result = navigator.clipboard.writeText(text)

  document.body.removeChild(tmp)

  return result
}

export const setSeenFlag = (castId: any, data: any) => {
  if (castId) {
    var user = data?.castRecommendList.find((e: any) => e.userId == castId)
    user.seenFlag = 1
  }
}

export const getProposalReason = (id: number) => {
  switch (id) {
    case 1:
      return '予算が合わない'
    case 2:
      return '期間が合わない'
    case 3:
      return 'イメージが合わない'
    case 4:
      return 'その他'
  }
  return ''
}
