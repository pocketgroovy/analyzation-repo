import Link from 'next/link'
import React from 'react'

import styles from './top-alert.module.css'
const TopAlert = ({ noticeId,title }: { noticeId: string, title: string }) => {
  return (
    <div className={styles.wrap}>
      <Link passHref href={`/cast/notice/${noticeId}`}>
        <a className={styles.contentBlock}>{title}</a>
      </Link>
    </div>
  )
}

export default TopAlert
