import { useRouter } from 'next/router'
import React, { useEffect, useRef, useState } from 'react'
import Modal from '../../../common/Modal/Modal'
import styles from './popup-notification.module.css'

const PopupNotification = ({
  data,
  onClose,
  show = true,
  onToggle = () => {},
  ...props
}: {
  data: any
  show?: boolean
  onToggle?: Function
  onClose: any
}) => {
  const [checked, setChecked] = useState(false)
  const ref: any = useRef(null)
  const router = useRouter()
  const [windowSize, setWindowSize] = useState(1024)

  const handleClickOutside = (e: any) => {
    if (!ref?.current?.contains(e.target) && show) {
      onClose(checked)
    }
  }

  const handleClickCheckButton = () => {
    setChecked(!checked)
  }

  const handleClickLinkButton = () => {
    router.push(data?.url)
    onClose(checked)
  }
  useEffect(() => {
    const handleSize = () => {
      setWindowSize(window.innerWidth)
    }
    handleSize()
    window.addEventListener('resize', handleSize)
    return () => {
      window.removeEventListener('resize', handleSize)
    }
  }, [])

  useEffect(() => {
    document.addEventListener('mousedown', handleClickOutside)
    return () => {
      document.removeEventListener('mousedown', handleClickOutside)
    }
  })

  return (
    <Modal show={show} {...props} maxWidth={windowSize > 768 ? '460px' : '92%'}>
      <div className={styles.container} ref={ref}>
        <div className={styles.wrapper}>
          <div className={styles.header}>
            <div className={styles.closeIcon} onClick={() => onClose(checked)}></div>
          </div>
          <div className={styles.blockContent}>
            <h3 className={styles.title}>{data?.title}</h3>
            <div className={styles.mainContent}>
              {data?.leadSentence && <p className={styles.notice}>{data.leadSentence}</p>}
              {data?.image && (
                <div className={styles.banner}>
                  <img src={`${data.image}`} className={styles.imgBanner}></img>
                </div>
              )}
            </div>

            <div className={styles.checkBox}>
              <div
                className={styles.checkBoxIcon}
                style={{
                  backgroundImage: `url(${checked ? '/images/FE/cast/check-on.png' : '/images/FE/cast/check-off.png'})`,
                }}
                onClick={() => handleClickCheckButton()}
              />
              <div className={styles.checkBoxLabel} onClick={() => handleClickCheckButton()}>
                次回から表示しない
              </div>
            </div>
            <div className={styles.buttonLink} onClick={() => handleClickLinkButton()}>
              <div className={styles.buttonText}>{data?.linkName}</div>
            </div>
          </div>
        </div>
      </div>
    </Modal>
  )
}

export default PopupNotification
