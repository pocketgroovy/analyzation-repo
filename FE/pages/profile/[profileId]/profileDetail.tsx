import style from './style/profileDetail.module.css'
import { useState, useRef, useEffect } from 'react'

const ProfileDetail = ({ data }: any) => {
  const [showContent, setShowContent] = useState(false)
  const [hideContent, setHideContent] = useState(false)
  const ref = useRef<HTMLDivElement | null>(null)

  useEffect(() => {
    const element = ref.current
    if (element) {
      if (element.offsetHeight >= 180) {
        // line-height = 18 -> 10 line = 180px
        setHideContent(true)
      }
    }
  }, [])

  return (
    <>
      <div className={style['profile-detail']}>
        <div className={style['pubprof-box']}>
          <h2 className={style['pubprof-box__h']}>
            <p>{data?.model?.name ? data?.model?.name : 'xxx'}さんの</p>
            <p>プロフィール詳細（略歴）</p>
          </h2>
          <div className={style['pubprof-bio']}>
            {data?.model?.catchCopy != null && <p className={style['pubprof-bio__h']}>{data?.model?.catchCopy}</p>}
            <div className={style['pubprof-bio__floatbox']}>
              {/* video  */}
              {data?.model?.youtubeUrl && data?.youtubeId && (
                <div className={style['pubprof-bio__media']}>
                  <iframe
                    width="560"
                    height="315"
                    src={`https://www.youtube.com/embed/${data?.youtubeId}`}
                    frameBorder="0"
                    allow="accelerometer; autoplay; encrypted-media; gyroscope; picture-in-picture"
                    allowFullScreen
                  ></iframe>
                </div>
              )}
              {/* myapeal */}
              <p
                className={style['pubprof-bio__text']}
                dangerouslySetInnerHTML={{ __html: data?.model?.myAppeal?.replaceAll('\n', '</br>') }}
              />
            </div>
          </div>
        </div>

        <div className={style['pubprof-box']}>
          <h2 className={style['pubprof-box__h']}>
            <p>{data?.model?.name ? data?.model?.name : 'xxx'}さんの</p>
            <p>出演実績</p>
          </h2>
          <div className={style['pubprof-bio-2']}>
            <div
              className={`${style['pubprof-bio__floatbox-2']} ${showContent ? style['show-all'] : ''} ${
                hideContent ? style['hide-content'] : ''
              }`}
              ref={ref}
            >
              <p
                className={style['pubprof-bio__text']}
                dangerouslySetInnerHTML={{ __html: data?.model?.performance?.replaceAll('\n', '</br>') }}
              />
              {!showContent && hideContent && <div className={style['gradient']}></div>}
            </div>
            {!showContent && hideContent && (
              <div className={style['show-content']} onClick={() => setShowContent(!showContent)}>
                <p className={style['show-content-text']}>…続きを読む</p>
                <div className={style['icon-down']}></div>
              </div>
            )}
            {showContent && hideContent && (
              <div className={style['show-content']} onClick={() => setShowContent(!showContent)}>
                <p className={style['show-content-text']}>閉じる</p>
                <div className={style['icon-up']}></div>
              </div>
            )}
          </div>
          <div></div>
        </div>
      </div>
    </>
  )
}

export default ProfileDetail
