import React, { useEffect, useRef } from 'react'
import Modal from '../../common/Modal/Modal'

import styles from './confirm-message.module.css'
const ConfirmMessage = ({
  onClose,
  onCancel,
  onOk,
  show,
  content = '報酬増額を拒否いたします。よろしいですか？',
  title = '',
}: any) => {
  const ref = useRef<any>(null)

  const handleClickOutside = (e: any) => {
    if (!ref?.current?.contains(e.target) && show) {
      onClose()
    }
  }

  useEffect(() => {
    document.addEventListener('mousedown', handleClickOutside)
    return () => {
      document.removeEventListener('mousedown', handleClickOutside)
    }
  })
  return (
    <Modal show={show} center>
      <div className={styles.wrap} ref={ref}>
        <button className={styles.btnClose} onClick={onClose}></button>
        <div className={styles.title}>{title}</div>
        <div className={styles.content}>{content}</div>
        <div className={styles.btnGroup}>
          <button className={styles.btn} onClick={onOk}>
            はい
          </button>
          <button className={styles.btn} onClick={onCancel}>
            いいえ
          </button>
        </div>
      </div>
    </Modal>
  )
}

export default ConfirmMessage
