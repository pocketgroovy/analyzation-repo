import { useState } from 'react'
import style from './styleCastManager.module.css'

const EntryDetail = ({ data, subscriber }: any) => {
  
  const validateInformation = (data: any) => {
    if (
      (subscriber && subscriber.subscriberMyAppeal) ||
      data.job.freeQuestion1 ||
      data.job.freeQuestion2 ||
      data.job.freeQuestion3 ||
      data.job.freeQuestion4 ||
      data.job.freeQuestion5 ||
      data.job.picture1Caption ||
      data.job.picture2Caption ||
      data.job.movieCaption
    ) {
      return false
    }
    return true
  }

  const isShowMovie = function (movie: any, selectCastId: any, castId: any) {
    return movie !== null && selectCastId === castId
  }

  // const browserDevice = function () {
  //   var userAgent = navigator.userAgent || navigator.vendor || window.opera

  //   if (/windows phone/i.test(userAgent)) {
  //     return 0
  //   }

  //   if (/Android/i.test(userAgent)) {
  //     return 1
  //   }

  //   if (/iPad|iPhone|iPod/.test(userAgent) && !window.MSStream) {
  //     return 2
  //   }

  //   return -1
  // }
  return (
    <>
      <div className={style['block']}>
        <div className={style['offerCast-right__entryDetail']}>
          <div className={style['offerCast-right__entryDetail--inner']} style={{ minHeight: '604px' }}>
            <div className={style['offerCast-right__entryDetail--questionAnswer']}>
              {validateInformation(data) && (
                <dl style={{ paddingTop: '70px', border: 0 }} className={style['label-no-information']}>
                  キャストからのコメントはありません
                </dl>
              )}
              {subscriber?.subscriberMyAppeal && (
                <dl>
                  <dt>自己PR</dt>
                  <dd>{subscriber?.subscriberMyAppeal}</dd>
                </dl>
              )}
              {data.job.freeQuestion1 && (
                <dl>
                  <dt>追加質問１）{data?.job.freeQuestion1}</dt>
                  <dd>{subscriber?.freeAnswer1}</dd>
                </dl>
              )}
              {data.job.freeQuestion2 && (
                <dl>
                  <dt>追加質問２）{data?.job.freeQuestion2}</dt>
                  <dd>{subscriber?.freeAnswer2}</dd>
                </dl>
              )}
              {data.job.freeQuestion3 && (
                <dl>
                  <dt>追加質問３）{data?.job.freeQuestion3}</dt>
                  <dd>{subscriber?.freeAnswer3}</dd>
                </dl>
              )}
              {data.job.freeQuestion4 && (
                <dl>
                  <dt>追加質問４）{data?.job.freeQuestion4}</dt>
                  <dd>{subscriber?.freeAnswer4}</dd>
                </dl>
              )}
              {data.job.freeQuestion5 && (
                <dl>
                  <dt>追加質問５）{data?.job.freeQuestion5}</dt>
                  <dd>{subscriber?.freeAnswer5}</dd>
                </dl>
              )}
              {data.job.picture1Caption && (
                <dl>
                  <dt>
                    追加写真１）
                    {subscriber?.picture1 && (
                      <dd>
                        <a
                          href={`/uploaded/subscriber/${subscriber?.id}/${subscriber?.picture1}`}
                          target="_blank"
                          rel="noreferrer"
                        >
                          <img src={`/uploaded/subscriber/${subscriber?.id}/${subscriber?.picture1}`} alt="" />
                        </a>
                      </dd>
                    )}
                  </dt>
                </dl>
              )}
              {data.job.picture2Caption && (
                <dl>
                  <dt>
                    追加写真２）
                    {subscriber?.picture2 && (
                      <dd>
                        <a href={`/uploaded/subscriber/${subscriber?.id}/${subscriber?.picture2}`}>
                          <img src={`/uploaded/subscriber/${subscriber?.id}/${subscriber?.picture2}`} alt="" />
                        </a>
                      </dd>
                    )}
                  </dt>
                </dl>
              )}
              {data.castList.map((item: any, index: number) => {
                if (isShowMovie(subscriber?.movie, subscriber?.id, item.id) && data.job.movieCaption)
                  return (
                    <dl key={index}>
                      <dt>
                        動画）
                        <dd>
                          <video className={style['offer-entry-video']} controls muted webkit-playsinline="webkit-playsinline" playsInline preload="auto" loop>
                            <source
                              src={`/uploaded/subscriber/${subscriber?.id}/${subscriber?.movie}`}
                              type="video/mp4"
                            />
                            <source
                              src={`/uploaded/subscriber/${subscriber?.id}/${subscriber?.movie}`}
                              type="video/quicktime"
                            />
                          </video>
                          <div style={{ fontSize: '11px' }} className={style['offer-entry-video']}>
                            <a>動画が見られない場合は</a>
                            <a
                              href={`/uploaded/subscriber/${subscriber?.id}/${subscriber?.movie}`}
                              style={{ color: '#00cccb', textDecoration: 'revert' }}
                              download="true"
                            >
                              こちらからダウンロード
                            </a>
                            <a>してご確認ください</a>
                          </div>
                          <div style={{ fontSize: '11px' }} className={style['offer-entry-video']}>
                            {/* {browserDevice() == 1 && (
                              <a style={{ color: 'd55555' }}>
                                Androidで動画をダウンロードするには「Android標準ブラウザ」「Chrome」をご利用ください
                              </a>
                            )}
                            {browserDevice() == 2 && (
                              <a style={{ color: 'd55555' }}>
                                iOSで動画をダウンロードするには「Safari」をご利用ください
                              </a>
                            )} */}
                          </div>
                          <div>動画は 稼働終了予定日から30日で削除されます</div>
                        </dd>
                      </dt>
                    </dl>
                  )
              })}
              {(typeof subscriber?.movie === 'undefined' || subscriber?.movie == null) && (typeof subscriber.videoUrl === 'undefined' || subscriber.videoUrl == null) && data.job.movieCaption && (
                <dl>
                  <dt>
                    動画）
                    <dd>
                      <div>動画は 稼働終了予定日から30日で削除されます</div>
                    </dd>
                  </dt>
                </dl>
              )}
              {subscriber.videoUrl && data.job.movieCaption && (
                <dl>
                  <dt>
                    動画）
                    <dd>
                      <a style={{ color: '#51b8b9', textDecoration: 'underline'}} href={subscriber.videoUrl} target='_blank' >{subscriber.videoUrl}</a>
                    </dd>
                  </dt>
                </dl>
              )}
            </div>
          </div>
        </div>
      </div>
    </>
  )
}

export default EntryDetail
