export const SideBarCastList = (flag: boolean) =>
  [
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
      content: '支払通知書',
      target: '_blank',
      href: '/cast/payment/receipt',
    },
    {
      content: 'ヘルプ・ご利用ガイド',
      href: 'https://cast-guide.cloudcasting.jp/',
      target: '_blank',
    },
    {
      content: 'キャンセルポリシー',
      href: '/cast/cancel-policy',
    },
  ].filter((v: any) => v)

export const offerStatusForCast = [
  '事務局承認待ち',
  '取り下げ',
  '不成立',
  '辞退',
  '不成立',
  '',
  '回答待ち',
  'キャスト検討中',
  '承諾（選考待ち）',
  '承諾中/合格候補',
  '成立（合格）',
  'キャンセル',
]
export const subscriberStatusForCast = ['応募中', '辞退', '起用確定', '検討中', '不採用', 'キャンセル', '決済待ち']
export const cancelStatus = ['キャスト都合キャンセル', 'クライアント都合キャンセル']
export const prefectureValue = [
  '',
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
  '三重県',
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

export const castBankAccount = {
  accountNameType: '口座名義区分',
  businessCode: '法人番号',
  bankName: '金融機関',
  branchName: '支店名',
  accountType: '口座の種類',
  accountNumber: '口座番号',
  accountHolderNameKana: '口座名義（カナ）',
  accountHolderName: '口座名義（漢字）',
  remarks: '備考',
}

export const castInfo = {
  firstName: '本名（漢字）',
  firstNameKana: '本名（カナ）',
  fullAddress: '現住所',
}

export const containsEmoji = (str: string) => {
  return /(?:[\u2700-\u27bf]|(?:\ud83c[\udde6-\uddff]){2}|[\ud800-\udbff][\udc00-\udfff]|[\u0023-\u0039]\ufe0f?\u20e3|\u3299|\u3297|\u303d|\u3030|\u24c2|\ud83c[\udd70-\udd71]|\ud83c[\udd7e-\udd7f]|\ud83c\udd8e|\ud83c[\udd91-\udd9a]|\ud83c[\udde6-\uddff]|\ud83c[\ude01-\ude02]|\ud83c\ude1a|\ud83c\ude2f|\ud83c[\ude32-\ude3a]|\ud83c[\ude50-\ude51]|\u203c|\u2049|[\u25aa-\u25ab]|\u25b6|\u25c0|[\u25fb-\u25fe]|\u00a9|\u00ae|\u2122|\u2139|\ud83c\udc04|[\u2600-\u26FF]|\u2b05|\u2b06|\u2b07|\u2b1b|\u2b1c|\u2b50|\u2b55|\u231a|\u231b|\u2328|\u23cf|[\u23e9-\u23f3]|[\u23f8-\u23fa]|\ud83c\udccf|\u2934|\u2935|[\u2190-\u21ff])/.test(
    str
  )
}

export const footerLink = [
  { name: 'トップ', link: '/cast/top' },
  { name: 'マイページ', link: '/cast/mypage' },
  { name: 'メッセージ', link: '/cast/message' },
  { name: '出演履歴', link: '/cast/history' },
  { name: 'お知らせ一覧', link: '/cast/notice' },
  { name: '各種設定', link: '/cast/setting' },
]
