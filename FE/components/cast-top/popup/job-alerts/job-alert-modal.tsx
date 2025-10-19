import { useRouter } from 'next/router'
import React, { useEffect, useRef } from 'react'
import { formatDate } from '../../../../utils/formats'
import Modal from '../../../common/Modal/Modal'
import { prefectureValue } from '../../../../utils/constants'

import styles from './job-alerts-modal.module.css'

const JobAlertsModal = ({
  show,
  job,
  onClose,
  offerTypeValue,

}: {
  onClose: any
  show: boolean
  job: any
  offerTypeValue : Array<any>
}) => {
  const router = useRouter()
  const ref: any = useRef(null)
  const getWorkPrefectures = (e: string) => {
    if(typeof e ==='string'){
      var prefectureList = e.split(',');
      var prefectures = "";
      var count = 0;
      for (var i = 0; i < prefectureList.length; i++) {
        if (Number(prefectureList[i]) == 1) {
          if (count == 0) {
            prefectures = prefectures + prefectureValue[i + 1];
          } else {
            prefectures = prefectures + "、" + prefectureValue[i + 1];
          }
          count += 1;
        }
      }
      if (count == 47) {
        return "全国";
      } else {
        return prefectures;
      }
    }
  }

  const handleClickOutside = (e: any) => {
    if (!ref?.current?.contains(e.target) && show) {
      onClose()
    }
  }

  const offerDeatil = () => {
    if (job?.jobType == 0) {
      router.push(`/cast/history/job/${job?.jobToken}`);
    } else if (job?.jobType == 1) {
      router.push(`/cast/history/offer/${job?.offerToken}`);
    }
  }

  const message = () => {
    if (job?.jobType == 0) {
      router.push(`/cast/message/job/${job?.subscriberId}`)
    } else {
      router.push(`/cast/message/offer/${job?.offerId}`)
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
      <div className={styles.dateAlert} ref={ref}>
        <div className={styles.dateAlertTop}>
          <p className={styles.dateAlertTopTitle}>お仕事の日が近づいています！</p>
          <p className={styles.dateAlertTopText}>内容の再確認・スケジュール確認<br />体調管理などの準備をしてください</p>
          <p className={styles.dateAlertTopBtn}>
            <a onClick={message} style={{cursor:'pointer'}}>お仕事についてメッセージを送る</a>
          </p>
        </div>
        <div className={styles.dateAlertIndex}>
          <a onClick={offerDeatil} style={{cursor:'pointer'}}>
            <div className={[styles.dateAlertIndexImg, styles.usrimgS].join(' ')} style={{ backgroundImage: `url('/uploaded/job/${job?.jobToken}/${job?.mainImg}?d=100')` }}></div>
            <p className={styles.dateAlertIndexText}>{job?.jobName}</p>
          </a>
        </div>
        <div className={styles.dateAlertMiddleBox2}>
          <div className={styles.dateAlertMiddleBox2Top}>
            <p className={[styles.dateAlertMiddleBox2List, styles.sns].join(' ')}>{offerTypeValue[job?.offerType - 1]?.tagName}</p>
            <p className={[styles.dateAlertMiddleBox2List, styles.place].join(' ')}>{getWorkPrefectures(job?.workPrefectureId)}</p>
          </div>
          <div className={styles.dateAlertMiddleBox2Bottom}>
            <p className={[styles.dateAlertMiddleBox2List , styles.date].join(' ')}>稼働開始日</p>
            <p className={[styles.dateAlertMiddleBox2Date , styles.red].join(' ')}>{formatDate(job?.workStartDatetime)}</p>
          </div>
        </div>
        <div className={styles.btnGroup}>
          <div className={styles.button} onClick={onClose}>
            あとで見る
          </div>
          <div className={styles.button} onClick={offerDeatil}>
            確認する
          </div>
        </div>
      </div>
    </Modal>
  )
}

export default JobAlertsModal
