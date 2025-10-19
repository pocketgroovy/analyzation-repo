import { useSearchWiki } from 'hooks/useSearchWiki'
import { useEffect, useState } from 'react'
import style from './style.module.css'
import styles from '~/simulator/simulator_1/style.module.css'
import adminResource from 'services/adminResource'
import { useRouter } from 'next/router'
import { useDataParent } from 'hooks/useDataParent'
import { adjustCastName } from 'utils/formats'

export interface Props {
  onBack: () => void
}

const OfferEvent = (props: Props) => {
  const router = useRouter()
  const [dataParent, handleSubmit] = useDataParent()
  const [name, setName] = useSearchWiki()
  const [constraintTime, setConstraintTime] = useState<any[]>()
  const [amountTravelList, setAmountTravelList] = useState<any[]>()
  const [constraintTimeID, setConstraintTimeID] = useState(dataParent.selectedOfferEvent?.constraintTimeId || 0)
  const [amountTravelListID, setAmountTravelListID] = useState(dataParent.selectedOfferEvent?.amountOfTravelId || 0)
  const [address, setAddress] = useState(dataParent.selectedOfferEvent?.addressId || 1)
  const [media, setMedia] = useState(dataParent.selectedOfferEvent?.mediaAttractionId || 2)
  const [imageUse, setImageUse] = useState(dataParent.selectedOfferEvent?.optionUseImageId || 2)

  const fetchConstraintTime = async () => {
    const result = await adminResource.getConstraintTime()
    if (result.data) {
      setConstraintTime(result.data)
    }
  }

  const fetchAmountTravelList = async () => {
    const result = await adminResource.getAmountTravelList()
    if (result.data) {
      setAmountTravelList(result.data)
    }
  }

  const changePage = (url: string) => {
    router.push(url)
  }

  const handleConfirm = async () => {
    const constraintTimeId = constraintTimeID
    const placeOfEventId = address
    const amountOfTravelId = amountTravelListID
    const mediaAttractionId = media
    const optionUseImageId = imageUse
    const ggId = dataParent.castRank.ggId
    const wkId = dataParent.castRank.wkId
    const result = await adminResource.getOfferEventResult(
      constraintTimeId,
      placeOfEventId,
      amountOfTravelId,
      mediaAttractionId,
      optionUseImageId,
      ggId,
      wkId
    )
    if (result.data) {
      handleSubmit({ childOfStep2: 1 })
      handleSubmit({ resultOfferEvent: result.data })
      handleSubmit({
        selectedOfferEvent: {
          constraintTimeId: constraintTimeID,
          amountOfTravelId: amountTravelListID,
          mediaAttractionId: media,
          optionUseImageId: imageUse,
          addressId: address,
        },
      })
    }
    changePage('/simulator/simulator_3')
  }

  useEffect(() => {
    fetchConstraintTime()
    fetchAmountTravelList()
  }, [])
  return (
    <div className={style['calculator02']}>
      <div className={style['calculator02_title']}>イベントへの出演内容入力</div>
      <div className={style['calculator02_castName']} style={{marginBottom: '40px'}}>
        <div>{adjustCastName(name)}（{dataParent?.resultWikiAccept?.genreName}）<span>さん</span></div>
        <p className={style['calculator__confirm-text']}>オファーする「イベント出演」の内容を入力してください</p>
      </div>
      <div className={style['offer_content']}>
        <div className={style['offer_select']}>
          <div className={style['offer_select-title']}>イベント出演にかかる拘束時間</div>
          <p>※「イベント出演時間に前後1時間を加えた時間」を目安として算出指定ください。</p>
          <div className={styles['genre_select']} style={{ width: '100%' }}>
            <select onChange={(e: any) => setConstraintTimeID(e.target.value)} value={constraintTimeID}>
              <option value={0}>-- 選択してください --</option>
              {constraintTime?.map((item: any, index: number) => {
                return (
                  <option key={index} value={item.id} selected={item.id == constraintTimeID}>
                    {item.name}
                  </option>
                )
              })}
            </select>
          </div>
        </div>
        <div className={style['offer_select']}>
          <div className={style['offer_select-title']}>イベント出演の場所</div>
          <div style={{ marginTop: '10px' }} className={style['calculator__radio']}>
            <input
              id="addressIn"
              value={1}
              type="radio"
              checked={address == 1}
              onChange={(e: any) => setAddress(e.target.value)}
            />
            <label htmlFor="addressIn" className={style['calculator__radio__label']}>
              都内
            </label>
            <input
              id="addressOut"
              value={2}
              type="radio"
              checked={address == 2}
              onChange={(e: any) => setAddress(e.target.value)}
            />
            <label htmlFor="addressOut" className={style['calculator__radio__label']}>
              都内以外
            </label>
          </div>
        </div>
        {address == 2 && (
          <div className={style['offer_select']}>
            <div className={style['offer_select-title']}>都内からの一人あたりの交通費</div>
            <p>※ 公共交通機関での一人あたりのおおよその交通費を指定してください。</p>
            <div className={styles['genre_select']} style={{ width: '100%' }}>
              <select onChange={(e: any) => setAmountTravelListID(e.target.value)} value={amountTravelListID}>
                <option value={0}>-- 選択してください --</option>
                {amountTravelList?.map((item: any, index: number) => {
                  return (
                    <option key={index} value={item.id} selected={item.id == amountTravelListID}>
                      {item.name}
                    </option>
                  )
                })}
              </select>
            </div>
          </div>
        )}
        <div className={style['offer_select']}>
          <div className={style['offer_select-title']}>メディア取材</div>
          <div style={{ marginTop: '10px' }} className={style['calculator__radio']}>
            <input
              id="mediaYes"
              value={2}
              type="radio"
              checked={media == 2}
              onChange={(e: any) => setMedia(e.target.value)}
            />
            <label htmlFor="mediaYes" className={style['calculator__radio__label']}>
              あり
            </label>
            <input
              id="mediaNo"
              value={1}
              type="radio"
              checked={media == 1}
              onChange={(e: any) => setMedia(e.target.value)}
            />
            <label htmlFor="mediaNo" className={style['calculator__radio__label']}>
              なし
            </label>
          </div>
        </div>
        <div className={style['offer_select']}>
          <div className={style['offer_select-title']}>イベント告知のための肖像利用</div>
          <p>※イベント告知のためのフライヤーやWEBサイトで宣材写真を利用する場合、「あり」を指定してください。</p>
          <div className={style['calculator__radio']}>
            <input
              id="WebYes"
              value={2}
              type="radio"
              checked={imageUse == 2}
              onChange={(e: any) => setImageUse(e.target.value)}
            />
            <label htmlFor="WebYes" className={style['calculator__radio__label']}>
              あり
            </label>
            <input
              id="WebNo"
              value={1}
              type="radio"
              checked={imageUse == 1}
              onChange={(e: any) => setImageUse(e.target.value)}
            />
            <label htmlFor="WebNo" className={style['calculator__radio__label']}>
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
        <button
          className={[
            styles['calculator__btn'],
            constraintTimeID == 0 || (address == 2 && amountTravelListID == 0) ? styles['disabled'] : '',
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

export default OfferEvent
