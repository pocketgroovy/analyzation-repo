import style from './style/cardResult.module.css'

import {
  changeUrlImageToIcon,
  calcAge,
  getExtendWebsiteUrls,
  getExtendWebsiteFollowerCounts,
  getCountExtendWebsites,
} from 'utils/formats'
import { castGenreValue, prefectureValue, genderJa, getBirthplace } from 'utils/myPage'
import { countryValue } from 'utils/jobConstant'
import homeResource from 'services/homeResource'
import { useState } from 'react'
import AlertMessage from './alertMessage'
import LoadingModal from '~/common/Loading/LoadingModal'
import React from 'react'

const CardResult = React.memo(({ dataUser, castData }: any) => {
  const [showLoading, setShowLoading] = useState(false)
  const [success, setSuccess] = useState(false)
  const [error, setError] = useState(false)
  const pageChange = (path: any, profileCode: any) => {
    const castBijinProfile = path + profileCode
    window.open(castBijinProfile, '_blank')
  }

  const displayCastGenre = (castData: any) => {
    var castGenreText = ''
    for (var i = 0; i < castData?.castGenreIdList?.length; i++) {
      if (i == castData?.castGenreIdList.length - 1) {
        castGenreText += castGenreValue[castData?.castGenreIdList[i]]
      } else {
        castGenreText += castGenreValue[castData?.castGenreIdList[i]] + ' / '
      }
    }
    return castGenreText
  }

  const offerClick = (modelProfileCode: string, role: string) => {
    if (!role) {
      setTimeout(() => {
        window.location.pathname = '/client/login-form'
      }, 500)
    } else {
      setTimeout(() => {
        window.location.href = '/client/cast-offer?casts=' + modelProfileCode
      }, 500)
    }
  }
  const modelLikeClick = (modelId: any, role: any) => {
    if (!role) {
      setTimeout(() => {
        window.location.pathname = '/client/login-form'
      }, 500)
    } else {
      setTimeout(() => {
        addModelLike(modelId, 1)
      }, 500)
    }
  }

  const addModelLike = async (modelIds: any, statusValue: any) => {
    const res = await homeResource.updateModelLike(statusValue, modelIds)
    if (res?.status == 200) {
      setSuccess(true)
      setShowLoading(false)
    } else {
      setError(true)
      setShowLoading(false)
    }
  }

  return (
    <>
      {showLoading && <LoadingModal show={showLoading} />}
      {success && <AlertMessage open={success} onClose={() => setSuccess(false)} type="200" />}
      {error && <AlertMessage open={error} onClose={() => setError(false)} type="500" />}
      <li className={style['cast-search-list__card']}>
        <div className={style['cast-search-list__card__pic']}>
          <div
            className={`${style['cast-search-list__card__icon']} ${style['usrimg_c']}`}
            style={{ cursor: 'pointer', backgroundImage: `url(${changeUrlImageToIcon(castData?.bmsImageHash1)})` }}
            onClick={() => pageChange('/profile/', castData?.profileCode)}
          >
            {castData?.logo != null && castData?.logo.castGenreImage === null && (
              <div
                className={style['cast-search-list__card__production']}
                style={{ backgroundImage: `url('/images/FE/client/search/prod-noimage.png')` }}
              ></div>
            )}
            {castData?.logo != null && castData?.logo.castGenreImage !== null && (
              <div
                className={style['cast-search-list__card__production']}
                style={{
                  backgroundImage: `url('/uploaded/castlist/${castData?.logo.tagCastListId}/${castData?.logo.castGenreImage}')`,
                }}
              ></div>
            )}
          </div>
        </div>
        <div className={style['cast-search-list__card__main']}>
          <a
            href={`/profile/${castData?.profileCode}`}
            className={style['cast-search-list__card__name']}
            target="_blank"
            rel="noreferrer"
          >
            {castData?.name}
          </a>
          {castData?.catchCopy != null && (
            <p className={style['cast-search-list__card__catch']}>{castData?.catchCopy}</p>
          )}
          <p className={style['cast-search-list__card__genre']}>
            {prefectureValue[castData?.currentPrefecturesId]} / {displayCastGenre(castData)}
          </p>
          <p className={style['cast-search-list__card__profile']}>
            {castData?.currentPrefecturesId != 0 && <span>{prefectureValue[castData?.currentPrefecturesId]}</span>}
            {castData?.currentPrefecturesId == 0 && <span>{''}</span>}
            {castData?.country && <span>{countryValue[castData?.country]}</span>}
            {castData?.birthdate != null && <span>{calcAge(castData?.birthdate)}</span>}
            {castData?.birthdate == null && <span>{'---'}</span>}
            {castData?.height > 0 && <span>{castData?.height} cm</span>}
            {castData?.height == 0 && <span>{'---'}</span>}
            {castData?.gender != null && <span>{genderJa(castData?.gender)}</span>}
            {castData?.gender == null && <span>{'---'}</span>}
          </p>
          <p className={style['cast-search-list__card__birthplace']}>
            出身：
            {castData?.prefectureId != 0 && <span>{getBirthplace(castData?.prefectureId)}</span>}
            {castData?.prefectureId == 0 && <span>{''}</span>}
          </p>
          <ul className={style['cast-search-list__sidesns']}>
            {castData?.twitterFollowerCount != null && castData?.twitterName != null && castData?.twitterName != '' && (
              <li className={`${style['cast-search-list__sidesns__item']} ${style['on']} ${style['twitter']}`}>
                <a href={`https://twitter.com/${castData?.twitterName}`} target="_blank" rel="noreferrer">
                  {castData?.twitterFollowerCount.toLocaleString('en-US')}
                </a>
              </li>
            )}
            {(castData?.twitterFollowerCount == null ||
              castData?.twitterName == null ||
              castData?.twitterName == '') && (
              <li className={`${style['cast-search-list__sidesns__item']} ${style['twitter']}`}>なし</li>
            )}
            {castData?.instagramFollowerCount != null &&
              castData?.instagramAccount != null &&
              castData?.instagramAccount != '' && (
                <li className={`${style['cast-search-list__sidesns__item']} ${style['on']} ${style['instagram']}`}>
                  <a target="_blank" rel="noreferrer" href={`https://www.instagram.com/${castData?.instagramAccount}`}>
                    {castData?.instagramFollowerCount.toLocaleString('en-US')}
                  </a>
                </li>
              )}
            {(castData?.instagramFollowerCount == null ||
              castData?.instagramAccount == null ||
              castData?.instagramAccount == '') && (
              <li className={`${style['cast-search-list__sidesns__item']} ${style['instagram']}`} ng-bind="'なし'">
                なし
              </li>
            )}
            {castData?.youtubeChannelUrl != null &&
              castData?.youtubeChannelUrl != '' &&
              castData?.youtubeChannelRegisteredCount != null && (
                <li className={`${style['cast-search-list__sidesns__item']} ${style['on']} ${style['youtube']}`}>
                  <a href={`${castData?.youtubeChannelUrl}`} target="_blank" rel="noreferrer">
                    {castData?.youtubeChannelRegisteredCount.toLocaleString('en-US')}
                  </a>
                </li>
              )}
            {(castData?.youtubeChannelRegisteredCount == null ||
              castData?.youtubeChannelUrl == null ||
              castData?.youtubeChannelUrl == '') && (
              <li className={`${style['cast-search-list__sidesns__item']} ${style['youtube']}`} ng-if="">
                なし
              </li>
            )}
            {castData?.tiktokUserId != null &&
              castData?.tiktokUserId != '' &&
              castData?.tiktokFollowerCount != null && (
                <li className={`${style['cast-search-list__sidesns__item']} ${style['on']} ${style['tiktok']}`}>
                  <a href={`https://www.tiktok.com/@${castData?.tiktokUserId}`} target="_blank" rel="noreferrer">
                    {castData?.tiktokFollowerCount.toLocaleString('en-US')}
                  </a>
                </li>
              )}
            {(castData?.tiktokFollowerCount == null ||
              castData?.tiktokUserId == null ||
              castData?.tiktokUserId == '') && (
              <li className={`${style['cast-search-list__sidesns__item']} ${style['tiktok']}`}>なし</li>
            )}
          </ul>
          <ul className={style['cast-search-list__sidesns']}>
            {getCountExtendWebsites(castData?.extendWebsiteUrls) > 0 &&
              castData?.extendWebsiteUrls.split(',').map((url: string, index: number) => (
                <li
                  key={index}
                  style={{
                    background: `url(https://www.google.com/s2/favicons?domain=${getExtendWebsiteUrls(
                      castData?.extendWebsiteUrls,
                      index
                    )}) no-repeat left 1px center/16px auto`,
                  }}
                  className={`${style['cast-search-list__sidesns__item']} ${style['on']}`}
                >
                  <a href={getExtendWebsiteUrls(castData?.extendWebsiteUrls, index)} target="_blank" rel="noreferrer">
                    {getExtendWebsiteFollowerCounts(castData?.extendWebsiteFollowerCounts, index).toLocaleString(
                      'en-US'
                    )}
                  </a>
                </li>
              ))}
          </ul>
        </div>
        <div className={style['cast-search-list__card__btn-area']}>
          <div className={`${style['cast-search-list__card__btn']} ${style['cast-search-list__card__btn--green']}`}>
            <div
              className={style['cast-search-list__card__btn_link']}
              onClick={() => {
                offerClick(castData?.profileCode, dataUser?.role)
              }}
            >
              仕事を依頼する
            </div>
          </div>
          <div className={`${style['cast-search-list__card__btn']} ${style['cast-search-list__card__btn--white']}`}>
            <div
              className={style['cast-search-list__card__btn_link']}
              onClick={() => {
                setShowLoading(true)
                modelLikeClick(castData?.userId, dataUser?.role)
              }}
            >
              お気に入りに追加
            </div>
          </div>
        </div>
      </li>
    </>
  )
})
CardResult.displayName = 'CardResult'

export default CardResult
