import { useEffect, useState } from 'react'
import style from './style/rightContent.module.css'
import { getAge, getCountry } from 'utils/formats'
import Link from 'next/link'
import LoginBanner from './loginBanner'

export type Props = {
  data: any
  profileCode: any
  isLogin: any
  alliance: any
  goToTab: any
}

export const numberWithCommas = (text: any) => {
  return text?.toString()?.replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}

export const SnsItem = ({ snsItem, snsFolowerCount, snsName, snsBaseURL }: any): JSX.Element => {
  return (
    <>
      {snsItem == null || snsItem == '' ? (
        <li className={style['pubprof-sidesns__item'] + ' ' + style[`${snsName}`]}>なし</li>
      ) : (
        <Link href={`${snsBaseURL}${snsItem}`}>
          <a target="_blank" rel="noopener noreferrer">
            <li className={style['pubprof-sidesns__item'] + ' ' + style['on'] + ' ' + style[`${snsName}`]}>
              {snsFolowerCount == null ? 0 : numberWithCommas(snsFolowerCount)}
            </li>
          </a>
        </Link>
      )}
    </>
  )
}

const RightContent = ({ data, profileCode, isLogin, alliance, goToTab }: Props) => {
  const model = data?.model
  const [productionName, setProductionName] = useState(data?.model?.affiliatedProduction)
  const [affiliatedProduction, setProductionAffiliation] = useState(data?.model?.affiliatedProduction)
  const getGender = () => {
    switch (model?.gender) {
      case 'female':
        return '女性'
      case 'male':
        return '男性'
      default:
        return '---'
    }
  }
  const [basicInfo, setBasicInfo] = useState([])

  useEffect(() => {
    const script = document.createElement('script')
    script.src = 'https://platform.twitter.com/widgets.js'
    document.getElementsByClassName('twitter-embed')[0]?.appendChild(script)
  }, [])


  useEffect(() => {
    // Simulating data fetch
      let allianceProfileLimited = data?.allianceProfile
      if (allianceProfileLimited) {
        if (allianceProfileLimited.basicInfo) {
          setBasicInfo(allianceProfileLimited.basicInfo.split(',').map((item: string) => item === '1'))
        }
      }

  }, [data]);

  return (
    <>
      <div className={style['right-content']}>
        <div className={`${style['pc']} ${style['pubprof-sidebox__name-sp']}`}>
          <h1 className={style['pubprof-sidebox__name']}>{model?.name}</h1>
          <p className={style['pubprof-sidebox__profile-code']}>プロフィールコード：{profileCode}</p>
          {/* tag */}
          <ul className={style['pubprof-tags']}>
            {data?.model?.genretags.length > 0 &&
              data?.model?.genretags.map(
                (tag: any) =>
                  tag.negativeFlag !== 1 &&
                  tag.mainImg != null && (
                    <li key={tag.id} className={style['pubprof-tags__item']}>
                      <img src={`/uploaded/genre/${tag.id}/${tag.mainImg}`} alt="" />
                    </li>
                  )
              )}
          </ul>
        </div>
        {(alliance && basicInfo && basicInfo.every(b => b === true)) && (<ul className={[style['pubprof-sideprof'], style['no-border-bottom']].join(' ')}>
        </ul>)}
        {(!alliance || !basicInfo || !(basicInfo && basicInfo.every(b => b === true))) && (<ul className={style['pubprof-sideprof']}>
          {(!alliance || !(basicInfo && basicInfo[0])) && (<li className={style['pubprof-sideprof__item']}>
            <p className={style['pubprof-sideprof__th']}>生年月日</p>
            <p className={style['pubprof-sideprof__td']}>{getAge(model?.birthdate)}</p>
          </li>)}
          {(!alliance || !(basicInfo && basicInfo[1])) && (<li className={style['pubprof-sideprof__item']}>
            <p className={style['pubprof-sideprof__th']}>性別</p>
            <p className={style['pubprof-sideprof__td']}>{getGender()}</p>
          </li>)}
          {(!alliance || !(basicInfo && basicInfo[2])) && (<li className={style['pubprof-sideprof__item']}>
            <p className={style['pubprof-sideprof__th']}>在住</p>
            <p className={style['pubprof-sideprof__td']}>{getCountry(model?.country, model?.currentPrefecturesId)}</p>
          </li>)}
          {(!alliance || !(basicInfo && basicInfo[3])) && (<li className={style['pubprof-sideprof__item']}>
            <p className={style['pubprof-sideprof__th']}>出身都道府県</p>
            <p className={style['pubprof-sideprof__td']}>{data?.prefectureLabel}</p>
          </li>)}
          {(!alliance || !(basicInfo && basicInfo[4])) && (<li className={style['pubprof-sideprof__item']}>
            <p className={style['pubprof-sideprof__th']}>職業</p>
            <p className={style['pubprof-sideprof__td']}>{model?.occupation || '---'}</p>
          </li>)}
          {(!alliance || !(basicInfo && basicInfo[5])) && (<li className={style['pubprof-sideprof__item']}>
            <p className={style['pubprof-sideprof__th']}>身長</p>
            <p className={style['pubprof-sideprof__td']}>
              {model?.height && model?.height > 1 ? model?.height + 'cm' : '--- cm'}
            </p>
          </li>)}
          {(!alliance || !(basicInfo && basicInfo[6])) && (<li className={style['pubprof-sideprof__item']}>
            <p className={style['pubprof-sideprof__th']}>SNS</p>
            <p className={style['pubprof-sideprof__td']}>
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
                {/* Youtube */}
                {model?.sns == null ? (
                  <li className={style['pubprof-sidesns__item'] + ' ' + style[`youtube`]}>なし</li>
                ) : (
                  <>
                    {model?.sns?.youtubeChannelUrl == null ? (
                      <li className={style['pubprof-sidesns__item'] + ' ' + style[`youtube`]}>なし</li>
                    ) : (
                      <Link href={model?.sns?.youtubeChannelUrl}>
                        <a target="_blank" rel="noopener noreferrer">
                          <li className={style['pubprof-sidesns__item'] + ' ' + style['on'] + ' ' + style[`youtube`]}>
                            {model?.sns.youtubeChannelRegisteredCount == null
                              ? 0
                              : numberWithCommas(model.sns.youtubeChannelRegisteredCount)}
                          </li>
                        </a>
                      </Link>
                    )}
                  </>
                )}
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
                {data?.extendWebsiteTop?.length > 0 && (
                  <>
                    {data?.extendWebsiteTop?.map((item: any, index: any) => {
                      return (
                        <>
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
                        </>
                      )
                    })}
                  </>
                )}
                {data?.extendWebsiteBottom?.length > 0 && (
                  <>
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
                  </>
                )}
              </ul>
            </p>
          </li>)}
          {(!alliance || !(basicInfo && basicInfo[7])) && (<li className={style['pubprof-sideprof__item']}>
            <p className={style['pubprof-sideprof__th']}>所属プロダクション</p>
            <p className={style['pubprof-sideprof__td']}>
              <div className={style['production']}>
                <div className={style['production-name-area']}>
                  {data?.model?.logo != null && data?.model?.logo?.urlCode != null && (
                    <Link href={`/castlist/${model.logo.urlCode}`}>
                      <a className={style['pubproof-sidebtn__production_logo__link']} target="blank">
                        {productionName == null || productionName == '' ? '所属キャスト一覧' : productionName}
                      </a>
                    </Link>
                  )}
                  {data?.model?.logo != null && data?.model?.logo?.urlCode == null && (
                    <p className={style['production-name']}>
                      {productionName == null || productionName == '' ? '---' : productionName}
                    </p>
                  )}
                  {data?.model?.logo == null && (
                    <p className={style['production-name']}>
                      {productionName == null || productionName == '' ? '---' : productionName}
                    </p>
                  )}
                </div>
                {data?.model?.logo != null && (
                  <div className={style['logo-image']}>
                    {data?.model?.logo?.castGenreImage == null ? (
                      <div
                        className={style['pubproof-sidebtn__production_logo__image']}
                        style={{
                          width: '60px',
                          height: '60px',
                          backgroundImage: `url('/images/FE/cast/profile/prod-noimage.png')`,
                        }}
                      ></div>
                    ) : (
                      <img
                        alt=""
                        className={style['pubproof-sidebtn__production_logo__image']}
                        src={`/uploaded/castlist/${data?.model?.logo?.tagCastListId}/${data?.model?.logo?.castGenreImage}`}
                      />
                    )}
                  </div>
                )}
              </div>
            </p>
          </li>)}
        </ul>)}
        {!alliance && (
          <div className={style['login-banner']}>
            <LoginBanner isLogin={isLogin} goToTab={goToTab} />
          </div>
        )}
      </div>
    </>
  )
}

export default RightContent
