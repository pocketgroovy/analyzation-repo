import { Dialog } from '@mui/material'
import { useState } from 'react'
import clientResource from 'services/clientResource'
import { getMessageTemplate, replaceURLs, templateType } from 'utils/jobConstant/messageTemplate'
import Message from '~/client/error/Message'
import LoadingWave from '~/common/Loading/LoadingWave'
import ConfirmModal from './MessageModal/ConfirmModal'
import style from './style.module.css'

export interface Props {
  onClose: () => void
  selectedSubscribers?: any
  job?: any
  subscribers?: any
}

const JobMultipleMessageEditModal = (props: Props) => {
  const [showConfirm, setShowConfirm] = useState(false)
  const [success, setSuccess] = useState(false)
  const [checkedCast, setCheckedCast] = useState(() =>
    props.selectedSubscribers.filter((item: any) => item.check == true)
  )
  const [inputMessage, setInputMessage] = useState('')
  const [showLoading, setShowLoading] = useState(false)

  const templateSelect = (e: React.ChangeEvent<HTMLSelectElement>) => {
    let template = getMessageTemplate(e.target.value, props.job.jobName, null) || ''
    setInputMessage(template)
  }
  const removeSelect = (id: number) => {
    const _afterRemoveCast = [...checkedCast].filter((item) => item.id != id)
    setCheckedCast(_afterRemoveCast)
  }

  const handleShowConfirm = () => {
    setShowConfirm(true)
  }

  const sendMessage = async () => {
    setShowLoading(true)
    const sendMessage = replaceURLs(inputMessage)
    let sendSubscribers = []
    for (var i = 0; i < checkedCast.length; i++) {
      sendSubscribers.push(checkedCast[i].id)
    }
    const sendMessageData = {
      id: props.job.id,
      jobType: props.job.jobType,
      message: sendMessage,
      subscriberIds: sendSubscribers,
    }
    const result = await clientResource.jobSubscriberSendAllMessage(sendMessageData)
    setShowLoading(false)
    if (result.status == 200) {
      setSuccess(true)
      setInputMessage('')
    }
  }
  return (
    <>
      <Dialog open={true} onClose={props.onClose} maxWidth="md">
        <div className={style['block']}>
          <div className={style['increase-head']}>一括メッセージの編集</div>
          <div className={style['message-bulk-frame']}>
            <div className={style['message-bulk']}>
              <div className={style['message-bulk__back']}>
                <a style={{ cursor: 'pointer' }} onClick={props.onClose}>
                  選択画面に戻る
                </a>
              </div>
              <div className={style['message-bulk__select-cast']}>
                <p>
                  選択中のキャスト：<span>{checkedCast.length}名</span>
                </p>
                <div className={style['message-bulk__select-cast--cast']}>
                  <div className={style['cast-select-scroll']}>
                    <ul>
                      {checkedCast.map((subscriber: any, index: number) => (
                        <li
                          id="subscriber_{{subscriber.id}}"
                          className={[style['banner'], style['banner-view']].join(' ')}
                          key={index}
                        >
                          <img src={subscriber.imagePath} alt="" />
                          <a>
                            <div className={style['mask']} onClick={() => removeSelect(subscriber.id)}>
                              <span></span>
                            </div>
                          </a>
                        </li>
                      ))}
                    </ul>
                  </div>
                </div>
              </div>
            </div>
            <div className={style['messages-detail__input']}>
              <div className={style['messages-detail__input__col1']}>
                <div className={style['messages-detail__input__format']}>
                  <label htmlFor="">
                    <span>定型文を使用</span>
                    <select onChange={templateSelect}>
                      <option value="">-</option>
                      {Object.keys(templateType).map((key: string) => (
                        <option key={key} value={key}>
                          {templateType[key]}
                        </option>
                      ))}
                    </select>
                  </label>
                  <textarea
                    value={inputMessage}
                    onChange={(e) => {
                      setInputMessage(e.target.value)
                    }}
                    name=""
                    id=""
                    cols={30}
                    rows={10}
                    placeholder="メッセージを入力してください。"
                  ></textarea>
                </div>
              </div>
            </div>
          </div>
          <div className={style['modal_bottom_offer']}>
            <div className={style['increase-btn']}>
              <a className={style['increase-btn__cancel']} onClick={props.onClose}>
                キャンセル
              </a>
              <a className={style['increase-btn__input']} onClick={handleShowConfirm}>
                送信する
              </a>
            </div>
          </div>
        </div>
      </Dialog>
      {showConfirm && <ConfirmModal onConfirm={sendMessage} onClose={() => setShowConfirm(false)} />}
      {success && <Message open={success} onClose={() => setSuccess(false)} text={'メッセージを送信しました'} />}
      {showLoading && <LoadingWave show={showLoading} />}
    </>
  )
}

export default JobMultipleMessageEditModal
