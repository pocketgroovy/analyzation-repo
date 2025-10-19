import { useRouter } from 'next/router'
import React, { useEffect, useRef } from 'react'
import { formatDate } from '../../../../utils/formats'
import Button from '../../../common/Button/Button'
import Modal from '../../../common/Modal/Modal'

import styles from './modal-offers.module.css'

const ModalOffers = ({
  show,
  userName,
  offer,
  onClose,
}: {
  onClose: any
  show: boolean
  userName: string
  offer: any
}) => {
  const router = useRouter()
  const ref: any = useRef(null)
  const handleClick = () => {
    router.push(`/cast/offer/${offer?.offerToken}`)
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
    <Modal show={show} center>
      <div className={styles.wrapper} ref={ref}>
        <div className={styles.closeBtn} onClick={onClose}></div>
        <div className={styles.heading}>指名オファーが届きました</div>
        <div className={styles.notice}>
          {userName}さんに指名オファーが届きました。
          <br />
          内容を確認の上、参加可否にかかわらず
          <br />
          必ず回答してください。
        </div>
        <div className={styles.listOffers}>
          {offer && (
            <a href={`/cast/offer/${offer?.offerToken}`} className={styles.offerItemWrap}>
              <div className={styles.offerItemInfo}>
                <div
                  className={styles.offerImage}
                  style={{
                    backgroundImage: `url(/uploaded/job/${offer?.jobToken}/${offer?.mainImg}?d=200)`,
                  }}
                ></div>
                <div className={styles.offerContent}>{offer?.jobName}</div>
              </div>
              <div className={styles.offerMore}>
                <div style={{ display: 'flex' }}>
                  <span className={styles.offerModel}>モデル出演</span>
                  <span className={styles.offerCountry}>全国</span>
                </div>
                <span className={styles.offerDeadline}>
                  応募締め切り
                  <span className={styles.offerDateTime}>{formatDate(offer?.recruitmentEndDatetime)}</span>
                </span>
              </div>
            </a>
          )}
        </div>
        <div className={styles.wrapButton}>
          <Button
            onClick={handleClick}
            variant="rounded-yellow"
            style={{ padding: '1rem', fontSize: '1rem', lineHeight: 1 }}
          >
            確認する
          </Button>
        </div>
      </div>
    </Modal>
  )
}

export default ModalOffers
