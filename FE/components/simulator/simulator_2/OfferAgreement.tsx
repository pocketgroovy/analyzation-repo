import { useEffect, useState } from 'react'
import style from './style.module.css'
import styles from '~/simulator/simulator_1/style.module.css'
import { useSearchWiki } from 'hooks/useSearchWiki'
import adminResource from 'services/adminResource'
import { useRouter } from 'next/router'
import { useDataParent } from 'hooks/useDataParent'
import { adjustCastName } from 'utils/formats'

export interface Props {
  onBack: () => void
}

const OfferAgreement = (props: Props) => {
  const router = useRouter()
  const [name, setName] = useSearchWiki()
  const [dataParent, handleSubmit] = useDataParent()
  const [constraintTimeUseImage, setConstraintTimeUseImage] = useState<any[]>()
  const [operatingTime, setOperatingTime] = useState<any[]>()
  const [constraintTimeUseImageID, setConstraintTimeUseImageID] = useState(
    dataParent.selectedOfferAgreement?.constraintTimeUseImageId || 0
  )
  const [competition, setCompetition] = useState(dataParent.selectedOfferAgreement?.competitionId || 2)
  const [operatingTimeID, setOperatingTimeID] = useState(dataParent.selectedOfferAgreement?.operatingTimeId || 0)
  const [usage, setUsage] = useState(dataParent.selectedOfferAgreement?.usageId || 2)
  const [action, setAction] = useState(dataParent.selectedOfferAgreement?.actionId || 2)

  const changePage = (url: string) => {
    router.push(url)
  }

  const handleConfirm = async () => {
    const constraintTimeUseImageId = constraintTimeUseImageID
    const monopolisticCompetitionId = action
    const scopeOfUseId = usage
    let operatingTimeId
    if (competition == 1) {
      operatingTimeId = 1
    } else {
      operatingTimeId = operatingTimeID
    }
    const ggId = dataParent.castRank.ggId
    const wkId = dataParent.castRank.wkId
    const result = await adminResource.getOfferAgreementResult(
      constraintTimeUseImageId,
      monopolisticCompetitionId,
      scopeOfUseId,
      operatingTimeId,
      ggId,
      wkId
    )
    if (result.data) {
      handleSubmit({ childOfStep2: 2 })
      handleSubmit({ resultOfferAgreement: result.data })
      handleSubmit({
        selectedOfferAgreement: {
          constraintTimeUseImageId: constraintTimeUseImageID,
          competitionId: competition,
          operatingTimeId: operatingTimeID,
          usageId: usage,
          actionId: action,
        },
      })
    }
    changePage('/simulator/simulator_3')
  }

  const fetchConstraintTimeUseImage = async () => {
    const result = await adminResource.getConstraintTimeUseImage()
    if (result.data) {
      setConstraintTimeUseImage(result.data)
    }
  }
  const fetchOperatingTime = async () => {
    const result = await adminResource.getOperatingTime()
    if (result.data) {
      setOperatingTime(result.data)
    }
  }

  useEffect(() => {
    fetchConstraintTimeUseImage()
    fetchOperatingTime()
  }, [])

  return (
    <div className={style['calculator02']}>
      <div className={style['calculator02_title']}>肖像利用契約内容入力</div>
      <div className={style['calculator02_castName']} style={{marginBottom: '40px'}}>
        <div>{adjustCastName(name)}（{dataParent?.resultWikiAccept?.genreName}）<span>さん</span></div>
        <p className={style['calculator__confirm-text']}>オファーする「肖像利用契約」の内容を入力してください</p>
      </div>
      <div className={style['offer_content']}>
        <div className={style['offer_select']}>
          <div className={style['offer_select-title']}>契約したい期間</div>
          <p>※原則契約期間は3ヶ月単位での契約となります。</p>
          <div className={styles['genre_select']} style={{ width: '100%' }}>
            <select onChange={(e: any) => setConstraintTimeUseImageID(e.target.value)} value={constraintTimeUseImageID}>
              <option value={0}>-- 選択してください --</option>
              {constraintTimeUseImage?.map((item: any, index: number) => {
                return (
                  <option key={index} value={item.id} selected={item.id == constraintTimeUseImageID}>
                    {item.name}
                  </option>
                )
              })}
            </select>
          </div>
        </div>
        <div className={style['offer_select']}>
          <div className={style['offer_select-title']}>契約にかかる稼働の有無（撮影含む）</div>
          <p>※既存の宣材写真を利用する場合は、「稼働なし」を指定してください。</p>
          <div className={style['calculator__radio']}>
            <input
              id="competitionYes"
              value={2}
              type="radio"
              checked={competition == 2}
              onChange={(e: any) => setCompetition(e.target.value)}
            />
            <label htmlFor="competitionYes" className={style['calculator__radio__label']}>
              あり
            </label>
            <input
              id="competitionNo"
              value={1}
              type="radio"
              checked={competition == 1}
              onChange={(e: any) => setCompetition(e.target.value)}
            />
            <label htmlFor="competitionNo" className={style['calculator__radio__label']}>
              なし
            </label>
          </div>
        </div>
        {competition == 2 && (
          <div className={style['offer_select']}>
            <div className={style['offer_select-title']}>期間中に予定している稼働回数</div>
            <p>※撮影やイベント出演など予定している稼働回数を入力してください。</p>
            <div className={styles['genre_select']} style={{ width: '100%', marginTop: '10px' }}>
              <select onChange={(e: any) => setOperatingTimeID(e.target.value)} value={operatingTimeID}>
                <option value={0}>-- 選択してください --</option>
                {operatingTime?.slice(1).map((item: any, index: number) => {
                  return (
                    <option key={index} value={item.id} selected={item.id == operatingTimeID}>
                      {item.name}
                    </option>
                  )
                })}
              </select>
            </div>
          </div>
        )}
        <div className={style['offer_select']}>
          <div className={style['offer_select-title']}>肖像の利用範囲</div>
          <p style={{paddingBottom: 0}}>※肖像利用範囲が未確定の場合は「すべて」を指定してください。</p>
          <p>※フライヤーやPOPに肖像を利用する場合は「すべて」を選択してください。</p>
          <div style={{ marginTop: '10px', display: 'inline-grid' }} className={style['calculator__radio']}>
            <input
              id="usage1"
              value={1}
              type="radio"
              checked={usage == 1}
              onChange={(e: any) => setUsage(e.target.value)}
            />
            <label htmlFor="usage1" className={[style['calculator__radio__label'], style['mb']].join(' ')}>
              すべて
            </label>
            <input
              id="usage2"
              value={2}
              type="radio"
              checked={usage == 2}
              onChange={(e: any) => setUsage(e.target.value)}
            />
            <label htmlFor="usage2" className={[style['calculator__radio__label'], style['mb']].join(' ')}>
              テレビCMあり
            </label>
            <input
              id="usage3"
              value={3}
              type="radio"
              checked={usage == 3}
              onChange={(e: any) => setUsage(e.target.value)}
            />
            <label htmlFor="usage3" className={[style['calculator__radio__label'], style['mb']].join(' ')}>
              Webのみ限定
            </label>
            <input
              id="usage4"
              value={4}
              type="radio"
              checked={usage == 4}
              onChange={(e: any) => setUsage(e.target.value)}
            />
            <label htmlFor="usage4" className={[style['calculator__radio__label'], style['mb']].join(' ')}>
              Web＋タクシーCMのみ
            </label>
          </div>
        </div>
        <div className={style['offer_select']} style={{ marginTop: '8px' }}>
          <div className={style['offer_select-title']}>競合企業の排他</div>
          <p>※契約期間中競合となる企業の契約を不可とする場合は「あり」を指定してください。</p>
          <div className={style['calculator__radio']}>
            <input
              id="actionYes"
              value={2}
              type="radio"
              checked={action == 2}
              onChange={(e: any) => setAction(e.target.value)}
            />
            <label htmlFor="actionYes" className={style['calculator__radio__label']}>
              あり
            </label>
            <input
              id="actionNo"
              value={1}
              type="radio"
              checked={action == 1}
              onChange={(e: any) => setAction(e.target.value)}
            />
            <label htmlFor="actionNo" className={style['calculator__radio__label']}>
              なし
            </label>
          </div>
        </div>
      </div>
      <div className={style['offer_note']}>仕事の内容の入力後、シミュレーション結果を表示します</div>
      <div className={styles['btn-area']}>
        <div className={styles['calculator__back']} onClick={props.onBack}>
          <img src="/images/client/arrow_toright_333.png" />
        </div>
        <button className={[styles['calculator__btn'], (constraintTimeUseImageID == 0 || (competition == 2 && operatingTimeID == 0)) ? styles['disabled'] : ''].join(' ')} onClick={handleConfirm}>
          結果を見る
        </button>
        <div style={{ width: '60px' }}></div>
      </div>
    </div>
  )
}

export default OfferAgreement
