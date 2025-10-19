import { useState } from 'react'
import ErrorMessage from '~/client/error/ErrorMessage'
import SuccessMessage from '~/client/error/SuccessMessage'
import JobStatusUpdateModal from '../Modal/JobStatusUpdateModal'
import style from './styleCastManager.module.css'

export interface Subscriber {
  id?: any
  subscriberId?: number
  imagePath?: string
  nickname?: string
  subscriberStatus?: number
  subscriberStatusText?: string
  version?: any
}
const TabSelect = ({ onChange, data, subscriber, active }: any) => {
  const [errorMessage, setErrorMessage] = useState(false)
  const [status, setStatus] = useState('')
  const [openUpdateStatusModal, setOpenUpdateStatusModal] = useState(false)
  const [openAlert, setOpenAlert] = useState(false)
  const handleChangeTab = (value: number) => {
    onChange(value)
    sessionStorage.setItem('tabDraftList', '1');
  }

  const editSubscriber = () => {
    const subscriberObj: Subscriber = {}
    subscriberObj.id = parseInt(subscriber?.id, 10)
    subscriberObj.subscriberId = parseInt(subscriber?.id, 10)
    subscriberObj.imagePath = subscriber?.imagePath
    subscriberObj.nickname = subscriber?.nickname
    subscriberObj.subscriberStatus = subscriber?.subscriberStatus
    subscriberObj.subscriberStatusText = subscriber?.subscriberStatusText
    subscriberObj.version = parseInt(subscriber?.version, 10)
    return subscriberObj
  }

  const handleOpenAlert = () => {
    if (data.job.jobType == 0 && subscriber?.subscriberStatus == 0) {
      setOpenAlert(true)
    }
  }

  return (
    <>
      <div className={style['head-menu']}>
        <div className={style['menu']}>
          <a
            className={`${style['menu_item']} ${style[active === 1 ? 'current' : '']}`}
            onClick={() => handleChangeTab(1)}
          >
            プロフィール
          </a>
          {data.job.jobType === 0 && subscriber?.subscriberStatus !== 4 && (
            <a
              className={`${style['menu_item']} ${style[active === 2 ? 'current' : '']}`}
              onClick={() => handleChangeTab(2)}
            >
              エントリー詳細
            </a>
          )}
          {data.job.jobType === 0 && subscriber?.subscriberStatus === 4 && (
            <a className={`${style['menu_item']} ${style['disable']}`}>エントリー詳細</a>
          )}
          {((data.job.jobType === 0 && subscriber?.subscriberStatus !== 0) ||
            (data.job.jobType === 1 &&
              (subscriber?.subscriberStatus === 2 ||
                subscriber?.subscriberStatus === 3 ||
                subscriber?.subscriberStatus === 4 ||
                subscriber?.subscriberStatus === 7 ||
                subscriber?.subscriberStatus === 8 ||
                subscriber?.subscriberStatus === 9 ||
                subscriber?.subscriberStatus === 10))) && (
            <a
              className={`${style['menu_item']} ${style[active === 3 ? 'current' : '']}`}
              onClick={() => handleChangeTab(3)}
            >
              メッセージ
            </a>
          )}
          {((data.job.jobType === 0 && subscriber?.subscriberStatus === 0) ||
            (data.job.jobType === 1 && subscriber?.subscriberStatus === 6)) && (
            <a className={`${style['menu_item']} ${style['disable']}`} onClick={handleOpenAlert}>
              メッセージ
            </a>
          )}
          {(data.job.jobType === 0 && subscriber?.settlementOrder) ||
          (data.job.jobType === 1 && subscriber?.subscriberStatus === 10) ? (
            <a
              className={`${style['menu_item']} ${style[active === 4 ? 'current' : '']}`}
              onClick={() => handleChangeTab(4)}
            >
              提出物チェック
            </a>
          ) : (
            <a className={`${style['menu_item']} ${style['disable']}`}>提出物チェック</a>
          )}
        </div>
        {data.job.jobType === 1 && subscriber?.subscriberStatus === 8 && (
          <div className={style['offerCast-right__head']}>
            <div className={style['offerCast-right__regidate']}>
              <select
                value={status}
                onChange={(e) => {
                  setStatus(e.target.value)
                }}
              >
                <option value="">キャスト承諾</option>
                <option value="4">不成立</option>
              </select>
            </div>
            <div className={style['offerCast-right__apply']}>
              <a
                onClick={() => {
                  if (!status) {
                    setErrorMessage(!errorMessage)
                  } else {
                    setOpenUpdateStatusModal(!openUpdateStatusModal)
                  }
                }}
                className={`${style['offerCast-right__apply--apply']} ${style[!status ? 'disabled' : '']}`}
              >
                適用
              </a>
            </div>
          </div>
        )}
        {data.job.jobType === 0 && (
          <div className={style['offerCast-right__head']}>
            <div className={style['offerCast-right__regidate']}>
              <select
                value={status}
                onChange={(e) => {
                  setStatus(e.target.value)
                }}
                style={{ fontSize: '16px' }}
                className={
                  style[!(subscriber?.subscriberStatus == 0 || subscriber?.subscriberStatus == 3) ? 'disabled' : '']
                }
              >
                <option value="">判定する</option>
                <option value="2">合格候補</option>
                <option value="3">検討中</option>
                <option value="4">不採用</option>
              </select>
            </div>
            <div className={style['offerCast-right__apply']}>
              <a
                onClick={() => {
                  if (!status) {
                    setErrorMessage(!errorMessage)
                  } else {
                    setOpenUpdateStatusModal(!openUpdateStatusModal)
                  }
                }}
                className={[
                  style['offerCast-right__apply--apply'],
                  !(subscriber?.subscriberStatus == 0 || subscriber?.subscriberStatus == 3) ? style['disabled'] : '',
                ].join(' ')}
              >
                適用
              </a>
            </div>
          </div>
        )}
      </div>
      <JobStatusUpdateModal
        open={openUpdateStatusModal}
        onClose={() => setOpenUpdateStatusModal(false)}
        data={editSubscriber()}
        status={status}
        jobType={data.job.jobType}
        isList={false}
      />
      {errorMessage && (
        <ErrorMessage
          open={errorMessage}
          onClose={() => setErrorMessage(false)}
          text={'ステータスが選択されていません'}
        />
      )}
      {openAlert && (
        <SuccessMessage
          onClose={() => setOpenAlert(false)}
          text={'キャストへの判定を行ってください。\n検討中、または合格にすることでメッセージを送信いただけます。'}
        />
      )}
    </>
  )
}

export default TabSelect
