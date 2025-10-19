import { useSearchWiki } from 'hooks/useSearchWiki'
import { useEffect, useState } from 'react'
import style from './style.module.css'
import styles from '~/simulator/simulator_1/style.module.css'
import adminResource from 'services/adminResource'
import { useDataParent } from 'hooks/useDataParent'
import { useRouter } from 'next/router'
import { adjustCastName } from 'utils/formats'

export interface Props {
  onBack: () => void
}

const OfferSNS = (props: Props) => {
  const router = useRouter()
  const [name, setName] = useSearchWiki()
  const [dataParent, handleSubmit] = useDataParent()
  const [numberPostSNS, setNumberPostSNS] = useState<any[]>()
  const [secondaryUseSNS, setSecondaryUseSNS] = useState<any[]>()

  const [numberPostSNSID, setNumberPostSNSID] = useState(dataParent.selectedOfferSNS?.numberPostSNSId || 0)
  const [selectSNS, setSelectSNS] = useState(
    dataParent.selectedOfferSNS?.selectSNSId ||
      (dataParent.castRank?.existsTwitter && 0) ||
      (dataParent.castRank?.existsInstagram && 1) ||
      (dataParent.castRank?.existsYoutube && 2) ||
      (dataParent.castRank?.existsTiktok && 3)
  )
  const [postSNS, setPostSNS] = useState(dataParent.selectedOfferSNS?.postSNSId || 1)
  const [secondUsage, setSecondUsage] = useState(dataParent.selectedOfferSNS?.secondUsageId || 1)
  const [secondaryUseSNSID, setSecondaryUseSNSID] = useState(dataParent.selectedOfferSNS?.secondaryUseSNSId || 0)

  const [averageView, setAverageView] = useState(dataParent.selectedOfferSNS?.averageView || '')

  const changePage = (url: string) => {
    router.push(url)
  }

  const handleConfirm = async () => {
    let result
    const wkId = dataParent.resultWikiAccept?.wkId
    const profileCode = dataParent.resultWikiAccept?.profileCode ? dataParent.resultWikiAccept?.profileCode : null
    const ggId = dataParent.castRank?.ggId
    const snsOperationId = postSNS
    const numberOfPostsOnSnsId = numberPostSNSID
    const youtubeAvgPlayCountInput = averageView
    let secondaryUseSnsId
    if (secondUsage == 1) {
      secondaryUseSnsId = 0
    } else {
      secondaryUseSnsId = secondaryUseSNSID
    }
    let existsInstagram
    if (selectSNS == 1) {
      existsInstagram = true
    } else {
      existsInstagram = false
    }
    let existsTwitter
    if (selectSNS == 0) {
      existsTwitter = true
    } else {
      existsTwitter = false
    }
    let existsTikTok
    if (selectSNS == 3) {
      existsTikTok = true
    } else {
      existsTikTok = false
    }
    if (selectSNS == 2) {
      result = await adminResource.getOfferSNSResultYoutube(
        wkId,
        profileCode,
        ggId,
        snsOperationId,
        secondaryUseSnsId,
        youtubeAvgPlayCountInput,
        numberOfPostsOnSnsId
      )
    } else {
      result = await adminResource.getOfferSNSResult(
        wkId,
        profileCode,
        ggId,
        existsInstagram,
        existsTwitter,
        existsTikTok,
        snsOperationId,
        secondaryUseSnsId,
        numberOfPostsOnSnsId
      )
    }
    if (result.data) {
      handleSubmit({ childOfStep2: 3 })
      handleSubmit({ resultOfferSNS: result.data })
      handleSubmit({
        selectedOfferSNS: {
          selectSNSId: selectSNS,
          postSNSId: postSNS,
          numberPostSNSId: numberPostSNSID,
          secondUsageId: secondUsage,
          secondaryUseSNSId: secondaryUseSnsId,
          averageView: averageView,
        },
      })
    }
    changePage('/simulator/simulator_3')
  }

  const validateAverageView = (value: any) => {
    const re = /^\d*(\.\d+)?$/
    if (value === '' || re.test(value)) {
      return true
    } else {
      return false
    }
  }

  const handleBackProfEdit = () => {
    handleSubmit({ childOfStep1: 5 })
    changePage('/simulator/simulator_1')
  }

  const fetchNumberPostSNS = async () => {
    const result = await adminResource.getNumberPostSNS()
    if (result.data) {
      setNumberPostSNS(result.data)
    }
  }

  const fetchSecondaryUseSNS = async () => {
    const result = await adminResource.getSecondaryUseSNS()
    if (result.data) {
      setSecondaryUseSNS(result.data)
    }
  }

  useEffect(() => {
    fetchSecondaryUseSNS()
    fetchNumberPostSNS()
  }, [])
  return (
    <div className={style['calculator02']}>
      <div className={style['calculator02_title']}>SNSでのPR内容入力</div>
      <div className={style['calculator02_castName']} style={{ marginBottom: '40px' }}>
        <div>
          {adjustCastName(name)}（{dataParent?.resultWikiAccept?.genreName}）<span>さん</span>
        </div>
        <p className={style['calculator__confirm-text']}>オファーする「SNSでのPR」の内容を入力してください</p>
      </div>
      <div className={style['offer_content']}>
        <div className={style['offer_select']}>
          <div className={style['offer_select-title']}>PRを投稿してほしいSNS・メディア</div>
          <div style={{ marginTop: '10px' }} className={style['calculator__radio-box']}>
            <input
              id="Twitter"
              value={0}
              type="radio"
              checked={selectSNS == 0}
              onChange={(e: any) => setSelectSNS(e.target.value)}
            />
            {dataParent.castRank?.existsTwitter ? (
              <label htmlFor="Twitter" className={style['calculator__radio__label-box']}>
                Twitter
              </label>
            ) : (
              <label htmlFor="Twitter" className={style['calculator__radio__label-box1']}>
                Twitter
              </label>
            )}
            <input
              id="Instagram"
              value={1}
              type="radio"
              checked={selectSNS == 1}
              onChange={(e: any) => setSelectSNS(e.target.value)}
            />
            {dataParent.castRank?.existsInstagram ? (
              <label htmlFor="Instagram" className={style['calculator__radio__label-box']}>
                Instagram
              </label>
            ) : (
              <label htmlFor="Instagram" className={style['calculator__radio__label-box1']}>
                Instagram
              </label>
            )}
            <input
              id="You Tube"
              value={2}
              type="radio"
              checked={selectSNS == 2}
              onChange={(e: any) => setSelectSNS(e.target.value)}
            />
            {dataParent.castRank?.existsYoutube ? (
              <>
                <label htmlFor="You Tube" className={style['calculator__radio__label-box']}>
                  YouTube
                </label>
                {(dataParent.castRank?.youtubeAvgPlayCount == null || dataParent.castRank?.youtubeAvgPlayCount == 0) &&
                  selectSNS == 2 && (
                    <>
                      <input
                        className={[style['average-view'], averageView ? '' : style['error']].join(' ')}
                        placeholder="YouTubeの平均的な再生回数"
                        onChange={(e: any) => {
                          if (validateAverageView(e.target.value)) {
                            setAverageView(e.target.value)
                          }
                        }}
                        value={averageView}
                        type="text"
                      />
                      <div className={[style['sns-note'], style['ml']].join(' ')}>
                        <p>※直近一ヶ月間の平均的な動画再生回数を入力してください</p>
                        <p>
                          <a href={dataParent?.resultWikiAccept?.youtubeLink} target="_blank" rel="noreferrer">
                            {name}さんのYouTube
                            <img src="/images/client/link.png" style={{ marginBottom: '-3px' }} />
                          </a>
                        </p>
                      </div>
                    </>
                  )}
              </>
            ) : (
              <label htmlFor="You Tube" className={style['calculator__radio__label-box1']}>
                YouTube
              </label>
            )}
            {/* <input
              id="TikTok"
              value={3}
              type="radio"
              checked={selectSNS == 3}
              onChange={(e: any) => setSelectSNS(e.target.value)}
            />
            <label htmlFor="TikTok" className={style['calculator__radio__label-box1']}>
              TikTok
            </label> */}

            {/* tiktok */}
            <input
              id="TikTok"
              value={3}
              type="radio"
              checked={selectSNS == 3}
              onChange={(e: any) => setSelectSNS(e.target.value)}
            />
            {dataParent.castRank?.existsTiktok ? (
              <label htmlFor="TikTok" className={style['calculator__radio__label-box']}>
                TikTok
              </label>
            ) : (
              <label htmlFor="TikTok" className={style['calculator__radio__label-box1']}>
                TikTok
              </label>
            )}
            {/* tiktok */}
          </div>
          <div className={style['sns-note']}>
            <p>※プロフィール情報取得時に情報が取得できているメディアのみ選択できます。</p>
            <p>
              <a onClick={handleBackProfEdit}>SNS情報を入力する ≫</a>
            </p>
          </div>
        </div>
        <div className={style['offer_select']}>
          <div className={style['offer_select-title']}>PR投稿作成に伴う遠方への移動の有無</div>
          <p>
            ※PR投稿を作成するために遠方に出向く必要がある場合は「あり」を選択してください。
            <br />
            （観光地のPR、海外ロケなど）
          </p>
          <div className={style['calculator__radio']}>
            <input
              id="PostYes"
              value={1}
              type="radio"
              checked={postSNS == 1}
              onChange={(e: any) => setPostSNS(e.target.value)}
            />
            <label htmlFor="PostYes" className={style['calculator__radio__label']}>
              なし
            </label>
            <input
              id="PostNo"
              value={2}
              type="radio"
              checked={postSNS == 2}
              onChange={(e: any) => setPostSNS(e.target.value)}
            />
            <label htmlFor="PostNo" className={style['calculator__radio__label']}>
              あり
            </label>
          </div>
        </div>
        <div className={style['offer_select']}>
          <div className={style['offer_select-title']} style={{ backgroundColor: '#fff' }}>
            PR投稿してほしい回数
          </div>
          <div className={styles['genre_select']} style={{ width: '100%', marginTop: '10px' }}>
            <select onChange={(e: any) => setNumberPostSNSID(e.target.value)} value={numberPostSNSID}>
              <option value={0}>-- 選択してください --</option>
              {numberPostSNS?.map((item: any, index: number) => {
                return (
                  <option key={index} value={item.id} selected={item.id == numberPostSNSID}>
                    {item.name}
                  </option>
                )
              })}
            </select>
          </div>
        </div>
        <div className={style['offer_select']}>
          <div className={style['offer_select-title']} style={{ marginTop: '8px' }}>
            PR投稿の二次利用
          </div>
          <p>※投稿された画像や動画の二次利用を希望する場合は「あり」を選択してください。</p>
          <div className={style['calculator__radio']}>
            <input
              id="yes"
              value={1}
              type="radio"
              checked={secondUsage == 1}
              onChange={(e: any) => setSecondUsage(e.target.value)}
            />
            <label htmlFor="yes" className={style['calculator__radio__label']}>
              なし
            </label>
            <input
              id="no"
              value={2}
              type="radio"
              checked={secondUsage == 2}
              onChange={(e: any) => setSecondUsage(e.target.value)}
            />
            <label htmlFor="no" className={style['calculator__radio__label']}>
              あり
            </label>
          </div>
        </div>
        {secondUsage == 2 && (
          <div style={{ marginTop: '8px' }} className={style['offer_select']}>
            <div className={style['offer_select-title']}>投稿物の二次利用をする場合の期間</div>
            <p>
              ※投稿物の二次利用は肖像利用契約とは異なり、あくまでのWEB上でのコンテンツ紹介のみに絞られるのが一般的です。
              <br />
              投稿物を加工した広告物の作成などを希望する場合「肖像利用契約」でオファーを行っていただくことを推奨します。
            </p>
            <div className={styles['genre_select']} style={{ width: '100%' }}>
              <select onChange={(e: any) => setSecondaryUseSNSID(e.target.value)} value={secondaryUseSNSID}>
                <option value={0}>-- 選択してください --</option>
                {secondaryUseSNS?.map((item: any, index: number) => {
                  return (
                    <option key={index} value={item.id} selected={item.id == secondaryUseSNSID}>
                      {item.name}
                    </option>
                  )
                })}
              </select>
            </div>
          </div>
        )}
      </div>
      <div className={style['offer_note']}>仕事の内容の入力後、シミュレーション結果を表示します</div>
      <div className={styles['btn-area']}>
        <div className={styles['calculator__back']} onClick={props.onBack}>
          <img src="/images/client/arrow_toright_333.png" />
        </div>
        <button
          className={[
            styles['calculator__btn'],
            numberPostSNSID == 0 ||
            (secondUsage == 2 && secondaryUseSNSID == 0) ||
            ((dataParent.castRank?.youtubeAvgPlayCount == null || dataParent.castRank?.youtubeAvgPlayCount == 0) &&
              !averageView &&
              selectSNS == 2)
              ? styles['disabled']
              : '',
          ].join(' ')}
          onClick={handleConfirm}
        >
          結果を見る
        </button>
        <div style={{ width: '60px' }}></div>
      </div>
    </div>
  )
}

export default OfferSNS
