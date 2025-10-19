import _ from 'lodash'
import React, { useState } from 'react'
import useMessageDetail from '../../../hooks/useMesageDetail'
import SelectBox from '../../common/SelectBox/SelectBox'

import styles from './message-actions.module.css'

const SelectOptions = [
  { value: '', label: ' -- 選択してください --' },
  { value: '0', label: '［定型文］承知いたしました。' },
  { value: '1', label: '［定型文］メッセージ確認しました。' },
  { value: '2', label: '［定型文］出演内容や出演場所などについて、詳しい内容を教えていただけますでしょうか？' },
  { value: '3', label: '［定型文］起用確定いただける場合は「合格」に変更して決済の完了をお願いいたします。' },
  {
    value: '4',
    label: '［定型文］メッセージの返信をお願いします。',
  },
  {
    value: '5',
    label: '［定型文］選考結果発表予定日を教えてください。',
  },
  {
    value: '6',
    label: '［定型文］日程の都合がつきません。',
  },
  {
    value: '7',
    label: '［定型文］条件が合わないため、今回は参加を控えさせてください。',
  },
]
const MessageActions = ({ disableCancel, setMessageForm, messageForm, onSendClick, onClickMusic }: any) => {
  // const [select, setSelect] = useState<any>(null)
  const [isOpenFileSelect, setIsOpenFileSelect] = useState(false)
  const { messageDetailData } = useMessageDetail()
  const handleChange = (e: any) => {
    setMessageForm((prev: any) => ({ ...prev, message: e.target.value || '' }))
  }
  const handleChangeFile = (e: any) => {
    setMessageForm({ ...messageForm, fileName: e?.target?.value, file: e?.target?.files[0] })
  }
  const isFreeMessageInput = () => {
    if (messageDetailData?.detailJob?.jobType === 0) {
      return (
          messageDetailData?.detailJob?.messages?.obj?.subscriberStatus === 2 || messageDetailData?.detailJob?.messages?.obj?.subscriberStatus === 3
      )
    } else {
      return (
        messageDetailData?.detailJob?.messages?.obj?.subscriberStatus === 7 ||
        messageDetailData?.detailJob?.messages?.obj?.subscriberStatus === 8 ||
        messageDetailData?.detailJob?.messages?.obj?.subscriberStatus === 9 ||
        messageDetailData?.detailJob?.messages?.obj?.subscriberStatus === 10
      )
    }
  }
  const isShowMessageOptions = () => {
    if (messageDetailData?.detailJob?.jobType === 0) {
      return (
          messageDetailData?.detailJob?.messages?.obj?.subscriberStatus === 2 || messageDetailData?.detailJob?.messages?.obj?.subscriberStatus === 3
      )
    } return false;
  }
  const checkSendBtn = () => {
    if (messageDetailData?.detailJob?.jobType == 0) {
      return (
        messageDetailData?.detailJob?.messages?.obj?.subscriberStatus != 4 &&
        messageDetailData?.detailJob?.messages?.obj?.subscriberStatus != 5
      )
    } else {
      return (
        messageDetailData?.detailJob?.messages?.obj?.subscriberStatus != 2 &&
        messageDetailData?.detailJob?.messages?.obj?.subscriberStatus != 3 &&
        messageDetailData?.detailJob?.messages?.obj?.subscriberStatus != 4 &&
        messageDetailData?.detailJob?.messages?.obj?.subscriberStatus != 11
      )
    }
  }
  return (
    <>
      <div className={styles.container}>
        <div className={styles.leftArea}>
          <div className={styles.fileGroup}>
            <input
              type="file"
              id="imgupload"
              style={{ display: 'none' }}
              onChange={handleChangeFile}
              disabled={disableCancel}
            />
            <label
              className={[styles.buttonFile, disableCancel ? styles.disableCancel : ''].join(' ')}
              htmlFor="imgupload"
            >
              画像を挿入
            </label>
          </div>
          {messageForm?.fileName && (
            <>
              <p className={styles.fileDisplay}>{messageForm?.fileName}</p>
              <a
                className={styles.dismissFile}
                onClick={() => {
                  setMessageForm({ ...messageForm, fileName: '', file: '' })
                }}
              >
                [×]
              </a>
            </>
          )}
          {(!isFreeMessageInput() || isShowMessageOptions()) && (
            <div className={styles.selectGroup}>
              <div className={styles.labelSelect}>定型文を使用</div>
              <div className={styles.selectBlock}>
                <SelectBox
                  disable={disableCancel}
                  items={SelectOptions}
                  value={messageForm?.messageSelect?.value || ''}
                  onChange={(value: string) => {
                    const selected = SelectOptions.find((item: any) => item.value === value) || { value: '', label: '' }
                    setMessageForm({
                      ...messageForm,
                      message: SelectOptions[0]?.label === selected?.label ? '' : selected?.label,
                      messageSelect: selected,
                    })
                  }}
                />
              </div>
            </div>
          )}

          <textarea
            disabled={!isFreeMessageInput() || disableCancel}
            readOnly={!isFreeMessageInput()}
            className={styles.textArea}
            value={messageForm?.message || ''}
            onChange={handleChange}
            placeholder=""
          />
        </div>
        <div className={styles.rightArea}>
          <button
            className={[
              styles.buttonSend,
              ((!messageForm?.file && !messageForm?.message) || !checkSendBtn()) && styles.disable,
            ].join(' ')}
            onClick={onSendClick}
            disabled={disableCancel}
          >
            <p className={styles.buttonContent}>メッセージを送信</p>
          </button>
        </div>
      </div>

      <div className={[styles.messageArea, styles.inputAreaSp].join(' ')}>
        <div className={styles.inputMessageSp}>
          {(!isFreeMessageInput() || isShowMessageOptions()) && (
            <div className={styles.selectGroupSp}>
              <div className={styles.selectBlockSp}>
                <SelectBox
                  items={SelectOptions}
                  value={messageForm?.messageSelect?.value || ''}
                  onChange={(value: string) => {
                    const selected = SelectOptions.find((item: any) => item.value === value) || { value: '', label: '' }
                    setMessageForm({
                      ...messageForm,
                      message: SelectOptions[0]?.label === selected?.label ? '' : selected?.label,
                      messageSelect: selected,
                    })
                  }}
                />
              </div>
              <button className={styles.buttonSelectSp}>選択</button>
            </div>
          )}

          {messageForm?.fileName && (
            <>
              <p className={styles.fileDisplay}>{messageForm?.fileName}</p>
              <a
                className={styles.dismissFile}
                onClick={() => {
                  setMessageForm({ ...messageForm, fileName: '', file: '' })
                }}
              >
                [×]
              </a>
            </>
          )}
          <div style={{ display: 'flex', justifyContent: 'space-between' }}>
            {!isOpenFileSelect && (
              <>
                <span
                  className={[styles.fileSelectedSp, disableCancel && styles.disable].join(' ')}
                  onClick={() => !disableCancel && setIsOpenFileSelect(true)}
                ></span>
                <textarea
                  className={styles.textInputSp}
                  value={messageForm?.message || ''}
                  onChange={handleChange}
                  disabled={!isFreeMessageInput() || disableCancel}
                  readOnly={!isFreeMessageInput()}
                  placeholder=""
                ></textarea>
              </>
            )}
            {isOpenFileSelect && (
              <>
                <span className={styles.closeFileSelect} onClick={() => setIsOpenFileSelect(false)}></span>
                <div style={{ width: ' calc(100% - 115px)', display: 'flex', justifyContent: 'space-between' }}>
                  <label htmlFor="filesp" className={styles.btnChooseFile}></label>
                  <input onChange={handleChangeFile} type="file" id="filesp" style={{ display: 'none' }} />
                  <div className={styles.btnChooseFile} onClick={onClickMusic}></div>
                </div>
              </>
            )}
            <button
              className={[
                styles.btnSendSp,
                ((!messageForm?.file && !messageForm?.message) || !checkSendBtn()) && styles.disable,
              ].join(' ')}
              onClick={() => onSendClick(() => setIsOpenFileSelect(false))}
            ></button>
          </div>
        </div>
      </div>
    </>
  )
}

export default MessageActions
