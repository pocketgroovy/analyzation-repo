import React from 'react'
import { formatDate } from '../../../utils/formats'
import styles from './news.module.css'
const News = ({ notices }: any) => {
  return (
    <div className={styles.wrap}>
      <div className={styles.heading}>お知らせ</div>
      <div className={styles.notices}>
        {notices?.map((notice: any, index: number) => (
          <a key={notice?.id} className={styles.noticeItem} href={`/cast/notice/${notice?.id}`}>
            <div className={styles.time}>{formatDate(notice?.startDisplayDatetime, 'YYYY.M.D')}</div>
            <div className={styles.title}>{notice?.title}</div>
          </a>
        ))}
      </div>
    </div>
  )
}

export default News
