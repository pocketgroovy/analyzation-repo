export type genre = {
  id: number
  name: string
  sort: number
}

export type response = {
  config: any
  data: any
  headers: any
  request: any
  status: any
  statusText: any
}

export type SNSCrawlingDataType = {
  followerCount: any
  engRate: any
}

export type youtubeCrawlingDataType = {
  followerCount: any
  avgView: any
}

export type crawlingDataType = {
  createDate: any
  instagram: SNSCrawlingDataType
  youtube: youtubeCrawlingDataType
  twitter: SNSCrawlingDataType
  tiktok: SNSCrawlingDataType
}

export type SNSDataType = {
  instagramFollowerCount: any
  youtubeFollowerCount: any
  twitterFollowerCount: any
  tiktokFollowerCount: any
  instagramRate: any
  tiktokRate: any
  twitterRate: any
  youtubeAvgView: any
  instagramAvgComment: any
  youtubeAvgComment: any
  twitterAvgComment: any
  tiktokAvgComment: any
  instagramAvgLike: any
  youtubeAvgLike: any
  twitterAvgLike: any
  tiktokAvgLike: any
  avgInstagramFollowerCountBefore: any
  avgYoutubeFollowerCountBefore: any
  avgTwitterFollowerCountBefore: any
  avgTiktokFollowerCountBefore: any
  crawlingUserList: crawlingDataType[] | null
  isDisplaySns: boolean
  isRegistedInstagram: boolean
  isRegistedYoutube: boolean
  isRegistedTwitter: boolean
  isRegistedTiktok: boolean
}

export type instagramDataType = {
  isRegistedInstagram: any
  instagramFollowerCount: any
  instagramRate: any
  instagramAvgComment: any
  instagramAvgLike: any
  avgInstagramFollowerCountBefore: any
  igDate: number[]
  igFollower: number[]
  igRate: number[]
}

export type twitterDataType = {
  isRegistedTwitter: any
  twitterFollowerCount: any
  twitterRate: any
  twitterAvgComment: any
  twitterAvgLike: any
  avgTwitterFollowerCountBefore: any
  twDate: number[]
  twFollower: number[]
  twRate: number[]
}

export type tiktokDataType = {
  isRegistedTiktok: any
  tiktokFollowerCount: any
  tiktokRate: any
  tiktokAvgComment: any
  tiktokAvgLike: any
  avgTiktokFollowerCountBefore: any
  ttDate: number[]
  ttFollower: number[]
  ttRate: number[]
}

export type youtubeDataType = {
  isRegistedYoutube: any
  youtubeFollowerCount: any
  youtubeRate: any
  youtubeAvgComment: any
  youtubeAvgLike: any
  avgYoutubeFollowerCountBefore: any
  ytDate: number[]
  ytFollower: number[]
  ytRate: number[]
}

export const getInstagramData = (data: SNSDataType) => {
  let instagramData: instagramDataType = {
    isRegistedInstagram: data?.isRegistedInstagram,
    instagramFollowerCount: data?.instagramFollowerCount,
    instagramRate: data?.instagramRate,
    instagramAvgComment: data?.instagramAvgComment,
    instagramAvgLike: data?.instagramAvgLike,
    avgInstagramFollowerCountBefore: data?.avgInstagramFollowerCountBefore,
    igDate: data.crawlingUserList?.map((user) => user.createDate) || [],
    igFollower: data.crawlingUserList?.map((user) => user.instagram.followerCount) || [],
    igRate: data.crawlingUserList?.map((user) => user.instagram.engRate) || [],
  }
  return instagramData
}

export const getTwitterData = (data: SNSDataType) => {
  let twitterData: twitterDataType = {
    isRegistedTwitter: data?.isRegistedTwitter,
    twitterFollowerCount: data?.twitterFollowerCount,
    twitterRate: data?.twitterRate,
    twitterAvgComment: data?.twitterAvgComment,
    twitterAvgLike: data?.twitterAvgLike,
    avgTwitterFollowerCountBefore: data?.avgTwitterFollowerCountBefore,
    twDate: data.crawlingUserList?.map((user) => user.createDate) || [],
    twFollower: data.crawlingUserList?.map((user) => user.twitter.followerCount) || [],
    twRate: data.crawlingUserList?.map((user) => user.twitter.engRate) || [],
  }
  return twitterData
}

export const getTiktokData = (data: SNSDataType) => {
  let tiktokData: tiktokDataType = {
    isRegistedTiktok: data?.isRegistedTiktok,
    tiktokFollowerCount: data?.tiktokFollowerCount,
    tiktokRate: data?.tiktokRate,
    tiktokAvgComment: data?.tiktokAvgComment,
    tiktokAvgLike: data?.tiktokAvgLike,
    avgTiktokFollowerCountBefore: data?.avgTiktokFollowerCountBefore,
    ttDate: data.crawlingUserList?.map((user) => user.createDate) || [],
    ttFollower: data.crawlingUserList?.map((user) => user.tiktok.followerCount) || [],
    ttRate: data.crawlingUserList?.map((user) => user.tiktok.engRate) || [],
  }
  return tiktokData
}

export const getYoutubeData = (data: SNSDataType) => {
  let youtubeData: youtubeDataType = {
    isRegistedYoutube: data?.isRegistedYoutube,
    youtubeFollowerCount: data?.youtubeFollowerCount,
    youtubeRate: data?.youtubeAvgView,
    youtubeAvgComment: data?.youtubeAvgComment,
    youtubeAvgLike: data?.youtubeAvgLike,
    avgYoutubeFollowerCountBefore: data?.avgYoutubeFollowerCountBefore,
    ytDate: data.crawlingUserList?.map((user) => user.createDate) || [],
    ytFollower: data.crawlingUserList?.map((user) => user.youtube.followerCount) || [],
    ytRate: data.crawlingUserList?.map((user) => user.youtube.avgView) || [],
  }
  return youtubeData
}
