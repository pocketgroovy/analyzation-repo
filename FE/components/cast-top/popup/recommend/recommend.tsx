import { useRouter } from 'next/router'
import React, { useCallback, useEffect, useRef } from 'react'
import { formatDate } from '../../../../utils/formats'

import Modal from '../../../common/Modal/Modal'
import styles from './recommend.module.css'

const Recommend = ({ show, data, onClose }: { onClose: any; show: boolean; data: any }) => {
  const router = useRouter()
  const ref: any = useRef(null)

  const onOk = () => {
    if (window.localStorage !== undefined) {
      localStorage.setItem(`${data?.jobToken}`, 'off')
    }
    router.push(`/cast/job/${data?.jobToken}`)
  }
  const onClickClose = useCallback(() => {
    onClose()
  }, [data])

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
    <Modal show={show} maxWidth={340}>
      <div className={styles.wrapper} ref={ref}>
        <div className={styles.top}>
          <div className={styles.title}>
            あなたへの特別なオファーが
            <br /> 公開されました。
          </div>
          <div className={styles.notice}>
            内容の確認・スケジュールの確認
            <br />
            体調管理などの準備をしてください。
          </div>
        </div>
        <a href={`/cast/job/${data?.jobToken}`} className={styles.info}>
          <div
            className={styles.image}
            style={{ backgroundImage: `url(/uploaded/job/${data?.jobToken}/${data?.mainImg}?d=100)` }}
          ></div>
          <div className={styles.content}>{data?.jobName}</div>
        </a>
        <div className={styles.more}>
          <div className={styles.line1}>
            <div className={styles.task}>モデル出演</div>
            <div className={styles.area}>全国</div>
          </div>
          <div className={styles.line2}>
            <div className={styles.deadline}>稼働開始日</div>
            <div className={styles.dateTime}>{formatDate(data?.workStartDatetime)}</div>
          </div>
        </div>
        <div className={styles.btnGroup}>
          <div
            className={[styles.btn, styles.cancel].join(' ')}
            onClick={() => {
              onClickClose()
            }}
          >
            あとで見る
          </div>
          <div className={[styles.btn, styles.ok].join(' ')} onClick={onOk}>
            確認する
          </div>
        </div>
      </div>
    </Modal>
  )
}

export default Recommend
