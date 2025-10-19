import { useDataParent } from 'hooks/useDataParent'
import { useSearchWiki } from 'hooks/useSearchWiki'
import { useRouter } from 'next/router'
import { useState } from 'react'
import adminResource from 'services/adminResource'
import { adjustCastName, formatAge, formatBirthdayToJP, formatShortDate, formatShortNumber } from 'utils/formats'
import Loading from '../common/Loading/Loading'
import style from './style.module.css'

export interface Props {
  onBack: (step: number) => void
  onNext: (step: number) => void
}
const SimulatorResult = (props: Props) => {
  const router = useRouter()
  const [name, setName] = useSearchWiki()
  const [dataParent, handleSubmit] = useDataParent()
  const [showLoading, setShowLoading] = useState(false)

  const changePage = async (url: string) => {
    setShowLoading(true)
    const ggId = dataParent.resultWikiAccept.ggId
    const wkId = dataParent.resultWikiAccept.wkId

    const result = await adminResource.getCastRank(ggId, wkId)
    const _result = { ...result.data }
    setShowLoading(false)
    handleSubmit({ castRank: _result })
    handleSubmit({ childOfStep2: 0 })
    router.push(url)
  }

  return (
    <>
      <div className={style['calculator01']}>
        <div className={style['calculator01_title']} style={{ marginBottom: '22px' }}>
          プロフィール情報を取得しました
        </div>
        <div className={style['calculator01_castName']}>
          <div>
            {adjustCastName(name)}（{dataParent?.resultWikiAccept?.genreName}）<span>さん</span>
          </div>
          <p className={style['calculator__confirm-text']}>
            取得した情報に間違いがある場合は修正してください、分析精度が向上します
          </p>
        </div>
        <div className={style['calculator__confirm-info']}>
          <div className={style['calculator__confirm-infoWiki']} style={{ borderTop: '1px dashed #cccacb' }}>
            <div className={[style['wiki'], style['result']].join(' ')}>ジャンル</div>
            <div className={style['genre_tag']}>{dataParent?.resultWikiAccept?.genreName}</div>
          </div>
          <div className={style['calculator__confirm-infoWiki']}>
            <div className={[style['wiki'], style['result']].join(' ')}>生年月日</div>
            <div className={style['birthday']}>
              {formatBirthdayToJP(formatShortDate(dataParent?.resultWikiAccept?.birthDate))}{' '}
              <span>{formatAge(dataParent?.resultWikiAccept?.birthDate)}</span>
            </div>
          </div>
          <div className={style['calculator__confirm-infoWiki']}>
            <div className={[style['wiki'], style['result']].join(' ')}>Twitter</div>
            <div className={style['sns_info']}>
              <div>
                <div className={style['sns-label']}>
                  {dataParent?.resultWikiAccept?.twitterLink ? (
                    <a href={dataParent?.resultWikiAccept?.twitterLink} target="_blank" rel="noreferrer">
                      {dataParent?.resultWikiAccept?.twitterLabel}
                      <img src="/images/client/target_blank.png" style={{ width: '14px', height: '14px' }} />
                    </a>
                  ) : (
                    <span>{dataParent?.resultWikiAccept?.twitterLabel}</span>
                  )}
                </div>

                {!dataParent?.resultWikiAccept?.twitterFollower ||
                dataParent?.resultWikiAccept?.twitterFollower === 0 ? (
                  <p>
                    <span className={style['follower-number']}>フォロワー</span> &ensp;未取得
                  </p>
                ) : (
                  <>
                    {dataParent?.resultWikiAccept?.twitterFollower < 10000 ? (
                      <p>
                        <span className={style['follower-number']}>フォロワー</span>&ensp;
                        {dataParent?.resultWikiAccept?.twitterFollower}人
                      </p>
                    ) : (
                      <p>
                        <span className={style['follower-number']}>フォロワー</span> &ensp;
                        {formatShortNumber(dataParent?.resultWikiAccept?.twitterFollower || 0)}万人
                      </p>
                    )}
                  </>
                )}
              </div>
              <div
                className={style['edit_profile']}
                onClick={() => {
                  props.onNext(5)
                }}
              >
                フォロワー数を更新
              </div>
            </div>
          </div>
          <div className={style['calculator__confirm-infoWiki']}>
            <div className={[style['wiki'], style['result']].join(' ')}>Instagram</div>
            <div className={style['sns_info']}>
              <div>
                <div className={style['sns-label']}>
                  {dataParent?.resultWikiAccept?.instagramLink ? (
                    <a href={dataParent?.resultWikiAccept?.instagramLink} target="_blank" rel="noreferrer">
                      {dataParent?.resultWikiAccept?.instagramLabel}
                      <img src="/images/client/target_blank.png" style={{ width: '14px', height: '14px' }} />
                    </a>
                  ) : (
                    <span>{dataParent?.resultWikiAccept?.instagramLabel}</span>
                  )}
                </div>

                {!dataParent?.resultWikiAccept?.instagramFollower ||
                dataParent?.resultWikiAccept?.instagramFollower === 0 ? (
                  <p>
                    <span className={style['follower-number']}>フォロワー</span> &ensp;未取得
                  </p>
                ) : (
                  <>
                    {dataParent?.resultWikiAccept?.instagramFollower < 10000 ? (
                      <p>
                        <span className={style['follower-number']}>フォロワー</span>&ensp;
                        {dataParent?.resultWikiAccept?.instagramFollower}人
                      </p>
                    ) : (
                      <p>
                        <span className={style['follower-number']}>フォロワー</span> &ensp;
                        {formatShortNumber(dataParent?.resultWikiAccept?.instagramFollower || 0)}万人
                      </p>
                    )}
                  </>
                )}
              </div>
              <div
                className={style['edit_profile']}
                onClick={() => {
                  props.onNext(5)
                }}
              >
                フォロワー数を更新
              </div>
            </div>
          </div>
          <div className={style['calculator__confirm-infoWiki']}>
            <div className={[style['wiki'], style['result']].join(' ')}>YouTube</div>
            <div className={style['sns_info']}>
              <div>
                <div className={style['sns-label']}>
                  {dataParent?.resultWikiAccept?.youtubeLink ? (
                    <a href={dataParent?.resultWikiAccept?.youtubeLink} target="_blank" rel="noreferrer">
                      {dataParent?.resultWikiAccept?.youtubeLabel}
                      <img src="/images/client/target_blank.png" style={{ width: '14px', height: '14px' }} />
                    </a>
                  ) : (
                    <span>{dataParent?.resultWikiAccept?.youtubeLabel}</span>
                  )}
                </div>

                {!dataParent?.resultWikiAccept?.youtubeFollower ||
                dataParent?.resultWikiAccept?.youtubeFollower === 0 ? (
                  <p>
                    <span className={style['follower-number']}>チャンネル登録者</span> &ensp;未取得
                  </p>
                ) : (
                  <>
                    {dataParent?.resultWikiAccept?.youtubeFollower < 10000 ? (
                      <p>
                        <span className={style['follower-number']}>チャンネル登録者</span>&ensp;
                        {dataParent?.resultWikiAccept?.youtubeFollower}人
                      </p>
                    ) : (
                      <p>
                        <span className={style['follower-number']}>チャンネル登録者</span> &ensp;
                        {formatShortNumber(dataParent?.resultWikiAccept?.youtubeFollower || 0)}万人
                      </p>
                    )}
                  </>
                )}
              </div>
              <div
                className={style['edit_profile']}
                onClick={() => {
                  props.onNext(5)
                }}
              >
                チャンネル登録者数を更新
              </div>
            </div>
          </div>

          {/* tiktok */}
          <div className={style['calculator__confirm-infoWiki']}>
            <div className={[style['wiki'], style['result']].join(' ')}>TikTok</div>
            <div className={style['sns_info']}>
              <div>
                <div className={style['sns-label']}>
                  {dataParent?.resultWikiAccept?.tiktokLink ? (
                    <a href={dataParent?.resultWikiAccept?.tiktokLink} target="_blank" rel="noreferrer">
                      {dataParent?.resultWikiAccept?.tiktokLabel}
                      <img src="/images/client/target_blank.png" style={{ width: '14px', height: '14px' }} />
                    </a>
                  ) : (
                    <span>{dataParent?.resultWikiAccept?.tiktokLabel}</span>
                  )}
                </div>

                {!dataParent?.resultWikiAccept?.tiktokFollower || dataParent?.resultWikiAccept?.tiktokFollower === 0 ? (
                  <p>
                    <span className={style['follower-number']}>フォロワー</span> &ensp;未取得
                  </p>
                ) : (
                  <>
                    {dataParent?.resultWikiAccept?.tiktokFollower < 10000 ? (
                      <p>
                        <span className={style['follower-number']}>フォロワー</span>&ensp;
                        {dataParent?.resultWikiAccept?.tiktokFollower}人
                      </p>
                    ) : (
                      <p>
                        <span className={style['follower-number']}>フォロワー</span> &ensp;
                        {formatShortNumber(dataParent?.resultWikiAccept?.tiktokFollower || 0)}万人
                      </p>
                    )}
                  </>
                )}
              </div>
              <div
                className={style['edit_profile']}
                onClick={() => {
                  props.onNext(5)
                }}
              >
                フォロワー数を更新
              </div>
            </div>
          </div>
          {/* tiktok */}

          <div>
            <div className={style['calculator__editProf-text']}>
              取得情報に間違いがある場合はこちらから修正してください。分析精度が向上します。
            </div>
            <button
              className={style['calculator__editProf-btn']}
              onClick={() => {
                props.onNext(5)
              }}
            >
              プロフィール情報を修正する
            </button>
          </div>
        </div>

        <p className={style['calculator__text']}>プロフィール情報が正しければシミュレーションを開始します。</p>
        <div className={style['btn-area']} style={{ marginTop: '20px' }}>
          <div className={style['calculator__back']} onClick={() => props.onBack(2)}>
            <img src="/images/client/arrow_toright_333.png" />
          </div>
          <div>
            <button className={style['calculator__btn-next']} onClick={() => changePage('/simulator/simulator_2')}>
              シミュレーションを開始する
            </button>
          </div>
          <div style={{ width: '60px' }}></div>
        </div>
      </div>
      {showLoading && <Loading show={showLoading} />}
    </>
  )
}

export default SimulatorResult
