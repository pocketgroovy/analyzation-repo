export interface ObjectField {
  key: string;
  fieldName: string;
  config?: {
    show?: {
      not?: boolean;
      key: string;
      value: any;
    }[];
    urlRedirect?: string; //config show icon edit 依頼主URL
    openExtensionModal?: boolean; //config show open extension modal
    breakTag?: boolean; //config display in html job detail
    imageField?: boolean; //show image of job
    hasClientPreparation?: boolean,
    mapValue?: any; //convert value
    symbol?: string; //（円 / 女・男））
    offerType?: boolean; //convert offer type
    hasAddress?: boolean;
    showValue?: {
      condition?: {
        not?: boolean;
        key: string;
        value: any;
      }[];
      value:
        | {
            start: string;
            end: string;
          }
        | string;
    }[];
  }; //show value thoi han dang date ~ date
  type?: string; //date, currency
}

export interface DataFieldJob {
  title: string;
  step?: number;
  children: ObjectField[];
}

export interface Client {
  id?: number;
  token?: string;
  name?: string;
  url?: string;
  userStatus?: number;
  icon?: any;
  email?: string;
}

export interface Job {
  id?: number;
  version?: number;
  jobToken?: string;
  token?: string;
  jobName?: string;
  jobType?: number;
  jobDetails?: string;
  url?: number | string;
  approvalStatus?: number;
  approvalNotes?: string;
  clientName?: string;
  clientDetails?: number | string;
  applicantCount?: number;
  recruitmentStartDatetime?: number;
  recruitmentEndDatetime?: number;
  mainImg?: string;
  catchCopy?: number | string;
  workStartDatetime?: number;
  workEndDatetime?: number;
  workMeetingDatetime?: number;
  workDetails?: string;
  workPlace?: string;
  workAddress?: number | string;
  workPrefectureId?: string;
  transportationFee?: number;
  transportationFeeType?: number;
  appearanceFee?: number;
  recruitmentAgeMin?: number;
  recruitmentAgeMax?: number;
  recruitmentNotes?: string;
  passLevel?: number;
  notes?: number | string;
  selectionMethod?: number | string;
  selectionAnnouncement?: number | string;
  img1?: number | string;
  img1Caption?: number | string;
  img2?: number | string;
  img2Caption?: number | string;
  img3?: number | string;
  img3Caption?: number | string;
  freeQuestion1?: number | string;
  freeQuestion2?: number | string;
  freeQuestion3?: number | string;
  freeQuestion4?: number | string;
  freeQuestion5?: number | string;
  picture1Caption?: number | string;
  picture2Caption?: number | string;
  notes2?: number | string;
  mailText?: number | string;
  registerDatetime?: number;
  clientId?: number;
  subscriberCheck?: boolean;
  subscriberCheckStatusApp?: boolean;
  subscriberCheckStatusPass?: boolean;
  subscriberCheckStatusSub?: boolean;
  subscriberNumber?: number;
  clientPaymentType?: number;
  clientAccountType?: number;
  settlementOrderAccountType?: number | string;
  settlementOrderPaymentType?: number | string;
  settlementOrderStatus?: number | string;
  settlementOrderDate?: number | string;
  imageUsageNoLimit?: boolean;
  imageUsageStart?: number;
  imageUsageEnd?: number;
  acceptsSuggestions?: boolean;
  contentionScope?: number | string;
  contentionStart?: number | string;
  contentionEnd?: number | string;
  informationRelease?: number | string;
  informationPlace?: string;
  snsUsage?: number;
  snsUrl?: number | string;
  hasUnReadMessage?: boolean;
  castIds?: number;
  castProfileCodes?: any;
  reportFlag?: number;
  unratedFlag?: boolean;
  establishmentCount?: number;
  recommendLevel?: number;
  recommendImg?: number | string;
  recommendDatetime?: number | string;
  openFlag?: number;
  addFeeList?: number | string;
  genre?: string;
  subscriberUnjougeFlag?: boolean;
  subscriberUnsettlementFlag?: boolean;
  subscriberFailureFlag?: boolean;
  offerInofferFlag?: boolean;
  offerFailureFlag?: boolean;
  offerUnsettlementFlag?: boolean;
  offerPaiedFlag?: boolean;
  jobStatusCode?: number;
  main?: string;
  offerType?: number;
  weatherCondition?: number;
  inBadCondition?: number | string;
  clientPreparation?: string;
  clientPreparationDetail?: number | string;
  castPreparation?: number;
  castPreparationDetail?: number | string;
  gender?: number;
  movieCaption?: number | string;
  snsPostCount?: number | string;
  snsPostCondition?: number;
  snsPostConditionDetail?: number | string;
  competitiveExclusionLimit?: number;
  copyrightedMatterialPlaceDetail?: string;
  copyrightedMatterialLimit?: number;
  setLimit?: number;
  showAgencyList?: number | string;
  castRecommendNumber?: number;
  adminJobSettlementStatus?: number | string;
  snsCheckOptionBeforePosting?: number | string;
  openForRecommend?: boolean;
}

