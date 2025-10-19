import { useRouter } from 'next/router'
import React, { useEffect, useRef, useState } from 'react'
import CheckBox from '../../../common/CheckBox/CheckBox'
import Modal from '../../../common/Modal/Modal'
import styles from './new-feature.module.css'
const NewFeature = ({
  onClose,
  show = true,
  onToggle = () => {},
  ...props
}: {
  show?: boolean
  onToggle?: Function
  onClose: any
}) => {
  const [checked, setChecked] = useState(false)
  const ref: any = useRef(null)
  const router = useRouter()

  const onOk = () => {
    router.push(`/cast/profile/profile#setting-sns`)
  }
  useEffect(() => {
    if (checked && window.localStorage !== undefined) {
      localStorage.setItem('new', 'off')
    }
  }, [checked])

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
            <h3 className={styles.title}>新機能追加</h3>
            <p className={styles.notice}>【Youtube】と【TikTok】がプロフィールに表示されるようになりました！</p>
            <img className={styles.banner} src="/images/model/sns/popimg-sns.png" alt="image feature" />
            <CheckBox checked={checked} onToggle={() => setChecked(!checked)} label="次回から表示しない" />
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

export default NewFeature
