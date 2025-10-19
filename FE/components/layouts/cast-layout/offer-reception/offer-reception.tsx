import Link from 'next/link'
import React, { useEffect, useRef, useState } from 'react'
import Button from '../../../common/Button/Button'

import Modal from '../../../common/Modal/Modal'
import styles from './offer-reception.module.css'
const OfferReception = ({
  setModalConfirm,
  modalConfirm,
  show,
  profileCode,
  setShow,
}: {
  setModalConfirm: any
  setShow: any
  show: boolean
  profileCode: string
  modalConfirm: boolean
}) => {
  const [value, setValue] = useState('')
  const ref: any = useRef(null)
  useEffect(() => {
    if (window) {
      setValue(`${window.origin}/invitation/${profileCode}`)
    }
  }, [profileCode])

  useEffect(() => {
    document.addEventListener('mousedown', handleClickOutside)
    return () => {
      document.removeEventListener('mousedown', handleClickOutside)
    }
  })

  const handleClickOutside = (e: any) => {
    if (!ref?.current?.contains(e.target) && !modalConfirm) {
      setShow(false)
    }
  }
  return (
    <Modal show={show} maxWidth="100%" index={120}>
      <div className={styles.wrapper} ref={ref}>
        <div className={styles.buttonWrap}>
          <button className={styles.buttonClose} onClick={() => setShow(false)}></button>
        </div>
        <div className={styles.title}>オファー受付URL</div>
        <div className={styles.text}>
          SNSにURLを設定し
          <br />
          お仕事を受け付けましょう！
        </div>
        <div className={styles.modalUrl}>
          <div className={styles.inputWrap}>
            <input className={styles.inputUrl} value={value} onChange={(e: any) => setValue(e.target.value)} />
            <Button
              onClick={() => {
                navigator.clipboard.writeText(value)
                setModalConfirm(true)
              }}
              variant="linear-gradient"
              style={{ borderRadius: '0 2px 2px 0', height: '40px', padding: '0.75rem 0', width: '31%' }}
            >
              <span className={styles.copyBtn}>コピー</span>
            </Button>
          </div>
          <a
            target="_blank"
            href={`/invitation/${profileCode}`}
            style={{ display: 'block', fontSize: '14px', lineHeight: '20px', width: '100%' }}
            rel="noreferrer"
          >
            <Button variant="outline-orange">
              <span className={styles.buttonUrl}>オファー受付ページを開く</span>
            </Button>
          </a>
        </div>
        <div className={styles.wrapInfo}>
          <p className={styles.infoContent}>
            報酬に加えて紹介料プラス１万円！
            <br />
            新規クライアント紹介キャンペーン実施中！
          </p>
          <a target="_blank" href="/cast/campaign" style={{ display: 'block', width: '100%', cursor: 'pointer' }}>
            <Button style={{ paddingTop: 16, paddingBottom: 16, fontSize: 16, lineHeight: 1 }}>
              <span className={styles.buttonContent}>キャンペーン内容を詳しく見る</span>
            </Button>
          </a>
        </div>
        <div className={styles.moreInfo}>
          <div className={styles.border}></div>
          <div className={styles.infoTitle}>プロフィールを共有しましょう！</div>
          <div className={styles.socialBox}>
            <div className={styles.socialItem}>
              <Link href={`https://twitter.com/share?url=https://cloudcasting.jp/profile/${profileCode}`} passHref>
                <a
                  target="_blank"
                  className={styles.socialLink}
                  style={{ background: 'url(/images/model/share_twitter_2x.png) no-repeat left/24px 24px' }}
                >
                  Twitterでシェア
                </a>
              </Link>
            </div>
            <div className={styles.socialItem}>
              <Link
                href={`https://www.facebook.com/sharer/sharer.php?u=https://cloudcasting.jp/profile/${profileCode}`}
                passHref
              >
                <a
                  target="_blank"
                  className={styles.socialLink}
                  style={{ background: 'url(/images/model/share_facebook_2x.png) no-repeat left/24px 24px' }}
                >
                  Facebookでシェア
                </a>
              </Link>
            </div>
            <div className={styles.socialItem}>
              <Link
                href={`http://line.me/R/msg/text/?%20%2d%20CLOUDCASTING%0d%0ahttps://cloudcasting.jp/profile/${profileCode}`}
                passHref
              >
                <a
                  target="_blank"
                  className={styles.socialLink}
                  style={{ background: 'url(/images/model/share_line_2x.png) no-repeat left/24px 24px' }}
                >
                  Lineでシェア
                </a>
              </Link>
            </div>
          </div>
        </div>
      </div>
    </Modal>
  )
}

export default OfferReception