export const dataClientInfo: DataFieldJob[] = [
  {
    title: '事業者情報',
    children: [
      {
        key: 'name',
        fieldName: '依頼主名',
      },
      {
        key: 'url',
        fieldName: '依頼主URL',
        config: {
          urlRedirect: '/client/edit',
        },
      },
    ],
  },
];

export const getDataFieldJob = (jobType?: number, approvalStatus?: number) => {
  const dataFieldJobs: DataFieldJob[] = [
    //2
    {
      title: 'オファー概要',
      step: 1,
      children: [
        {
          key: 'jobToken',
          fieldName: 'オファーID',
        },
        {
          key: 'jobName',
          fieldName: 'オファー名',
        },
        {
          key: 'main',
          fieldName: '対象サービス・商品・番組',
        },
        {
          key: 'url',
          fieldName: '参考URL',
        },
        {
          key: 'offerType',
          fieldName: '依頼したいこと',
          config: {
            offerType: true,
          },
        },
      ],
    },
    //3
    {
      title: '出演日について',
      step: 2,
      children: [
        {
          key: 'workStartDatetime',
          fieldName: '開始日',
          type: 'date',
        },
        {
          key: 'workEndDatetime',
          fieldName: '終了日',
          type: 'date',
        },
        {
          key: 'workMeetingDatetime',
          fieldName: '集合時間',
          type: 'date',
        },
        {
          key: 'workDetails',
          fieldName: '出演日に関する補足',
          config: {
            breakTag: true,
          },
        },
        {
          key: 'weatherCondition',
          fieldName: '悪天候の場合',
          config: {
            mapValue: {
              1: '雨天決行',
              2: '雨天調整',
            },
          },
        },
        {
          key: 'inBadCondition', 
          fieldName: '悪天候の場合について',
          config: {
            show: [{ key: 'weatherCondition', value: 2 }],
          },
        },
      ],
    },
    //4
    {
      title: '場所について',
      step: 2,
      children: [
        {
          key: 'workPrefectureId0',
          fieldName: '撮影場所',
          config: {
            hasAddress: true,
          },
        },
        {
          key: 'workPlace',
          fieldName: '場所・施設名',
        },
        {
          key: 'workAddress',
          fieldName: '住所',
        },
      ],
    },
    //5
    {
      title: '準備物について',
      step: 2,
      children: [
        {
          key: 'clientPreparation',
          fieldName: '依頼主で用意するもの',
        },
        {
          key: 'clientPreparationDetail',
          fieldName: 'その他を選択',
          config: {
            show: [{ key: 'clientPreparationEtc', value: 1 }],
            breakTag: true,
          },
        },
        {
          key: 'castPreparation',
          fieldName: 'ご持参いただきたいもの',
          config: {
            mapValue: {
              1: 'あり',
              0: 'なし',
            },
          },
        },
        {
          key: 'castPreparationDetail',
          fieldName: '持参物',
          config: {
            show: [{ key: 'castPreparation', value: 1 }],
            breakTag: true,
          },
        },
      ],
    },
    //6
    {
      title: 'SNSについて',
      step: 2,
      children: [
        {
          key: 'snsUsage',
          fieldName: 'SNS投稿',
          config: {
            mapValue: {
              0: '任意',
              1: 'あり',
              2: 'なし',
            },
          },
        },
        {
          key: 'snsPostCount',
          fieldName: '投稿回数',
          config: {
            show: [{ key: 'snsUsage', value: 1 }],
            symbol: '回',
          },
        },
        {
          key: 'snsPostCondition',
          fieldName: '投稿時必須項目',
          config: {
            show: [{ key: 'snsUsage', value: 2, not: true }],
            mapValue: {
              0: 'なし',
              1: 'あり',
            },
          },
        },
        {
          key: 'snsUrl',
          fieldName: 'ハッシュタグ',
          config: {
            show: [
              { key: 'snsPostCondition', value: 1 },
              { key: 'snsUsage', value: 2, not: true },
            ],
          },
        },
        // {
        //   key: 'snsPostConditionDetail',
        //   fieldName: '必須文言 / URLなど',
        //   config: {
        //     show: [
        //       { key: 'snsPostCondition', value: 1 },
        //       { key: 'snsUsage', value: 2, not: true },
        //     ],
        //   },
        // },
        {
          key: 'snsCheckOptionBeforePosting',
          fieldName: '投稿前の事前チェック',
          config: {
            show: [{ key: 'snsUsage', value: 2, not: true }],
            mapValue: {
              1: 'あり',
              0: 'なし',
            },
          },
        },
      ],
    },
    //7
    {
      title: '利用期間について',
      step: 2,
      children: [
        {
          key: 'copyrightedMatterialLimit',
          fieldName: '著作物の利用期間',
          config: {
            mapValue: {
              1: 'あり',
              0: 'なし',
            },
          },
        },
        {
          key: 'copyrightedMatterialLimit',
          fieldName: '期限',
          config: {
            showValue: [
              {
                condition: [{key: 'copyrightedMatterialLimit', value: 1}, {key: 'imageUsageNoLimit', value: 1, not: true}],
                value: {start: 'imageUsageStart', end: 'imageUsageEnd'}
              },
              {
                condition: [{key: 'copyrightedMatterialLimit', value: 1}, {key: 'imageUsageNoLimit', value: 1}],
                value: '無期限'
              }
            ]
          }
        },
      ],
    },
    //8
    {
      title: '利用場所について',
      step: 2,
      children: [
        {
          key: 'informationPlace',
          fieldName: '著作物の利用場所',
        },
        {
          key: 'copyrightedMatterialPlaceDetail',
          fieldName: '著作物の利用場所その他',
          config: {
            breakTag: true,
          },
        },
        {
          key: 'acceptsSuggestions',
          fieldName: '競合排他有無',
          config: {
            mapValue: {
              1: 'あり',
              0: 'なし',
            },
          },
        },
        {
          key: 'contentionScope',
          fieldName: '競合範囲指定',
          config: {
            show: [{ key: 'acceptsSuggestions', value: 1 }],
          },
        },
        {
          key: 'contentionStart',
          fieldName: '競合範囲指定',
          config: {
            show: [{ key: 'acceptsSuggestions', value: 1 }],
            showValue: [
              {
                value: {start: 'contentionStart', end: 'contentionEnd'}
              },
            ]
          },
        },
        {
          key: 'informationRelease',
          fieldName: '情報公開開始日',
          type: 'date',
        },
      ],
    },
    //9
    {
      title: '起用予定者について',
      step: 2,
      children: [
        {
          key: 'appearanceFee',
          fieldName: 'キャスト報酬',
          config: {
            symbol: '円',
          },
          type: 'currency',
        },
        {
          key: 'applicantCount',
          fieldName: 'キャスト人数',
          config: {
            show: [{ key: 'jobType', value: 0 }],
            symbol: '人',
          },
        },
        {
          key: 'gender',
          fieldName: '性別',
          config: {
            show: [{ key: 'jobType', value: 0 }],
            mapValue: {
              1: '女性',
              2: '男性',
              3: '性別不問',
            },
          },
        },
        {
          key: 'ageInRangeText',
          fieldName: '年齢',
          config: {
            show: [{ key: 'jobType', value: 0 }],
          },
        },
        {
          key: 'recruitmentNotes',
          fieldName: 'その他応募資格',
          config: {
            show: [{ key: 'jobType', value: 0 }],
            breakTag: true,
          },
        },
      ],
    },
    //10
    {
      title: '募集 / 選考期間について',
      step: 2,
      children: [
        {
          key: 'recruitmentStartDatetime',
          fieldName: 'オファー開始日時',
          config: {
            show: [{ key: 'jobType', value: 1 }],
          },
          type: 'date',
        },
        {
          key: 'recruitmentStartDatetime',
          fieldName: '公開日時',
          config: {
            show: [{ key: 'jobType', value: 0 }],
          },
          type: 'date',
        },
        {
          key: 'recruitmentEndDatetime',
          fieldName: '回答締切日時',
          config: {
            show: [{ key: 'jobType', value: 1 }],
          },
          type: 'date',
        },
        {
          key: 'recruitmentEndDatetime',
          fieldName: '締切日時',
          config: {
            show: [{ key: 'jobType', value: 0 }],
          },
          type: 'date',
        },
        {
          key: 'selectionMethod',
          fieldName: '選考方法',
          config: {
            show: [{ key: 'jobType', value: 0 }],
          },
        },
        {
          key: 'selectionAnnouncement',
          fieldName: '選考結果発表日',
          config: {
            show: [{ key: 'jobType', value: 0 }],
            openExtensionModal: true,
          },
          type: 'date_short',
        },
      ],
    },
    //11
    {
      title: '原稿について',
      step: 3,
      children: [
        {
          key: 'jobDetails',
          fieldName: 'オファーに関する詳細原稿',
          config: {
            breakTag: true,
          },
        },
        {
          key: 'mainImg',
          fieldName: 'オファー掲載するメイン画像',
          config: {
            imageField: true,
          },
        },
        {
          key: 'catchCopy',
          fieldName: '画像タイトル',
        },
      ],
    },
    //12
    {
      title: 'オファーに追加する追加画像',
      step: 3,
      children: [
        {
          key: 'img1',
          fieldName: '追加画像１',
          config: {
            imageField: true,
          },
        },
        {
          key: 'img1Caption',
          fieldName: '追加画像タイトル',
        },
        {
          key: 'img2',
          fieldName: '追加画像2',
          config: {
            imageField: true,
          },
        },
        {
          key: 'img2Caption',
          fieldName: '追加画像タイトル',
        },
        {
          key: 'img3',
          fieldName: '追加画像3',
          config: {
            imageField: true,
          },
        },
        {
          key: 'img3Caption',
          fieldName: '追加画像タイトル',
        },
      ],
    },
  ];

  jobType === 0
    ? dataFieldJobs.push(
        {
          title: '応募時にアップしてほしい画像',
          step: 3,
          children: [
            {
              key: 'picture1Caption',
              fieldName: '応募時に確認したい画像１',
            },
            {
              key: 'picture2Caption',
              fieldName: '応募時に確認したい画像２',
            },
            {
              key: 'movieCaption',
              fieldName: '動画の確認',
            },
          ],
        },
        {
          title: 'その他の追加事項',
          step: 3,
          children: [
            {
              key: 'freeQuestion1',
              fieldName: 'その他設問1',
            },
            {
              key: 'freeQuestion2',
              fieldName: 'その他設問2',
            },
            {
              key: 'freeQuestion3',
              fieldName: 'その他設問3',
            },
            {
              key: 'freeQuestion4',
              fieldName: 'その他設問4',
            },
            {
              key: 'freeQuestion5',
              fieldName: 'その他設問5',
            },
          ],
        },
        {
          title: '公開範囲選択',
          step: 3,
          children: [
            {
              key: 'openFlag',
              fieldName: '公開範囲',
              config: {
                mapValue: {
                  1: 'キャスト以外にも公開',
                  0: 'キャストにのみ公開',
                },
              },
            },
          ],
        },
        {
          title: 'プロダクションからの提案',
          step: 3,
          children: [
            {
              key: 'openForRecommend',
              fieldName: 'プロダクションからの提案',
              config: {
                mapValue: {
                  true: '受け入れる',
                  false: '受け入れない',
                },
              },
            },
          ],
        }
      )
    : [];

  return dataFieldJobs;
};

export const checkShowFieldJob = (dataField: any, field: ObjectField) => {
  const { config } = field;
  if (config && config.show) {
    const { show } = config;
    for (let i = 0; i < show.length; i++) {
      let check = false;
      if (show[i].not) {
        check = show[i].value !== dataField[show[i].key];
      } else {
        check = show[i].value === dataField[show[i].key];
      }
      if (!check) return false;
    }
    return true;
  } else {
    return true;
  }
};
