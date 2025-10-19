export interface Cast {
  userId?: number
  name?: string
  profileCode?: string
  bmsImageHash1?: string
  catchCopy?: string
  myAppeal?: string
  productionName?: string
}

export interface Logo {
  tagCastListId?: number
  urlCode?: string
  castGenreImage?: any
}

export interface Client {
  id?: number
  name?: string
  icon?: any
}

export interface Recommend {
  id?: number
  status?: number
  jobId?: number
  modelId?: number
  workStartTime?: any
  workEndTime?: any
  workTimeComment?: any
  contractStartTime?: any
  contractEndTime?: any
  contractPeriodComment?: any
  wageProposal?: any
  wageProposalComment?: any
  others?: string
  image1?: any
  image2?: any
  answer1?: string
  answer2?: string
  answer3?: string
  answer4?: string
  answer5?: string
  video?: any
  seenFlag?: number
  myAppeal?: string
  createDate?: number
  videoUrl?: string
}

export interface Job {
  id?: number
  picture1Caption?: string
  picture2Caption?: string
  movieCaption?: string
  freeQuestion1?: string
  freeQuestion2?: string
  freeQuestion3?: string
  freeQuestion4?: string
  freeQuestion5?: string
  offerType?: number
  jobName?: string
  obfuscatedJobId?: string
  recruitmentEndDatetime?: string
  workPrefectureId?: string
}

export interface CastRecommendDetail {
  cast: Cast
  logo: Logo
  client: Client
  recommend: Recommend
  job: Job
}
