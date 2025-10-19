import { Dialog } from '@mui/material'
import _ from 'lodash'
import { useEffect, useMemo, useState } from 'react'
import clientResource from 'services/clientResource'
import { hasNegativeTag, offerStatusForClient, subscriberStatusForClient } from 'utils/jobConstant'
import style from './style.module.css'

export interface Props {
  open: boolean
  onClose: () => void
  data?: any
}

export const getSubscriberStatusText = (subscriberStatus: number, settlementOrder: boolean) => {
  let status = subscriberStatus
  if (settlementOrder) {
    status = 5
  }
  return subscriberStatusForClient[status]
}

const CandidateDisplayedListFeatureModal = (props: Props) => {
  const [status, setStatus] = useState('')
  const [checkAll, setCheckAll] = useState(true)
  const [activeStatus, setActiveStatus] = useState(1)
  const [isCheckAll, setIsCheckAll] = useState(false)
  const [listSubscriber, setListSubscriber] = useState(
    props.data.castList.filter((item: any) => item.subscriberStatus != 4)
  )
  const [pinCast, setPinCast] = useState<any[]>(_.cloneDeep(listSubscriber))

  useEffect(() => {
    pinCast.map((item : any) => item.checkpin = item.candidateFlag)
  }, [props.open])

  const filterCast = useMemo(() => {
    
    if (activeStatus == 1) return [...pinCast]
    return pinCast.filter((item: any) => item.subscriberStatus == activeStatus)
  }, [activeStatus, status])
  const handleCheckAll = (e: any) => {
    const checked = e.target.checked
    const _pinCast = [...pinCast]
    if (checked) {
      _pinCast.map((item) => (item.checkpin = true))
    } else {
      _pinCast.map((item) => (item.checkpin = false))
    }
    setPinCast(_pinCast)
    setIsCheckAll(checked)
  }

  const openUpdateStatusModal = async () => {
    var dataSender = new Array()
    pinCast.map((item: any) => { item.checkpin != null && item.candidateFlag != item.checkpin ? dataSender.push({ 'id': item.id, 'candidateFlag': item.checkpin ? 1 : 0, 'jobType': item.jobType }) : null })

    const result = await clientResource.updateCandidateFlag(dataSender)
    if (result?.status == 200) {
      location.reload()
    }
  }

  function sorts(a: any, b: any, propertyName: any) {
    switch (propertyName) {
      case 'instagramFollowerCount':
        return b.instagramFollowerCount - a.instagramFollowerCount
        break
      case 'twitterFollowerCount':
        return b.twitterFollowerCount - a.twitterFollowerCount
        break
      case 'youtubeChannelRegisteredCount':
        return b.youtubeChannelRegisteredCount - a.youtubeChannelRegisteredCount
        break
      case 'tiktokFollowerCount':
        return b.tiktokFollowerCount - a.tiktokFollowerCount
        break
      case 'age':
        return a.age - b.age
        break
      case 'height':
        return a.height - b.height
        break
      case 'currentPrefecturesId':
        return a.currentPrefecturesId - b.currentPrefecturesId
        break
      case 'appointments':
        return a.appointments - b.appointments
        break
      default:
        return a.id - b.id
    }
  }
  const sortStatusCast = (propertyName: any) => {
    setStatus(propertyName)
    let subs = [...pinCast]
    subs.sort(function (a: any, b: any) {
      return sorts(a, b, propertyName)
    })
    setPinCast(subs)
  }

  const checkPin = (subscriber: any) => {
    if (subscriber.checkpin) {
      subscriber.checkpin = false
    } else {
      subscriber.checkpin = true
    }
    const _pinCast = [...pinCast]
    const indexUpdate = _pinCast.indexOf((_subscriber: any) => _subscriber.id === subscriber.id)
    _pinCast[indexUpdate] = subscriber
    setPinCast(_pinCast)
  }

  return (
    <>
      <Dialog open={props.open} onClose={props.onClose} maxWidth={'lg'}>
        <div className={style['block']} style={{width: '605px'}}>
          <div className={style['increase-head-list-feature']}>候補者リストにピックアップするキャストを選定</div>
          <div className={style['propeties-count']}>
            <div style={{ display: 'flex', justifyContent: 'space-between' }}>
              <div style={{ padding: '17px 15px 0 0', display: 'flex' }}>
                <p
                  className={`${style['style-pointer']} ${activeStatus == 1 ? style['style-subscriber-status'] : ''}`}
                  onClick={() => {
                    setActiveStatus(1)
                  }}
                >
                  すべて ({listSubscriber.length})
                </p>
                <p>&#160;&#160;|&#160;&#160;</p>
                <p
                  className={`${style['style-pointer']} ${activeStatus == 0 ? style['style-subscriber-status'] : ''}`}
                  onClick={() => {
                    setActiveStatus(0)
                  }}
                >
                  未検討 ({listSubscriber.filter((item: any) => item.subscriberStatus == 0).length})
                </p>
                <p>&#160;&#160;|&#160;&#160;</p>
                <p
                  className={`${style['style-pointer']} ${activeStatus == 3 ? style['style-subscriber-status'] : ''}`}
                  onClick={() => {
                    setActiveStatus(3)
                  }}
                >
                  検討中 ({listSubscriber.filter((item: any) => item.subscriberStatus == 3).length})
                </p>
                <p>&#160;&#160;|&#160;&#160;</p>
                <p
                  className={`${style['style-pointer']} ${activeStatus == 2 ? style['style-subscriber-status'] : ''}`}
                  onClick={() => {
                    setActiveStatus(2)
                  }}
                >
                  合格 ({listSubscriber.filter((item: any) => item.subscriberStatus == 2).length})
                </p>
              </div>
              <div
                className={style['select-box-list-function']}
                style={{ width: '198px', right: '2px', paddingTop: '7px', paddingRight: 0 }}
              >
                <select
                  name="propertyName"
                  onChange={(e) => {
                    setStatus(e.target.value)
                    sortStatusCast(e.target.value)
                  }}
                >
                  <option value="">並び替え</option>
                  <option value="instagramFollowerCount">Instagram</option>
                  <option value="twitterFollowerCount">Twitter</option>
                  <option value="youtubeChannelRegisteredCount">YouTube</option>
                  <option value="tiktokFollowerCount">Tiktok</option>
                  <option value="age">年齢</option>
                  <option value="height">身長</option>
                  <option value="currentPrefecturesId">都道府県</option>
                  <option value="appointments">実績数</option>
                </select>
              </div>
            </div>

            <div className={style['bulk-checkframe-list-feature']} style={{ padding: '0px' }}></div>
            <div className={style['bulk-operationframe-list-feature_list']}>
              <ul className={style['bulk-operationframe-list-feature__castlist']}>
                <li style={{ height: '30px', borderBottom: '1px solid #e1e1e9' }}>
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                    <div className={style['bulk-operationframe__checkbox']} style={{ margin: '5px 24px 0 24px' }}>
                      <input type="checkbox" id="unreviewed" checked={isCheckAll} onChange={handleCheckAll} />
                      <label htmlFor="unreviewed"></label>
                    </div>
                    <div>
                      <p style={{ fontSize: '12px', paddingRight: '200px' }}>キャスト情報</p>
                    </div>
                    <div>
                      <p style={{ fontSize: '12px', paddingRight: '45px' }}>ステータス</p>
                    </div>
                  </div>
                </li>
                {filterCast.map((subscriber: any, index: number) => (
                  <li key={index} className={style['bulk-operationframe-list-feature__castlist--item']}>
                    <div className={style['bulk-operationframe-list-feature__index']}>
                      <div
                        className={style['bulk-operationframe-list-feature__checkbox_feature']}
                        style={{ paddingTop: '15px' }}
                      >
                        <input
                          type="checkbox"
                          id={subscriber.id}
                          onChange={() => checkPin(subscriber)}
                          checked={subscriber.checkpin}
                        />
                        <label htmlFor={subscriber.id}></label>
                      </div>
                      <div
                        className={style['bulk-operationframe-list-feature__thumb']}
                        style={{ position: 'relative', paddingTop: '15px' }}
                      >
                        <img src={subscriber.imagePath} alt="" style={{ objectFit: 'cover' }} />
                        {subscriber.logo != null && subscriber.logo.castGenreImage == null && (
                          <div
                            className={style['offerCast-left__thumb__production_logo']}
                            style={{ backgroundImage: "url('/images/enterprise/prod-noimage.png')" }}
                          ></div>
                        )}
                        {subscriber.logo != null && subscriber.logo.castGenreImage != null && (
                          <div
                            className={style['offerCast-left__thumb__production_logo']}
                            style={{
                              backgroundImage: `url(/uploaded/castlist/${subscriber.logo.tagCastListId}/${subscriber.logo.castGenreImage})`,
                            }}
                          ></div>
                        )}
                      </div>
                      <div
                        className={style['bulk-operationframe-list-feature__castName']}
                        style={{ paddingTop: '15px' }}
                      >
                        <a
                          className={`${style['bulk-operationframe-list-feature__castName--name']} ${style['newbadge']}`}
                        >
                          {subscriber.nickname}&nbsp;&nbsp;&nbsp;
                          {subscriber.clientUnreadMessageCount != 0 && (
                            <span className={`${style['newbadge__icon']} ${style['horizon']}`}>
                              {subscriber.clientUnreadMessageCount}
                            </span>
                          )}
                          <p className={style['list-feature-profile']}>{subscriber.profileCode}</p>
                        </a>
                      </div>
                      <div style={{ paddingTop: '30px', marginLeft: 'auto' }}>
                        <div>
                          {subscriber.jobType == 0 && (
                            <div className={style['bulk-operationframe-list-feature__status']}>
                              {getSubscriberStatusText(subscriber.subscriberStatus, subscriber.settlementOrder)}
                            </div>
                          )}
                          {subscriber.jobType == 1 && (
                            <div className={style['bulk-operationframe-list-feature__status']}>
                              {offerStatusForClient[subscriber.subscriberStatus]}
                            </div>
                          )}
                        </div>

                        <div className={style['offerCast-left__row3']}>
                          {hasNegativeTag(subscriber) && (
                            <span className={style['offerCast-left__attention']}>注意</span>
                          )}
                        </div>
                      </div>
                    </div>
                  </li>
                ))}
              </ul>
            </div>
          </div>
          <div className={style['modal_bottom_offere-list-feature']}>
            <div className={style['increase-btn__bulk-operation-list-feature']}>
              <div className={style['increase-btn__bulk-operation-list-feature--item']}>
                <a className={style['increase-btn__bulk-operation-list-feature--cancel']} onClick={props.onClose}>
                  キャンセル
                </a>
              </div>
              <div className={style['offerCast-right__apply--apply']}>
                <a
                  className={style['increase-btn__bulk-operation-list-feature--apply']}
                  onClick={() => openUpdateStatusModal()}
                >
                  <img src="/images/icon-refresh.png" />
                  &ensp;リスト機能を更新する
                </a>
              </div>
            </div>
          </div>
        </div>
      </Dialog>
    </>
  )
}

export default CandidateDisplayedListFeatureModal
