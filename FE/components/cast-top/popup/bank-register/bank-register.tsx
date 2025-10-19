import { useRouter } from 'next/router'
import React, { useEffect, useRef, useState } from 'react'

import Modal from '../../../common/Modal/Modal'
import styles from './bank-register.module.css'

const BankRegister = ({
  onClose,
  show = true,
  onToggle = () => { },
  title = '振込口座・再登録のお願い',
  content = 'インボイス制度の開始に伴い振込口座の再登録をお願いします。',
  link = 'インボイス制度開始に伴うクラウドキャスティングの対応について',
  ...props
}: {
  show?: boolean
  onToggle?: Function
  onClose: any,
  title?: string,
  content?: string,
  link?: string
}) => {
  const ref: any = useRef(null)
  const router = useRouter()

  const onOk = () => {
    router.push(`/cast/bank-invoice`)
  }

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
    <Modal show={show} {...props}>
      <div className={styles.container} ref={ref}>
        <div className={styles.wrapper}>
          <div className={styles.blockContent}>
            <h3 className={styles.title}>{title}</h3>
            <p className={styles.notice}>{content}</p>
            <div onClick={() => {
              window.open('https://cast-guide.cloudcasting.jp/invoice/', '_blank');
            }}>
              <img className={styles.banner} src='/images/FE/client/popimg-bank-register.png' alt="image feature" />
            </div>
            <div className={styles.link}>
              <a href='https://cast-guide.cloudcasting.jp/invoice/' rel="noreferrer" target="_blank">{link}</a>
            </div>
          </div>
        </div>
        <div className={styles.btnGroup}>
          <div className={styles.button} onClick={onClose}>
            閉じる
          </div>
          <div className={styles.button} onClick={onOk}>
            今すぐ設定する
          </div>
        </div>
      </div>
    </Modal>
  )
}

export default BankRegister
