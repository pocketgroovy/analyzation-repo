import { Dialog } from '@mui/material'
import _ from 'lodash'
import { useState } from 'react'
import { hasNegativeTag, offerStatusForClient, subscriberStatusForClient } from 'utils/jobConstant'
import SuccessMessage from '~/client/error/SuccessMessage'
import JobStatusUpdateModal from './JobStatusUpdateModal'
import style from './style.module.css'

export interface Props {
  open: boolean
  onClose: () => void
  data?: any
  job: any
}

export interface ListSubcriber {
  id?: any
  subscriberList?: string
  subscriberStatus?: number
}

const JobMultipleJudgementModal = (props: Props) => {
  const [status, setStatus] = useState('')
  const [selectedCount, setSelectedCount] = useState(0)
  const [underreview, setUnderreview] = useState(false)
  const [unreviewed, setUnreviewed] = useState(false)
  const [errorMessage, setErrorMessage] = useState(false)
  const [openUpdateStatusModal, setOpenUpdateStatusModal] = useState(false)
  const [listSubscriber, setListSubscriber] = useState<any[]>(_.cloneDeep(props.data))

  const getSubscriberStatusText = (subscriberStatus: number, settlementOrder: boolean) => {
    let status = subscriberStatus
    if (props.job.jobType == 0) {
      if (settlementOrder) {
        status = 5
      }
      return subscriberStatusForClient[status]
    } else {
      return offerStatusForClient[status]
    }
  }


  const getSubscriberList = () => {
    const subscriberObj: ListSubcriber = {}
    subscriberObj.id = parseInt(props.job.id, 10)
    subscriberObj.subscriberStatus = parseInt(status)
    
    subscriberObj.subscriberList = listSubscriber.filter((item: any) => item.check == true ).map((item : any) => item.id).join(',')
    return subscriberObj
  }

  const check = (subscriber: any) => {
    let count = selectedCount
    if (subscriber.check) {
      subscriber.check = false
      count--
    } else {
      subscriber.check = true
      count++
    }
    setSelectedCount(count)
    const _checkSubscriber = [...listSubscriber]
    const indexUpdate = _checkSubscriber.indexOf((_subscriber: any) => _subscriber.id === subscriber.id)
    _checkSubscriber[indexUpdate] = subscriber
    setListSubscriber(_checkSubscriber)
  }

  const handleCheckUnderreview = (e: any) => {
    const checked = e.target.checked
    let count = 0
    const _checkUnderreview = [...listSubscriber]
    if (checked) {
      _checkUnderreview.map((item) => {
        if (getSubscriberStatusText(item.subscriberStatus, item.settlementOrder) == e.target.value) item.check = true
        if (item.check == true) {
          count++
        }
        return item
      })
    } else {
      _checkUnderreview.map((item) => {
        if (getSubscriberStatusText(item.subscriberStatus, item.settlementOrder) == e.target.value) item.check = false
        if (item.check == true) {
          count++
        }
        return item
      })
    }
    setListSubscriber(_checkUnderreview)
    setSelectedCount(count)
    if (e.target.id == 'underreview') {
      setUnderreview(checked)
    } else {
      setUnreviewed(checked)
    }
  }
  const handleOpenUpdateStatusModal = () => {
    if (listSubscriber.filter((item) => item.check == true).length == 0) {
      setErrorMessage(true)
    } else {
      setOpenUpdateStatusModal(true)
    }
  }

  return (
    <>
      <Dialog open={props.open} onClose={props.onClose} maxWidth="lg">
        <div className={style['block']}>
          <div className={style['increase-head']}>一括操作</div>
          <div className={style['bulk-operationframe']}>
            <p>
              選択中のキャスト：<span>{selectedCount}名</span>
            </p>
            <div className={style['bulk-checkframe']}>
              <div className={style['bulk-operationframe__checkbox']}>
                <input
                  type="checkbox"
                  id="unreviewed"
                  value="未判定"
                  checked={unreviewed}
                  onChange={handleCheckUnderreview}
                />
                <label htmlFor="unreviewed"></label>
                <p>未判定</p>
              </div>
              <div className={style['bulk-operationframe__checkbox']}>
                <input
                  type="checkbox"
                  id="underreview"
                  value="検討中"
                  checked={underreview}
                  onChange={handleCheckUnderreview}
                />
                <label htmlFor="underreview"></label>
                <p>検討中</p>
              </div>
            </div>
            <div className={style['bulk-operationframe_list']}>
              <ul className={style['bulk-operationframe__castlist']}>
                {listSubscriber.map((subscriber: any, index: number) => (
                  <li className={style['bulk-operationframe__castlist--item']} key={index}>
                    <div className={style['bulk-operationframe__index']}>
                      <div className={style['bulk-operationframe__checkbox']}>
                        <input
                          type="checkbox"
                          onChange={() => check(subscriber)}
                          checked={subscriber.check || false}
                          id={subscriber.id}
                        />
                        <label htmlFor={subscriber.id}></label>
                      </div>
                      <div className={style['bulk-operationframe__thumb']}>
                        <img src={subscriber.imagePath} alt="" />
                      </div>
                      <div className={style['bulk-operationframe__castNameBox']}>
                        <div className={style['bulk-operationframe__castName']}>
                          <a className={[style['bulk-operationframe__castName--name'], style['newbadge']].join(' ')}>
                            {subscriber.nickname}&nbsp;&nbsp;&nbsp;
                            {subscriber.clientUnreadMessageCount != 0 && (
                              <span className={[style['newbadge__icon'], style['horizon']].join(' ')}>
                                {subscriber.clientUnreadMessageCount}
                              </span>
                            )}
                          </a>
                        </div>
                        <div>
                          <div className={style['bulk-operationframe__status']}>
                            {getSubscriberStatusText(subscriber.subscriberStatus, subscriber.settlementOrder)}
                          </div>
                          <div className={style['offerCast-left__row3']}>
                            {hasNegativeTag(subscriber) && (
                              <span className={style['offerCast-left__attention']}>注意</span>
                            )}
                          </div>
                        </div>
                      </div>
                    </div>
                  </li>
                ))}
              </ul>
            </div>
          </div>
          <div className={style['modal_bottom_offer']}>
            <div className={style['increase-btn__bulk-operation']}>
              <div className={style['increase-btn__bulk-operation--item']}>
                <a className={style['increase-btn__bulk-operation--cancel']} onClick={props.onClose}>
                  キャンセル
                </a>
              </div>
              <div className={style['messages-detail__changestatus']}>
                <label>
                  <select
                    name=""
                    value={status}
                    onChange={(e) => {
                      setStatus(e.target.value)
                    }}
                  >
                    <option value="">判定する</option>
                    <option value="2">合格候補</option>
                    <option value="3">検討中</option>
                    <option value="4">不採用</option>
                  </select>
                </label>
                <a
                  className={`${style['messages-detail__changestatus__btn']} ${style[!status ? 'disabled' : '']}`}
                  onClick={handleOpenUpdateStatusModal}
                >
                  適用
                </a>
              </div>
            </div>
          </div>
        </div>
      </Dialog>
      
      {openUpdateStatusModal && (
        <JobStatusUpdateModal
          open={openUpdateStatusModal}
          onClose={() => setOpenUpdateStatusModal(false)}
          data={getSubscriberList()}
          status={status}
          jobType={props.job.jobType}
          isList={true}
        />
      )}
      {errorMessage && <SuccessMessage onClose={() => setErrorMessage(false)} text={'キャストが選択されていません'} />}
    </>
  )
}

export default JobMultipleJudgementModal
