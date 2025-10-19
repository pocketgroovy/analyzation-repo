import React, { useState, useEffect } from 'react'
import style from './style/limitedProfile.module.css'
import Link from 'next/link'
import Analysis from './analysis'
import { defaultData } from 'utils/profile'
import ButtonArea from './buttonArea'
import adminResource from 'services/adminResource'
import castApi from 'services/castResource'

import {
  SNSDataType,
  getInstagramData,
  getTwitterData,
  getTiktokData,
  getYoutubeData,
  instagramDataType,
  youtubeDataType,
  twitterDataType,
  tiktokDataType,
  genre,
  response,
} from 'types/profile'
import clientResource from 'services/clientResource'

const LimitedProfile = React.memo(
  ({
    data,
    onClickHelpIcon,
    isLikeModel,
    onClickLikeModel,
    onClickOffer,
    subdomain,
    authCookie,
    handleShowLoading,
  }: any) => {
    const [igData, setIgData] = useState<instagramDataType>()
    const [twData, setTwData] = useState<twitterDataType>()
    const [ttData, setTtData] = useState<tiktokDataType>()
    const [ytData, setYtData] = useState<youtubeDataType>()
    const [youtubeLabel, setYoutubeLabel] = useState('')
    const [instagramLabel, setInstagramLabel] = useState('')
    const [tiktokLabel, setTiktokLabel] = useState('')
    const [twitterLabel, setTwitterLabel] = useState('')

    const skills = data?.skills || []
    const skillGenre: genre[] = data?.skillGenre || []
    const listTagsNegative = data?.model?.genretags.filter((item: any) => item.negativeFlag == 1) || []
    const [snsData, setSnsData] = useState<SNSDataType>()

    const getSkillName = (id: number) => {
      const item = skillGenre.find((item: genre) => item.id === id)
      return item ? item.name : 'SNS投稿'
    }

    const fetchSnsLabel = async () => {
      const profileCode = data?.model?.profileCode
      const label = await clientResource.getSnsLabel(profileCode)
      if (label?.data) {
        setYoutubeLabel(label.data.youtubeLabel ?? '')
        setInstagramLabel(label.data.instagramLabel ?? '')
        setTiktokLabel(label.data.tiktokLabel ?? '')
        setTwitterLabel(label.data.twitterLabel ?? '')
      }
    }

    const fetchSnsData = async () => {
      handleShowLoading(true)
      const response: response = (await castApi.getProfileSnsData(data?.model?.profileCode)) as any
      handleShowLoading(false)
      if (response && response.data && response.data.data) {
        const responseData = response.data.data
        const listData = responseData?.crawlingUserList
        if (listData && listData.length < 7) {
          while (listData.length < 7) {
            listData.push(defaultData)
          }
        }
        setSnsData(responseData)
      }
    }
    const [exclusiveInfo, setExclusiveInfo] = useState([])
    useEffect(() => {
      fetchSnsLabel()
      fetchSnsData()
    }, [])

    useEffect(() => {
      if (snsData) {
        setIgData(getInstagramData(snsData))
        setTwData(getTwitterData(snsData))
        setTtData(getTiktokData(snsData))
        setYtData(getYoutubeData(snsData))
      }
    }, [snsData])
    useEffect(() => {
      // Simulating data fetch
      let allianceProfileLimited = data?.allianceProfile
      if (allianceProfileLimited) {
        if (allianceProfileLimited.exclusiveInfo) {
          setExclusiveInfo(allianceProfileLimited.exclusiveInfo.split(',').map((item: string) => item === '1'))
        }
      }

    }, [data]);

    return (
      <>
        <div className={style['limited-profile']}>
          {(!subdomain || !exclusiveInfo || !(exclusiveInfo && exclusiveInfo.every(e => e === true))) && (<div className={style['profile']}>
            <div className={style['pubprof-box__h']}>
              <p>限定プロフィール</p>
            </div>
            <div className={style['container']}>
              <ul className={style['pubprof-sideprof']}>
                {(!subdomain || !(exclusiveInfo && exclusiveInfo[0])) && (<li className={style['pubprof-sideprof__item']}>
                  <p className={style['pubprof-sideprof__th']}>未婚・既婚</p>
                  {data?.model?.hasMarriage == null && <p className={style['pubprof-sideprof__td']}>{'---'}</p>}
                  {data?.model?.hasMarriage != null && data?.model?.hasMarriage && (
                    <p className={style['pubprof-sideprof__td']}>既婚</p>
                  )}
                  {data?.model?.hasMarriage != null && !data?.model?.hasMarriage && (
                    <p className={style['pubprof-sideprof__td']}>未婚</p>
                  )}
                </li>)}
                {(!subdomain || !(exclusiveInfo && exclusiveInfo[1])) && (<li className={style['pubprof-sideprof__item']}>
                  <p className={style['pubprof-sideprof__th']}>子供</p>
                  {data?.model?.hasChild == null && <p className={style['pubprof-sideprof__td']}>{'---'}</p>}
                  {data?.model?.hasChild != null && data?.model?.hasChild && (
                    <p className={style['pubprof-sideprof__td']}>あり</p>
                  )}
                  {data?.model?.hasChild != null && !data?.model?.hasChild && (
                    <p className={style['pubprof-sideprof__td']}>なし</p>
                  )}
                </li>)}
                {(!subdomain || !(exclusiveInfo && exclusiveInfo[2])) && (<li className={style['pubprof-sideprof__item']}>
                  <p className={style['pubprof-sideprof__th']}>体重</p>
                  <p className={style['pubprof-sideprof__td']}>
                    {data?.model?.weight > 0 ? data?.model?.weight : '--- '}
                    {'kg'}
                  </p>
                </li>)}
                {(!subdomain || !(exclusiveInfo && exclusiveInfo[3])) && (<li className={style['pubprof-sideprof__item']}>
                  <p className={style['pubprof-sideprof__th']}>スリーサイズ</p>
                  <p className={style['pubprof-sideprof__td']}>
                    <span>
                      {' B '}
                      {data?.model?.bust > 0 ? data?.model?.bust : '--- '}
                      {'cm'}
                    </span>
                    <span>
                      {' W '}
                      {data?.model?.waist > 0 ? data?.model?.waist : '--- '}
                      {'cm'}
                    </span>
                    <span>
                      {' H '}
                      {data?.model?.hip > 0 ? data?.model?.hip : '--- '}
                      {'cm'}
                    </span>
                  </p>
                </li>)}
                {(!subdomain || !(exclusiveInfo && exclusiveInfo[4])) && (<li className={style['pubprof-sideprof__item']}>
                  <p className={style['pubprof-sideprof__th']}>靴のサイズ</p>
                  <p className={style['pubprof-sideprof__td']}>
                    {data?.model?.shoeSize > 0 ? data?.model?.shoeSize : '--- '}
                    {'cm'}
                  </p>
                </li>)}
              </ul>
            </div>
          </div>)}
          {listTagsNegative.length > 0 && (
            <div className={style['notes']}>
              <div className={style['pubprof-box__h']}>
                <div className={style['notice-header']}>
                  <p>注意事項</p>
                  <div className={style['help-icon']} onClick={onClickHelpIcon}></div>
                </div>
              </div>
              <div className={style['container']}>
                <ul className={`${style['pubprof-sideprof']} ${style['pubprof-sideprof-negative']}`}>
                  <div className={style['list-items']}>
                    {listTagsNegative.map(
                      (item: any, index: number) =>
                        item?.mainImg && (
                          <li className={style['note-item']} key={index}>
                            <img src={`/uploaded/genre/${item.id}/${item.mainImg}`} alt="" />
                          </li>
                        )
                    )}
                  </div>
                </ul>
              </div>
            </div>
          )}

          <div className={style['pubprof-box__h']}>
            <p>SNS数値分析</p>
          </div>
          <div className={style['sns-container']}>
            {snsData && (
              <>
                {snsData.isRegistedInstagram && igData && (
                  <Analysis
                    userName={instagramLabel}
                    sns="instagram"
                    snsFollowerBefore={igData.avgInstagramFollowerCountBefore}
                    snsFollower={igData.instagramFollowerCount}
                    snsRate={igData.instagramRate}
                    avgComment={igData.instagramAvgComment}
                    avgLike={igData.instagramAvgLike}
                    snsListDate={igData.igDate}
                    snsListFollower={igData.igFollower}
                    snsListRate={igData.igRate}
                  />
                )}
                {snsData.isRegistedYoutube && ytData && (
                  <Analysis
                    userName={youtubeLabel}
                    sns="youtube"
                    snsFollowerBefore={ytData.avgYoutubeFollowerCountBefore}
                    snsFollower={ytData.youtubeFollowerCount}
                    snsRate={ytData.youtubeRate}
                    avgComment={ytData.youtubeAvgComment}
                    avgLike={ytData.youtubeAvgLike}
                    snsListFollower={ytData.ytFollower}
                    snsListRate={ytData.ytRate}
                    snsListDate={ytData.ytDate}
                  />
                )}
                {snsData.isRegistedTwitter && twData && (
                  <Analysis
                    userName={twitterLabel}
                    sns="twitter"
                    snsFollowerBefore={twData.avgTwitterFollowerCountBefore}
                    snsFollower={twData.twitterFollowerCount}
                    snsRate={twData.twitterRate}
                    avgComment={twData.twitterAvgComment}
                    avgLike={twData.twitterAvgLike}
                    snsListFollower={twData.twFollower}
                    snsListRate={twData.twRate}
                    snsListDate={twData.twDate}
                  />
                )}
                {snsData.isRegistedTiktok && ttData && (
                  <Analysis
                    userName={tiktokLabel}
                    sns="tiktok"
                    snsFollowerBefore={ttData.avgTiktokFollowerCountBefore}
                    snsFollower={ttData.tiktokFollowerCount}
                    snsRate={ttData.tiktokRate}
                    avgComment={ttData.tiktokAvgComment}
                    avgLike={ttData.tiktokAvgLike}
                    snsListFollower={ttData.ttFollower}
                    snsListRate={ttData.ttRate}
                    snsListDate={ttData.ttDate}
                  />
                )}
                {!(
                  snsData.isRegistedInstagram ||
                  snsData.isRegistedYoutube ||
                  snsData.isRegistedTwitter ||
                  snsData.isRegistedTiktok
                ) && (
                  <div className={style['no-sns']}>
                    <div className={style['container-no-sns']}>
                      <div className={style['statistic']}>
                        <p>SNSは登録されていません</p>
                      </div>
                    </div>
                  </div>
                )}
              </>
            )}
          </div>
          {data?.offersLimited && data.offersLimited.length > 0 && (
            <div className={style['notes']}>
              <div className={style['pubprof-box__h']}>
                <div className={style['notice-header']}>
                  <p>クライアントからの評価 / レビュー</p>
                </div>
              </div>
              <div className={style['container']}>
                <ul className={style['pubprof-sideprof']}>
                  {data?.offersLimited.slice(0, 10).map((offer: any, key: number) => (
                    <li className={style['pubprof-review__item']} key={key}>
                      <div className={style['pubprof-review__head']}>
                        <div className={style['pubprof-rate']}>
                          <p className={`${style['pubprof-rate__star']} ${style[`rate${offer?.evaluation}0`]}`}>
                            ☆☆☆☆☆
                          </p>
                          <p className={style['pubprof-rate__num']}>
                            {offer?.evaluation.toLocaleString('en-US', {
                              minimumFractionDigits: 1,
                              maximumFractionDigits: 1,
                            })}
                          </p>
                        </div>
                      </div>
                      <p className={style['pubprof-review__text']}>{offer?.name}</p>
                    </li>
                  ))}
                </ul>
              </div>
            </div>
          )}
          <div className={style['skill-info']}>
            <h2 className={style['pubprof-box__skill-info']}>
              <p>{data?.model?.name ? data?.model?.name : 'xxx'}さんの</p>
              <p>実績・スキル情報</p>
            </h2>
          </div>
          {skills.length > 0 && (
            <ul className={style['pubprof-skill']}>
              {skills?.map((skill: any, index: number) => (
                <li className={style['pubprof-skill__item']} key={index}>
                  <div className={style['pubprof-skill__label']}>
                    <span>{getSkillName(skill?.skillGenreId)}</span>
                  </div>
                  <p className={style['pubprof-skill__title']}>{skill?.title ?? 'テストスキル02'}</p>
                  <div className={style['pubprof-skilltable']}>
                    <div className={style['pubprof-skilltable__row']}>
                      <p className={style['pubprof-skilltable__th']}>参考報酬</p>
                      {skill.referencePrice > 0 ? (
                        <p className={style['pubprof-skilltable__td']}>
                          {skill?.referencePrice.toLocaleString('en-US') + '円～' ?? '20,000円～'}
                        </p>
                      ) : (
                        <p className={style['pubprof-skilltable__td']}>0</p>
                      )}
                    </div>
                    <div className={style['pubprof-skilltable__row']}>
                      <p className={style['pubprof-skilltable__th']}>内容</p>
                      <p className={style['pubprof-skilltable__td']}>
                        {skill?.detail ??
                          'テストスキルの詳細テストスキルの詳細テストスキルの詳細テストスキルの詳細テストスキルの詳細テストスキルの詳細テストスキルの詳細テストスキルの詳細テストスキルの詳細テストスキルの詳細テストスキルの完了☆'}
                      </p>
                    </div>
                    <div className={style['pubprof-skilltable__row']}>
                      <p className={style['pubprof-skilltable__th']}>期間</p>
                      <p className={style['pubprof-skilltable__td']}>{skill?.period ?? '3時間'}</p>
                    </div>
                    <div className={style['pubprof-skilltable__row']}>
                      <p className={style['pubprof-skilltable__th']}>実績</p>
                      {skill?.achivementUrl != null && skill.achivementUrl != '' ? (
                        <p className={style['pubprof-skilltable__td']}>
                          <Link href={skill.achivementUrl}>
                            <a target="_blank" rel="noreferrer">
                              詳細を見る
                            </a>
                          </Link>
                        </p>
                      ) : (
                        <p className={style['pubprof-skilltable__td']}></p>
                      )}
                    </div>
                    <div className={style['pubprof-skilltable__row']}>
                      <p className={style['pubprof-skilltable__th']}>注意事項</p>
                      <p className={`${style['pubprof-skilltable__td']} ${style['no-border']}`}>
                        {skill?.caution ?? '交通費別途'}
                      </p>
                    </div>
                  </div>
                </li>
              ))}
            </ul>
          )}
          {skills.length == 0 && (
            <div className={style['container']}>
              <div className={style['statistic']}>
                <p>登録はまだありません</p>
              </div>
            </div>
          )}
          <ButtonArea
            data={data}
            isLikeModel={isLikeModel}
            onClickLikeModel={onClickLikeModel}
            onClickOffer={onClickOffer}
          ></ButtonArea>
        </div>
      </>
    )
  }
)

LimitedProfile.displayName = 'LimitedProfile'
export default LimitedProfile
