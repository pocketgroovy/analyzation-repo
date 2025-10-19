import React, { useEffect, useState } from 'react'
import style from './sideProfile.module.css'
import Link from 'next/link'
import { formtSilderImageUrl, getAge, getCountry } from '../../../../utils/formats'
import Cookies from 'js-cookie'
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome' // Import the FontAwesomeIcon component
import { faBookmark } from '@fortawesome/free-regular-svg-icons' // import the icons you need

export const numberWithCommas = (text: any) => {
  return text?.toString()?.replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}

export const SnsItem = ({ snsItem, snsFolowerCount, snsName, snsBaseURL }: any): JSX.Element => {
  return (
    <>
      {(snsItem == null || snsItem == '') ?
        <li className={style['pubprof-sidesns__item'] + ' ' + style[`${snsName}`]}>なし</li> :
        <Link href={`${snsBaseURL}${snsItem}`}>
          <a target="_blank" rel="noopener noreferrer">
            <li className={style['pubprof-sidesns__item'] + ' ' + style['on'] + ' ' + style[`${snsName}`]}>{snsFolowerCount == null ? 0 : numberWithCommas(snsFolowerCount)}</li>
          </a>
        </Link>
      }
    </>
  )
}

const LeftSideProfile = ({ data, showBenefits, showShare }: { data: any; showShare: any; showBenefits: any }) => {
  const [isLikeModel, setIsLikeModel] = useState<boolean>(data?.isLikeModel)
  const [isShowModalBookmark, setIsShowModalBookmark] = useState<boolean>(false)
  const model = data?.model
  const listSmallImage = data?.imageSmall?.bmsImageHash1

  const getGender = () => {
    switch (model?.gender) {
      case 'female':
        return '女性'
        break
      case 'male':
        return '男性';
        break;
      default:
        return '---'
    }
  }

  //get twitter button share
  useEffect(() => {
    const script = document.createElement('script')
    script.src = 'https://platform.twitter.com/widgets.js'
    document.getElementsByClassName('twitter-embed')[0]?.appendChild(script)
  })

  const onBookmarkModel = async () => {
    let xsrfToken = Cookies.get('XSRF-TOKEN')
    let sessionToken = Cookies.get('SESSION')
    let status
    if (isLikeModel) {
      status = 0
    } else status = 1
    let response = await fetch('/api/model', {
      method: 'POST',
      body: JSON.stringify({ modelId: data?.model?.userId, status: status, xsrfToken, sessionToken }),
    })
    //check if call api success
    if (200 == (response as any).status) {
      setIsLikeModel(!isLikeModel)
      setIsShowModalBookmark(true)
    }
  }

  return (
    <>
      <div className={style['area-pubprof-side']}>
        {isShowModalBookmark && (
          <div className={style['modal']}>
            <div className={style['modal-content']}>
              <div className={style['modal-body']}>
                {isLikeModel ? 'お気に入りリストに登録しました' : 'お気に入りリストから削除しました'}
              </div>
              <div className={style['modal-footer']}>
                <button
                  className={style['btn'] + ' ' + style['btn-primary']}
                  onClick={() => setIsShowModalBookmark(false)}
                >
                  はい
                </button>
              </div>
            </div>
          </div>
        )}
        <div className={style['area-pubprof-side__inner']}>
          <div className={style['pubprof-sidebox']}>
            <div
              className={[style['pubprof-sidebox__icon'], style['usrimg_s']].join(' ')}
              style={{ backgroundImage: `url(${formtSilderImageUrl(listSmallImage)})` }}
            ></div>
            <h1 className={style['pubprof-sidebox__name']}>{model?.name}</h1>
            <p className={style['pubprof-sidebox__genre']}>{data?.genre}</p>
            {/* first line of sns */}
            <ul className={style['pubprof-sidesns']}>
              {/* twitter */}
              <SnsItem
                snsItem={model?.twitterName}
                snsFolowerCount={model?.twitterFollowerCount}
                snsName={'twitter'}
                snsBaseURL={'https://twitter.com/'}
              />
              {/* instagram */}
              <SnsItem
                snsItem={model?.instagramAccount}
                snsFolowerCount={model?.instagramFollowerCount}
                snsName={'instagram'}
                snsBaseURL={'https://instagram.com/'}
              />
            </ul>
            {/* first line of sns */}
            <ul
              className={style['pubprof-sidesns']}
              style={data?.extendWebsiteBottom?.length > 0 ? { marginBottom: '.8rem' } : { marginBottom: '3.2rem' }}
            >
              {/* Youtube */}
              {model?.sns == null ?
                <li className={style['pubprof-sidesns__item'] + ' ' + style[`youtube`]}>なし</li> :
                <>
                  {model?.sns?.youtubeChannelUrl == null ?
                    <li className={style['pubprof-sidesns__item'] + ' ' + style[`youtube`]}>なし</li> :
                    <Link href={model?.sns?.youtubeChannelUrl}>
                      <a target="_blank" rel="noopener noreferrer">
                        <li className={style['pubprof-sidesns__item'] + ' ' + style['on'] + ' ' + style[`youtube`]}>
                          {model?.sns.youtubeChannelRegisteredCount == null ? 0 : numberWithCommas(model.sns.youtubeChannelRegisteredCount)}
                        </li>
                      </a>
                    </Link>
                  }
                </>
              }

              {/* Tiktok */}
              <SnsItem
                snsItem={model?.sns?.tiktokUserId}
                snsFolowerCount={model?.sns?.tiktokFollowerCount}
                snsName={'tiktok'}
                snsBaseURL={'https://www.tiktok.com/@'}
              />
              {/* Blog */}
              {(model?.blogUrl == null || model?.blogUrl == '') && (
                <li className={[style['pubprof-sidesns__item'], style[`blog`]].join(' ')}>なし</li>
              )}
              {model?.blogUrl != null && model?.blogUrl != '' && (
                <Link href={model?.blogUrl}>
                  <a target="_blank" rel="noopener noreferrer">
                    <li className={[style['pubprof-sidesns__item'], style['on'], style[`blog`]].join(' ')}>blog</li>
                  </a>
                </Link>
              )}
            </ul>
            {data?.extendWebsiteTop?.length > 0 && (
              <ul
                className={style['pubprof-sidesns']}
                style={data?.extendWebsiteTop.length > 0 ? { marginBottom: '.8rem' } : { marginBottom: '3.2rem' }}
              >
                {data?.extendWebsiteTop?.map((item: any, index: any) => {
                  return (
                    <Link key={index} href={item?.url}>
                      <a target="_blank" rel="noopener noreferrer">
                        <li
                          className={style['pubprof-sidesns__item'] + ' ' + style['on'] + ' ' + style[`extend`]}
                          style={{
                            background: `url(https://www.google.com/s2/favicons?domain=${item.url}) no-repeat left center/14px auto`,
                          }}
                        >
                          {numberWithCommas(item?.followerCount)}
                        </li>
                      </a>
                    </Link>
                  )
                })}
              </ul>
            )}
            {data?.extendWebsiteBottom?.length > 0 && (
              <ul className={style['pubprof-sidesns']}>
                {data?.extendWebsiteBottom?.map((item: any, index: any) => {
                  return (
                    <Link key={index} href={item?.url}>
                      <a target="_blank" rel="noopener noreferrer">
                        <li
                          className={style['pubprof-sidesns__item'] + ' ' + style['on'] + ' ' + style[`extend`]}
                          style={{
                            background: `url(https://www.google.com/s2/favicons?domain=${item?.url}) no-repeat left center/14px auto`,
                          }}
                        >
                          {numberWithCommas(item?.followerCount)}
                        </li>
                      </a>
                    </Link>
                  )
                })}
              </ul>
            )}
            <div className={style['pubprof-sidebtn']}>
              {data?.model?.logo != null && (
                <div className={style['pubprof-sidebtn__production_logo']}>
                  {data?.model?.logo?.castGenreImage == null ? (
                    <img
                      className={style['pubproof-sidebtn__production_logo__image']}
                      src="/images/enterprise/prod-noimage.png"
                      width="60"
                      height="60"
                    />
                  ) : (
                    <img
                      className={style['pubproof-sidebtn__production_logo__image']}
                      src={`/uploaded/castlist/${data?.model.logo.tagCastListId}/${data?.model.logo.castGenreImage}`}
                    />
                  )}
                  {data?.model?.logo?.urlCode != null && (
                    <Link href={`/castlist/${model.logo.urlCode}`}>
                      <a className={style['pubproof-sidebtn__production_logo__link']} target="blank">
                        所属キャスト一覧
                      </a>
                    </Link>
                  )}
                </div>
              )}
            </div>
            <ul className={style['pubprof-sideprof']}>
              <li className={style['pubprof-sideprof__item']}>
                <p className={style['pubprof-sideprof__th']}>キャスト名</p>
                <p className={style['pubprof-sideprof__td']}>{model?.name}</p>
              </li>
              <li className={style['pubprof-sideprof__item']}>
                <p className={style['pubprof-sideprof__th']}>生年月日</p>
                <p className={style['pubprof-sideprof__td']}>{getAge(model?.birthdate)}</p>
              </li>
              <li className={style['pubprof-sideprof__item']}>
                <p className={style['pubprof-sideprof__th']}>性別</p>
                <p className={style['pubprof-sideprof__td']}>{getGender()}</p>
              </li>
              <li className={style['pubprof-sideprof__item']}>
                <p className={style['pubprof-sideprof__th']}>在住</p>
                <p className={style['pubprof-sideprof__td']}>
                  {getCountry(model?.country, model?.currentPrefecturesId)}
                </p>
              </li>
              <li className={style['pubprof-sideprof__item']}>
                <p className={style['pubprof-sideprof__th']}>出身都道府県</p>
                <p className={style['pubprof-sideprof__td']}>{data?.prefectureLabel}</p>
              </li>
              <li className={style['pubprof-sideprof__item']}>
                <p className={style['pubprof-sideprof__th']}>職業</p>
                <p className={style['pubprof-sideprof__td']}>{model?.occupation || '---'}</p>
              </li>
              <li className={style['pubprof-sideprof__item']}>
                <p className={style['pubprof-sideprof__th']}>身長</p>
                <p className={style['pubprof-sideprof__td']}>
                  {model?.height && model?.height > 1 ? model?.height + 'cm' : '--- cm'}
                </p>
              </li>
            </ul>
          </div>
          {!data.role && (!data.isAlliance || (data.isAlliance && data.isAllianceCast)) ? (
            <div className={style['pubprof-fa']}>
              <div className={style['pubprof-fav__flex']} onClick={() => showBenefits()}>
                <a className={style['pubprof-fav__btn']}>
                  <FontAwesomeIcon style={{ fontSize: '18px' }} icon={faBookmark}></FontAwesomeIcon>
                </a>
                <a className={style['pubprof-fav__text']}>お気に入りに追加</a>
                <span className={style['pubprof-fav__btn__tips']}>お気に入りリストに追加登録します。</span>
              </div>
            </div>
          ) : null}
          {data.role && (!data.isAlliance || (data.isAlliance && data.isAllianceCast)) ? (
            <div className={style['pubprof-fa']}>
              {!data?.isLogin && (
                <div className={style['pubprof-fav__flex']} onClick={() => showBenefits()}>
                  <a className={style['pubprof-fav__btn']}>
                    <FontAwesomeIcon style={{ fontSize: '18px' }} icon={faBookmark}></FontAwesomeIcon>
                  </a>
                  <a className={style['pubprof-fav__text']}>お気に入りに追加</a>
                  <span className={style['pubprof-fav__btn__tips']}>お気に入りリストに追加登録します。</span>
                </div>
              )}
              {data?.isLogin && (
                <div className={style['pubprof-fav__flex']} onClick={onBookmarkModel}>
                  <a
                    className={
                      isLikeModel ? style['pubprof-fav__btn'] + ' ' + style['active'] : style['pubprof-fav__btn']
                    }
                  >
                    <FontAwesomeIcon style={{ fontSize: '18px' }} icon={faBookmark}></FontAwesomeIcon>
                    {/* <i className={style['far'] + ' ' + style['fa-bookmark'] + ' ' + style['fg-lg']}></i> */}
                    {/* <img
                  src="https://cdn-user-icons.flaticon.com/68426/68426858/1649833807812.svg?token=exp=1649834714~hmac=7f5b379154335323916724f601200ee3"
                  alt=""
                  width="20px"
                  height="18px"
                /> */}
                  </a>
                  {isLikeModel ? (
                    <a className={style['pubprof-fav__text']}>お気に入りに追加済み</a>
                  ) : (
                    <a className={style['pubprof-fav__text'] + ' ' + style['active']}>お気に入りに追加</a>
                  )}
                  {isLikeModel ? (
                    <span className={style['pubprof-fav__btn__tips']}>お気に入りリストから削除します。</span>
                  ) : (
                    <span className={style['pubprof-fav__btn__tips']}>お気に入りリストに追加登録します。</span>
                  )}
                </div>
              )}
            </div>
          ) : null}
          <div className={style['pubprof-share']}>
            <ul className={style['pubprof-share__list']}>
              <li className={style['pubprof-share__list__item']}>
                <iframe
                  src={`https://www.facebook.com/plugins/like.php?href=https://cloudcasting.jp/profile/MzE3Njk4f70&width=161&layout=button&action=like&size=small&show_faces=false&share=true&height=46&appId`}
                  width="136"
                  height="65"
                  style={{ border: 'none', overflow: 'hidden' }}
                  scrolling="no"
                  allowTransparency={true}
                  allow="encrypted-media"
                ></iframe>
              </li>
              <li className={style['pubprof-share__list__item'] + ' ' + 'twitter-embed'}>
                <a
                  href={`https://twitter.com/share?ref_src=twsrc%5Etfw&amp;url=https://cloudcasting.jp/profile/${model?.profileCode}`}
                  className="twitter-share-button"
                  data-show-count="false"
                >
                  Tweet
                </a>
              </li>
              <li className={style['pubprof-share__list__item']}>
                <a onClick={() => showShare(true)} className={style['pubprof-share__share']}>
                  SHARE
                </a>
              </li>
            </ul>
            <img
              src="/images/client/pubprof/poweredby.png"
              srcSet="/images/client/pubprof/poweredby.png 1x,/images/client/pubprof/poweredby_2x.png 2x"
              width="186"
              height="13"
              alt=""
            />
          </div>
        </div>
      </div>
    </>
  )
}

export default LeftSideProfile
