import { Dialog } from '@mui/material'
import _ from 'lodash'
import { useState } from 'react'
import { offerStatusForClient, subscriberStatusForClient } from 'utils/jobConstant'
import SuccessMessage from '~/client/error/SuccessMessage'
import JobMultipleMessageEditModal from './JobMultipleMessageEditModal'
import style from './style.module.css'

export interface Props {
  onClose: () => void
  data?: any
  job: any
}

const JobMultipleMessageListModal = (props: Props) => {
  const [errorMessage, setErrorMessage] = useState(false)
  const [openMultipleMessageEditModal, setOpenMultipleMessageEditModal] = useState(false)
  const [selectedCount, setSelectedCount] = useState(0)
  const [underreview, setUnderreview] = useState(false)
  const [passed, setPassed] = useState(false)

  const [listSubscriber, setListSubscriber] = useState<any[]>(
    _.cloneDeep(props.data.filter((i: any) => i.cancelType === null))
  )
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

  const convertStatus = (subscriberStatus: number) => {
    let status = subscriberStatus
    if (props.job.jobType == 0) {
      if (subscriberStatus == 2) {
        status = 5
      }
    } else {
      if (subscriberStatus == 7) {
        status = 3
      } else if (subscriberStatus == 9 || subscriberStatus == 10 || subscriberStatus == 8) {
        status = 5
      }
    }
    return status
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
        if (convertStatus(item.subscriberStatus) == e.target.value) item.check = true
        if (item.check == true) {
          count++
        }
        return item
      })
    } else {
      _checkUnderreview.map((item) => {
        if (convertStatus(item.subscriberStatus) == e.target.value) item.check = false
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
      setPassed(checked)
    }
  }

  const openMessageEditModal = () => {
    if (listSubscriber.filter((item) => item.check == true).length == 0) {
      setErrorMessage(true)
    } else {
      setOpenMultipleMessageEditModal(true)
    }
  }
  return (
    <>
      <Dialog open={true} onClose={props.onClose} maxWidth="md">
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
                  id="underreview"
                  value="3"
                  checked={underreview}
                  onChange={handleCheckUnderreview}
                />
                <label htmlFor="underreview"></label>
                <p>検討中</p>
              </div>
              <div className={style['bulk-operationframe__checkbox']}>
                <input type="checkbox" id="passed" value="5" checked={passed} onChange={handleCheckUnderreview} />
                <label htmlFor="passed"></label>
                <p>合格</p>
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
                        <div className={style['bulk-operationframe__status']}>
                          {getSubscriberStatusText(subscriber.subscriberStatus, subscriber.settlementOrder)}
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
              <a className={style['increase-btn__bulk-operation--cancel']} onClick={props.onClose}>
                キャンセル
              </a>
              <a className={style['increase-btn__bulk-operation--input']} onClick={openMessageEditModal}>
                一括メッセージの作成へ
              </a>
            </div>
          </div>
        </div>
      </Dialog>
      {openMultipleMessageEditModal && (
        <JobMultipleMessageEditModal
          onClose={() => setOpenMultipleMessageEditModal(false)}
          job={props.job}
          selectedSubscribers={listSubscriber}
          subscribers={props.data}
        />
      )}
      {errorMessage && <SuccessMessage onClose={() => setErrorMessage(false)} text={'キャストが選択されていません'} />}
    </>
  )
}

export default JobMultipleMessageListModal
