import Link from 'next/link'
import { formatCurrency } from 'utils/formats'
import { displayCastGenre, openNewTab } from 'utils/myPage'
import style from './style.module.css'

const TopProf = ({ data }: any) => {
  return (
    <div className={style['mypage-castprof-castindex']}>
      <div className={style['mypage-castprof-castindex__wrap']}>
        <div
          className={`${style['mypage-castprof-castindex__thumb']} ${style['usrimg_c']}`}
          style={{
            backgroundImage: `url(${data.auth.imagePath})`,
          }}
        ></div>
        <p className={style['mypage-castprof-castindex__thumb-btn']}>
          <Link href="/cast/profile/image" passHref>
            <button></button>
          </Link>
        </p>
      </div>

      <h3 className={style['mypage-castprof-castindex__name']}>{data.modelOne.name}</h3>

      <div className={style['mypage-castprof-castindex__detail']}>
        <p className={style['mypage-castprof-castindex__detail__code']}>
          プロフィールコード：{data.modelOne.profileCode}
        </p>
        <p className={style['mypage-castprof-castindex__detail__cat']}>{displayCastGenre(data.modelOne)}</p>
      </div>

      <div className={style['mypage-castprof-castindex__sns']}>
        {(data.modelOne.twitterName == null || data.modelOne.twitterName == '') ?
          <div className={style['mypage-castprof-castindex__sns__twitter']}>なし</div> :
          <div className={`${style['mypage-castprof-castindex__sns__twitter']} ${style['on']}`}>
            <span className={style['num']}>
              <span
                onClick={() => {
                  openNewTab(`https://twitter.com/${data.modelOne.twitterName}`)
                }}
              >
                {data.modelOne.twitterFollowerCount == null ? 0 : formatCurrency(data.modelOne.twitterFollowerCount)}
              </span>
            </span>
          </div>
        }

        {(data.modelOne.instagramAccount == null || data.modelOne.instagramAccount == '') ?
          <div className={style['mypage-castprof-castindex__sns__instagram']}>なし</div> :
          <div className={`${style['mypage-castprof-castindex__sns__instagram']} ${style['on']}`}>
            <span className={style['num']}>
              <span
                onClick={() => {
                  openNewTab(`https://www.instagram.com/${data.modelOne.instagramAccount}`)
                }}
              >
                {data.modelOne.instagramFollowerCount == null ? 0 : formatCurrency(data.modelOne.instagramFollowerCount)}
              </span>
            </span>
          </div>
        }
      </div>
      <div className={style['mypage-castprof-castindex__sns']}>
        {/* <!-- TODO YOUTUBEアイコン設定 --> */}
        {data.modelOne.sns == null && (
          <div className={style['mypage-castprof-castindex__sns__youtube']}>
            なし
          </div>
        )}
        {data.modelOne.sns &&
          <>
            {(data.modelOne.sns.youtubeChannelUrl == null || data.modelOne.sns.youtubeChannelUrl == '') ?
              <div className={style['mypage-castprof-castindex__sns__youtube']}>なし</div> :
              <div className={`${style['mypage-castprof-castindex__sns__youtube']} ${style['on']}`}>
                <span className={style['num']}>
                  <span
                    onClick={() => {
                      openNewTab(`${data.modelOne.sns.youtubeChannelUrl}`)
                    }}
                  >
                    {data?.modelOne?.sns.youtubeChannelRegisteredCount == null ? 0 : formatCurrency(data.modelOne.sns.youtubeChannelRegisteredCount)}
                  </span>
                </span>
              </div>}
          </>
        }
        {/* <!-- TODO TIKTOKアイコン設定 --> */}
        {data.modelOne.sns &&
          <>
            {(data.modelOne.sns.tiktokUserId == null || data.modelOne.sns.tiktokUserId == '') ?
            <div className={style['mypage-castprof-castindex__sns__tiktok']}>なし</div> :
            <div className={`${style['mypage-castprof-castindex__sns__tiktok']} ${style['on']}`}>
              <span className={style['num']}>
                <span
                  onClick={() => {
                    openNewTab(`https://www.tiktok.com/@${data.modelOne.sns.tiktokUserId}`)
                  }}
                >
                  {data?.modelOne?.sns.tiktokFollowerCount == null ? 0 : formatCurrency(data.modelOne.sns.tiktokFollowerCount)}
                </span>
              </span>
            </div>}
          </>
        }
        {/* TODO BLOGアイコン設定  */}
        {(data.modelOne.blogUrl == null || data.modelOne.blogUrl == '') && (
          <div className={style['mypage-castprof-castindex__sns__blog']}>なし</div>
        )}
        {data.modelOne.blogUrl != null && data.modelOne.blogUrl != '' && (
          <div className={`${style['mypage-castprof-castindex__sns__blog']} ${style['on']}`}>
            <span className={style['num']}>
              <span
                onClick={() => {
                  openNewTab(`${data.modelOne.blogUrl}`)
                }}
              >
                blog
              </span>
            </span>
          </div>
        )}
      </div>

      {data.extendWebsites.length > 0 && (
        <div className={style['mypage-castprof-castindex__sns']}>
          {data.extendWebsites.map((item: any, index: number) => {
            if (index < 3) {
              return (
                <div
                  className={`${style['mypage-castprof-castindex__sns__extend']} ${style['on']}`}
                  style={{ backgroundImage: `url(https://www.google.com/s2/favicons?domain=${item.url})` }}
                >
                  <span className={style['num']}>
                    <span
                      onClick={() => {
                        openNewTab(`${item.url}`)
                      }}
                    >
                      {formatCurrency(item.followerCount) || 0}
                    </span>
                  </span>
                </div>
              )
            }
          })}
        </div>
      )}
      {data.extendWebsites.length > 3 && (
        <div className={style['mypage-castprof-castindex__sns']}>
          {data.extendWebsites.map((item: any, index: number) => {
            if (index >= 3) {
              return (
                <div
                  className={`${style['mypage-castprof-castindex__sns__extend']} ${style['on']}`}
                  style={{ backgroundImage: `url(https://www.google.com/s2/favicons?domain=${item.url})` }}
                >
                  <span className={style['num']}>
                    <span
                      onClick={() => {
                        openNewTab(`${item.url}`)
                      }}
                    >
                      {formatCurrency(item.followerCount) || 0}
                    </span>
                  </span>
                </div>
              )
            }
          })}
        </div>
      )}
    </div>
  )
}

export default TopProf
