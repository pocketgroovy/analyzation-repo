import React from 'react'
import useMessageDetail from '../../../hooks/useMesageDetail'
import { offerStatusForCast, subscriberStatusForCast } from '../../../utils/constants'
import { formatDate } from '../../../utils/formats'

import styles from './head-message.module.css'

const HeadMessage = () => {
  const { messageDetailData } = useMessageDetail()

  const calcLabel = () => {
    let label: any = { text: '', class: '' }
    let status: number
    if (messageDetailData?.detailJob?.jobType == 0) {
      status = messageDetailData?.detailJob?.messages?.obj?.subscriberStatus
      if (
        status == 2 &&
        messageDetailData?.detailJob?.messages?.obj?.settlementStatus == 0
      ) {
        status = 6
      } else if (status == 2) {
        label.class = styles.green
      } else if (status == 4) {
        label.class = styles.gray
      } else if (status == 5) {
        label.class = styles.cancel
      }
      label.text = subscriberStatusForCast[status]
      return label
    } else {
      status = messageDetailData?.detailJob?.messages?.obj?.subscriberStatus
      if (status == 6 || status == 8 || status == 9 || status == 10) {
        label.class = styles.orange
      } else if (status == 2 || status == 3 || status == 4) {
        label.class = styles.gray
      } else if (status == 11) {
        label.class = styles.cancel
      }
      if (
        status === 6 &&
        formatDate(messageDetailData?.detailJob?.messages?.obj?.job?.recruitmentEndDatetime) < formatDate(new Date())
      ) {
        label.text = '回答期限切れ'
      }
      label.text = offerStatusForCast[status]
      return label
    }
  }
  return (
    <div className={styles.wrap}>
      <div
        className={[
          styles.headerBlock,
          messageDetailData?.detailJob?.jobType === 0 ? styles.recruitment : styles.nominate,
        ]?.join(' ')}
      >
        <a href="/cast/message" className={styles.backBtn}></a>
        <span className={[styles.statusLabel, calcLabel()?.class].join(' ')}>{calcLabel()?.text}</span>
        <span className={[styles.statusLabel, styles.headLabel].join(' ')}>
          {messageDetailData?.detailJob?.jobType == 0 ? '募集' : '指名'}
        </span>
        <a href={messageDetailData?.detailJob?.jobDetailLink?.obj} className={styles.headerTitle}>
          {messageDetailData?.detailJob?.jobName?.obj}
        </a>
      </div>
    </div>
  )
}

export default HeadMessage
