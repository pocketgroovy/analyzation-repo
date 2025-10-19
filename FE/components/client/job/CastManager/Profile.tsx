import moment from 'moment'
import { useState } from 'react'
import nl2br from 'react-nl2br'
import clientResource from 'services/clientResource'
import { formatCurrency } from 'utils/formats'
import { countryValue, displayCastGenre, genderValue, prefectureValue } from 'utils/jobConstant'
import ErrorMessage from '~/client/error/ErrorMessage'
import style from './styleCastManager.module.css'

const Profile = ({ data }: any) => {
  const [showMore, setShowMore] = useState(false)
  const [success, setSuccess] = useState(false)
  let genretagImgArray = []
  let genretagArray = []
  let negativeImgArray = []
  let blacklistFlag = false
  for (let i = 0; i < data?.genretags?.length; i++) {
    if (data?.genretags[i]?.displayAreaCastManagement != 0) {
      if (data?.genretags[i]?.negativeFlag == 1) {
        negativeImgArray.push(data?.genretags[i])
        blacklistFlag = true
      } else {
        if (data?.genretags[i]?.mainImg != null) {
          if (genretagImgArray?.length < 3) {
            genretagImgArray.push(data?.genretags[i])
          } else {
            genretagArray.push(data?.genretags[i])
          }
        } else {
          genretagArray.push(data?.genretags[i])
        }
      }
    }
  }
  let genretagImg = genretagImgArray.sort((a, b) => {
    if (a.upddate < b.upddate) return 1
    if (a.upddate > b.upddate) return -1
    return 0
  })
  let genretag = genretagArray.sort((a, b) => {
    if (a.upddate < b.upddate) return 1
    if (a.upddate > b.upddate) return -1
    return 0
  })

  const productionCheck = (model: any) => {
    if (model?.productionAffiliation) {
      if (model?.productionName == null || model?.productionName == '') {
        return '---'
      } else {
        return model?.productionName
      }
    } else {
      return 'なし'
    }
  }
  const modelLikeClick = () => {
    let modelIds = []
    modelIds.push(data?.userId)

    addModelLike(modelIds, 1)
  }

  const addModelLike = async (modelIds: any, statusValuea: number) => {
    let result = await clientResource.updateModelLike(modelIds, statusValuea)
    if (result.status == 200) {
      setSuccess(true)
    }
  }

  const handleYoutubeUrl = (youtubeUrl: any) => {
    try {
      var regExp = new RegExp( "https://youtu.be/", "g" ) ;
      var youtubeId = youtubeUrl.replace(regExp,"");
      if(youtubeId == youtubeUrl){
        regExp = new RegExp( "http://youtu.be/", "g" ) ;
        youtubeId = youtubeUrl.replace(regExp,"");
      }
      if(youtubeId == youtubeUrl){
        youtubeId = youtubeUrl.match(/\?v=([^&]+)/);
        return "https://www.youtube.com/embed/" + youtubeId[1] + "?autoplay=1";
      }
      return "https://www.youtube.com/embed/" + youtubeId + "?autoplay=1";
    } catch (error) {
      return undefined;
    }
  }

  const handleYoutubeImg = (youtubeUrl: any) => {
    try {
      var regExp = new RegExp( "https://youtu.be/", "g" ) ;
      var youtubeId = youtubeUrl.replace(regExp,"");
      if(youtubeId == youtubeUrl){
        regExp = new RegExp( "http://youtu.be/", "g" ) ;
        youtubeId = youtubeUrl.replace(regExp,"");
      }
      if(youtubeId == youtubeUrl){
        youtubeId = youtubeUrl.match(/\?v=([^&]+)/);
        return "http://i.ytimg.com/vi/" + youtubeId[1] + "/mqdefault.jpg";
      }
      return "http://i.ytimg.com/vi/" + youtubeId + "/mqdefault.jpg";
    } catch (error) {
      return undefined;
    }
  }

  return (
    <>
      <div className={style['offerCast-right__profile']}>
        <div className={style['offerCast-right__profile--inner']}>
          <div className={style['offerCast-right__profile--col1']}>
            <div className={style['offer-Cast__index']}>
              <a href={`/profile/${data?.profileCode}`} target="_brank">
                <div
                  className={`${style['offer-Cast__thumb']} ${style['usrimg_c']}`}
                  style={{ backgroundImage: `url(${data?.imagePath})` }}
                ></div>
              </a>
              <div className={style['offer-Cast__name']}>
                <div className={style['offer-Cast__name--name']}>{data?.nickname}</div>
                <div className={style['offer-Cast__detail']}>
                  <dl>
                    <dt>プロフィールコード:</dt>
                    <dd>{data?.profileCode}</dd>
                  </dl>
                  <dl>
                    <dt>{data?.currentPrefecturesId ? prefectureValue[data?.currentPrefecturesId] : ' --- '}:　</dt>
                    <dd>
                      {data?.gender ? genderValue[data?.gender] : ' --- '}({data?.age > 0 ? data?.age : ' --- '}歳)
                    </dd>
                  </dl>
                  <dl>
                    <dt>{displayCastGenre(data)}</dt>
                  </dl>
                </div>

                <div className={style['offer-Cast__sns']}>
                  <div className={style['offer-Cast__sns__twitter']}>
                    {data?.twitterFollowerCount != null && data?.twitterName != null && (
                      <p className={`${style['offer-Cast__sns__twitter__item']} ${style['on']}`}>
                        <a href={`https://twitter.com/${data?.twitterName}`} target="_blank" rel="noreferrer">
                          {formatCurrency(data?.twitterFollowerCount)}
                        </a>
                      </p>
                    )}
                    {data?.twitterFollowerCount != null && data?.twitterName == null && (
                      <p className={style['offer-Cast__sns__twitter__item']}>
                        {formatCurrency(data?.twitterFollowerCount)}
                      </p>
                    )}
                    {data?.twitterFollowerCount == null && (
                      <p className={style['offer-Cast__sns__twitter__item']}>なし</p>
                    )}
                  </div>
                  <div className={style['offer-Cast__sns__instagram']}>
                    {data?.instagramFollowerCount != null && data?.instagramAccount != null && (
                      <p className={`${style['offer-Cast__sns__instagram__item']} ${style['on']}`}>
                        <a href={`https://www.instagram.com/${data?.instagramAccount}`} rel="noreferrer" target="_blank">
                          {formatCurrency(data?.instagramFollowerCount)}
                        </a>
                      </p>
                    )}
                    {data?.instagramFollowerCount != null && data?.instagramAccount == null && (
                      <p className={style['offer-Cast__sns__instagram__item']}>
                        {formatCurrency(data?.instagramFollowerCount)}
                      </p>
                    )}
                    {data?.instagramFollowerCount == null && (
                      <p className={style['offer-Cast__sns__instagram__item']}>なし</p>
                    )}
                  </div>
                </div>
                <div className={style['offer-Cast__sns']}>
                  {/* TODO YOUTUBEアイコン設定 */}
                  <div className={style['offer-Cast__sns__youtube']}>
                    {data?.youtubeChannelUrl != null && data?.youtubeChannelRegisteredCount != null && (
                      <p className={`${style['offer-Cast__sns__youtube__item']} ${style['on']}`}>
                        <a href={data?.youtubeChannelUrl} target="_blank" rel="noreferrer">
                          {formatCurrency(data?.youtubeChannelRegisteredCount)}
                        </a>
                      </p>
                    )}
                    {data?.youtubeChannelRegisteredCount != null && data?.youtubeChannelUrl == null && (
                      <p className={style['offer-Cast__sns__youtube__item']}>
                        {formatCurrency(data?.youtubeChannelRegisteredCount)}
                      </p>
                    )}
                    {data?.youtubeChannelRegisteredCount == null && (
                      <p className={style['offer-Cast__sns__youtube__item']}>なし</p>
                    )}
                  </div>
                  {/* TikTokアイコン設定 */}
                  <div className={style['offer-Cast__sns__tiktok']}>
                    {data?.tiktokUserId != null && data?.tiktokFollowerCount != null && (
                      <p className={`${style['offer-Cast__sns__tiktok__item']} ${style['on']}`}>
                        <a href={`https://www.tiktok.com/@${data?.tiktokUserId}`} rel="noreferrer" target="_blank">
                          {formatCurrency(data?.tiktokFollowerCount)}
                        </a>
                      </p>
                    )}
                    {data?.tiktokFollowerCount != null && data?.tiktokUserId == null && (
                      <p className={style['offer-Cast__sns__tiktok__item']}>
                        {formatCurrency(data?.tiktokFollowerCount)}
                      </p>
                    )}
                    {data?.tiktokFollowerCount == null && <p className={style['offer-Cast__sns__tiktok__item']}>なし</p>}
                  </div>
                  {/* BLOGアイコン設定  */}
                  <div className={style['offer-Cast__sns__blog']}>
                    {data?.tiktokUserId != null && data?.tiktokFollowerCount != null && (
                      <p className={`${style['offer-Cast__sns__blog__item']} ${style['on']}`}>
                        <a href={`https://www.tiktok.com/@${data?.tiktokUserId}`} target="_blank" rel="noreferrer">
                          {formatCurrency(data?.tiktokFollowerCount)}
                        </a>
                      </p>
                    )}
                    {data?.tiktokFollowerCount != null && data?.tiktokUserId == null && (
                      <p className={style['offer-Cast__sns__blog__item']}>{formatCurrency(data?.tiktokFollowerCount)}</p>
                    )}
                    {data?.tiktokFollowerCount == null && <p className={style['offer-Cast__sns__blog__item']}>なし</p>}
                  </div>
                </div>

                {data?.logo != null && (
                  <div className={style['offer-Cast__production_logo']}>
                    {data?.logo?.castGenreImage == null && (
                      <img
                        className={style['offer-Cast__production_logo__image']}
                        src="/images/enterprise/prod-noimage.png"
                      />
                    )}
                    {data?.logo?.castGenreImage != null && (
                      <img
                        className={style['offer-Cast__production_logo__image']}
                        src={`/uploaded/castlist/${data?.logo.tagCastListId}/${data?.logo.castGenreImage}`}
                      />
                    )}
                    {data?.logo?.urlCode != null && (
                      <a
                        className={style['offer-Cast__production_logo__link']}
                        href={`/castlist/${data?.logo.urlCode}`}
                        target="blank"
                      >
                        所属キャスト一覧
                      </a>
                    )}
                  </div>
                )}
              </div>
            </div>
          </div>
          <ul className={`${style['lp-prof-tags']} ${style['sp']}`}>
            {genretagImg.map((item: any, index: number) => {
              return (
                <li key={index} className={style['lp-prof-tags__item']}>
                  <a>
                    <img src={`/uploaded/genre/${item.id}/${item.mainImg}`} alt="" />
                  </a>
                </li>
              )
            })}
          </ul>
          <ul className={`${style['castdata-tags']} ${style['sp']}`}>
            {genretag.map((item: any) => {
              if (item.displayAreaCastManagement == 1)
                return (
                  <li className={style['castdata-tags__item']}>
                    <a>{item.name}</a>
                  </li>
                )
            })}
          </ul>
          <div className={`${style['offerCast-right__profile--col2']} ${style['tags-item']}`}>
            <div className={style['negative-tag']} style={{ display: blacklistFlag ? 'block' : 'none' }}>
              <p className={style['negative-tag__h']}>起用時の注意</p>
              <p className={style['negative-tag__text']}>このキャストは過去に以下の注意を受けた実績があります。</p>
              <div className={style['negative-tag__tag']}>
                {negativeImgArray.map((item: any, index: number) => {
                  return (
                    <div key={index} className={style['negative-tag__tag__item']}>
                      <p style={{ display: item.mainImg != null ? 'block' : 'none' }}>
                        <a>
                          <img src={`/uploaded/genre/${item.id}/${item.mainImg}`} alt="" />
                        </a>
                      </p>
                    </div>
                  )
                })}
              </div>
              <p className={style['negative-tag__text2']}>
                起用を検討される場合は、事前に依頼内容の確認を行った上で選考を進めてください。
              </p>
              <p className={style['negative-tag__link']}>
                <a href="https://guide.cloudcasting.jp/attention-icon/" rel="noreferrer" target="_blank">注意キャストに対する対処法について≫</a>
              </p>
            </div>
            <div className={style['basic-info']}>
              <p>基本情報</p>
            </div>
            <div className={style['basic-info__detail']}>
              <dl>
                <dt>キャスト名</dt>
                <dd>{data?.nickname}</dd>
              </dl>
              <dl>
                <dt>生年月日</dt>
                {data?.birthdate ? (
                  <dd>
                    {moment(data?.birthdate).format('YYYY-MM-DD')}({data?.age}歳)
                  </dd>
                ) : (
                  <dd>--- ( --- 歳 )</dd>
                )}
              </dl>
              <dl>
                <dt>性別</dt>
                {data?.gender ? <dd>{genderValue[data?.gender]}</dd> : <dd>---</dd>}
              </dl>
              <dl>
                <dt>在住</dt>
                {(data?.country && data?.country != 'JP') && <dd>{countryValue[data?.country]}</dd>}
                {data?.currentPrefecturesId && (!data?.country || data?.country == 'JP') ? (
                  <dd>{(!data?.country ? '' : countryValue[data?.country]) + ' ' + prefectureValue[data?.currentPrefecturesId]}</dd>
                ) : null}
                {!data?.currentPrefecturesId && (!data?.country || data?.country == 'JP') ? <dd>{countryValue[data?.country]}---</dd> : null}
              </dl>
              <dl>
                <dt>出身都道府県</dt>
                {data?.bornPrefectureId ? <dd>{prefectureValue[data?.bornPrefectureId]}</dd> : <dd>---</dd>}
              </dl>
              <dl>
                <dt>職業</dt>
                {data?.occupation ? <dd>{data?.occupation}</dd> : <dd>---</dd>}
              </dl>
              <dl>
                <dt>身長</dt>
                {data?.height && data?.height > 0 ? <dd>{data?.height}cm</dd> : <dd>--- cm</dd>}
              </dl>
            </div>
            <div className={style['basic-info__button']}>
              <div className={style['basic-info__button--item']}>
                <a className={style['basic-info__button--favorite']} onClick={modelLikeClick}>
                  お気に入りに追加
                </a>
              </div>
            </div>
          </div>
        </div>

        <ul className={`${style['lp-prof-tags']} ${style['pc']}`}>
          {genretagImg.map((item: any, index: number) => {
            return (
              <li key={index} className={style['lp-prof-tags__item']}>
                <a>
                  <img src={`/uploaded/genre/${item.id}/${item.mainImg}`} alt="" />
                </a>
              </li>
            )
          })}
        </ul>
        <ul className={`${style['castdata-tags']} ${style['pc']}`}>
          {genretag.map((item: any, index: number) => {
            if (item.displayAreaCastManagement == 1)
              return (
                <li key={index} className={style['castdata-tags__item']}>
                  <a>{item.name}</a>
                </li>
              )
          })}
        </ul>

        <div className={style['offerCast-right__profile--item']}>
          <h4 style={{ fontSize: '18px', color: '#333340' }}>{data?.catchCopy}</h4>
          <p style={{ whiteSpace: 'pre-wrap' }}>{data?.myAppeal}</p>
        </div>
        {data?.youtubeUrl && handleYoutubeUrl(data?.youtubeUrl) && (
          <div className={style['movie-block']}>
            <h3 className={style['movie-block__heading--common']}>出演動画</h3>
            <a href={handleYoutubeUrl(data?.youtubeUrl)} className={style['movie-block__youtubeModal']} data-gallery="videos">
              <img className={style["movie-block__youtubeModal--item"]}
                src={handleYoutubeImg(data?.youtubeUrl)}
              ></img>
              <span className={style["btn__play"]}><img src="/images/model/icon_play.png" alt=""/></span>
            </a>
          </div>
        )}
        {data?.experience && (
          <div className={style['experience-block']}>
            <h3 className={style['experience-block__heading--common']}>活動経験</h3>
            <ul className={style['experience-block__list']}>
              {data?.experience.split(',').map((item: any, index: number) => {
                return (
                  <li key={index} className={style['experience-block__list--item']}>
                    {item}
                  </li>
                )
              })}
            </ul>
          </div>
        )}
        {data?.performance && (
          <div className={style['performance__block']}>
            <h3 className={style['experience-block__heading--common']}>出演実績</h3>
            <div className={style['performance__block--inner']}>
              <p className={`${style['performance__block--inner__text']} ${style[!showMore ? 'textclose' : '']}`}>
                {nl2br(data?.performance)}
              </p>
            </div>
          </div>
        )}
        {data?.performance && (
          <div className={style['profile-more__block']}>
            {!showMore ? (
              <a className={style['profile-more__block--item']} onClick={() => setShowMore(true)}>
                もっと見る
              </a>
            ) : (
              <a
                className={`${style['profile-more__block--item']} ${style['linkopen']}`}
                onClick={() => setShowMore(false)}
              >
                閉じる
              </a>
            )}
          </div>
        )}

        <h3 className={style['experience-block__heading--common']}>限定情報</h3>
        <div className={style['lp-prof-limited']}>
          <ul className={style['lp-prof-limited__list']}>
            <li className={style['lp-prof-limited__list__item']}>
              <div className={style['lp-prof-limited__th']}>未婚・既婚：</div>
              {data?.hasMarriage != null && (
                <div className={style['lp-prof-limited__td']}>{data?.hasMarriage ? '既婚' : '未婚'}</div>
              )}
              {data?.hasMarriage == null && <div className={style['lp-prof-limited__td']}>---</div>}
            </li>
            <li className={style['lp-prof-limited__list__item']}>
              <div className={style['lp-prof-limited__th']}>子供：</div>
              {data?.hasChild != null && (
                <div className={style['lp-prof-limited__td']}>{data?.hasChild ? 'あり' : 'なし'}</div>
              )}
              {data?.hasChild == null && <div className={style['lp-prof-limited__td']}>---</div>}
            </li>
            <li className={style['lp-prof-limited__list__item']}>
              <div className={style['lp-prof-limited__th']}>体重：</div>
              {data?.weight ? (
                <div className={style['lp-prof-limited__td']}>{data?.weight}kg</div>
              ) : (
                <div className={style['lp-prof-limited__td']}>--- kg</div>
              )}
            </li>
            <li className={style['lp-prof-limited__list__item']}>
              <div className={style['lp-prof-limited__th']}>スリーサイズ：</div>
              <div className={style['lp-prof-limited__td']}>
                <span>{data?.bust > 0 ? 'B' + data?.bust + 'cm  ' : 'B --- cm  '}</span>
                <span>{data?.waist > 0 ? 'W' + data?.waist + 'cm  ' : 'W --- cm  '}</span>
                <span>{data?.hip > 0 ? 'H' + data?.hip + 'cm' : 'H --- cm'}</span>
              </div>
            </li>
            <li className={style['lp-prof-limited__list__item']}>
              <div className={style['lp-prof-limited__th']}>靴のサイズ（半角）：</div>
              {data?.shoeSize ? (
                <div className={style['lp-prof-limited__td']}>{data?.shoeSize}cm</div>
              ) : (
                <div className={style['lp-prof-limited__td']}>--- cm</div>
              )}
            </li>
            <li className={style['lp-prof-limited__list__item']}>
              <div className={style['lp-prof-limited__th']}>所属プロダクション：</div>
              {data?.productionAffiliation ? (
                <div className={style['lp-prof-limited__td']}>{productionCheck(data)}</div>
              ) : (
                <div className={style['lp-prof-limited__td']}>---</div>
              )}
            </li>
          </ul>
        </div>

        <div className={style['profile-moreDetail__block']}>
          <a href={`/profile/${data?.profileCode}`} className={style['profile-moreDetail__block--item']} target="_brank">
            プロフィール詳細を見る
          </a>
        </div>
      </div>
      {success && (
        <ErrorMessage open={success} onClose={() => setSuccess(false)} text={'お気に入りリストに登録しました'} />
      )}
    </>
  )
}

export default Profile
