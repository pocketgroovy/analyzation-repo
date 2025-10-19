import React, { useEffect, useRef } from 'react'
import styles from './message-warning.module.css'
import Modal from '../../common/Modal/Modal'
const MessageWarning = ({ show, onClose, data, onClickCheckBox }: any) => {
  // const ref: any = useRef(null)

  // useEffect(() => {
  //   document.addEventListener('mousedown', handleClickOutside)
  //   return () => {
  //     document.removeEventListener('mousedown', handleClickOutside)
  //   }
  // })

  // const handleClickOutside = (e: any) => {
  //   if (!ref?.current?.contains(e.target)) {
  //     onClose()
  //   }
  // }
  return (
    <Modal show={show} maxWidth="100%">
      <div className={styles.wrap}>
        <div className={styles.wrapInner}>
          <div className={styles.header}>
            <div className={styles.closeBtn} onClick={onClose}>
              ×
            </div>
            <div className={styles.title}>
              <span className={styles.titleContent}>注意｜まだオファーは確定していません</span>
            </div>
          </div>
          <div className={styles.modalBody}>
            クライアントの決済が完了すると契約完了となります。
            <br />
            具体的な進行のやりとりは契約完了後に行うようにしてください。
            <br />
            決済状況がわからない場合は、クライアントに確認をしましょう。
          </div>
          <div className={styles.checkBoxGroup}>
            <input
              onChange={onClickCheckBox}
              checked={data.checked}
              className={styles.checkBox}
              type="checkbox"
              name="checkDisable"
            />
            <label className={styles.labelCheckbox} htmlFor="checkDisable">
              今後、このメッセージを表示しない
            </label>
          </div>
          <button className={styles.btn} onClick={onClose}>
            閉じる
          </button>
        </div>
      </div>
    </Modal>
  )
}

export default MessageWarning
