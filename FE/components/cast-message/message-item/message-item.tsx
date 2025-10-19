import React, { useEffect, useState } from 'react'
import { cancelStatus, offerStatusForCast, subscriberStatusForCast } from '../../../utils/constants'
import { formatDate } from '../../../utils/formats'

import styles from './message-item.module.css'

const MessageItem = ({ message }: any) => {
  const [labelOffer, setLabelOffer] = useState<any>({ text: '', class: '' })
  const calcLabel = () => {
    let label: any = { text: '', class: '' }
    let status: number
    if (message.castMessageCancel !== null) {
      label.text = cancelStatus[message.castMessageCancel.cancelType]
      return label
    } else if (message?.jobType === 0) {
      status = message?.subscriberStatus
      console.log('status', message?.subscriberStatus)

      if (message?.subscriberStatus === 2 && message?.settlementStatus === 0) {
        status = 6
      } else if (message?.subscriberStatus === 2) {
        label.class = styles.green
      } else if (message.subscriberStatus == 4) {
        label.class = styles.gray
      }
      label.text = subscriberStatusForCast[status]

      return label
    } else {
      status = message?.status
      if (message?.status == 6 || message?.status == 8 || message?.status == 9 || message?.status == 10) {
        label.class = styles.orange
      } else if (message?.status == 2 || message?.status == 3 || message?.status == 4) {
        label.class = styles.gray
      }

      if (message?.status === 6 && formatDate(message?.recruitmentEndDatetime) < formatDate(new Date())) {
        label.text = '回答期限切れ'
      }

      label.text = offerStatusForCast[status]
      return label
    }
  }

  const displayText = (text: string) => {
    if (text != null) {
      if (text.length > 30) {
        return text.substring(0, 30) + '...'
      } else {
        return text
      }
    } else {
      return '＊添付ファイル'
    }
  }
  const displayJobName = (text: string) => {
    if (text.length > 30) {
      return text.substring(0, 30) + '...'
    } else {
      return text
    }
  }

  useEffect(() => {
    const label = calcLabel()
    setLabelOffer(label)
  }, [message])

  return (
    <div
      className={[
        styles.wrap,
        message?.jobType === 0 ? styles.recruitment : styles.nominate,
        ,
        message?.modelHasUnreadMessages ? styles.unread : '',
      ].join(' ')}
    >
      <a
        href={
          message?.jobType === 0
            ? `/cast/job/${message?.jobToken}?isShow=true`
            : `/cast/offer/${message?.offerToken}?isShow=true`
        }
        className={styles.heading}
      >
        <span className={styles.label}>{message?.jobType === 0 ? '募集' : '指名'}</span>
        <div className={styles.jobName}>{displayJobName(message?.jobName)}</div>
      </a>
      <a
        href={
          message?.jobType === 0 ? `/cast/message/job/${message?.subscriberId}` : `/cast/message/offer/${message?.id}`
        }
        className={styles.contentContainer}
      >
        <div
          className={styles.messageImage}
          style={{ backgroundImage: `url(/uploaded/job/${message?.jobToken}/${message?.mainImg})` }}
        ></div>
        <div className={styles.textContainer}>
          <div className={styles.textBlock}>
            <div className={styles.messageItemHead}>
              <span className={[styles.messageItemLabel, labelOffer?.class].join(' ')}>{labelOffer?.text}</span>
              <div className={styles.messageItemDate}>
                <span className={styles.dot}></span>
                <span className={styles.dateItemText}>{formatDate(message?.sortDate, 'YYYY/M/D')}</span>
              </div>
            </div>
            <div
              className={styles.messageText}
              dangerouslySetInnerHTML={{ __html: displayText(message?.lastMessage?.replace('\n', ' ')) }}
            ></div>
          </div>
        </div>
      </a>
      <div className={styles.detail}>
        <a
          href={
            message?.jobType === 0 ? `/cast/message/job/${message?.subscriberId}` : `/cast/message/offer/${message?.id}`
          }
          className={styles.detailBtn}
        >
          メッセージを見る
        </a>
      </div>
    </div>
  )
}

export default MessageItem
