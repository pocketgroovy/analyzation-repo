import React from 'react'

import styles from './no-data.module.css'
const NoData = () => {
  return (
    <div className={styles.wrap}>
      <img className={styles.image} src="/images/model/icon_message_big.png" alt="" />
      <div className={styles.message}>メッセージはまだありません</div>
    </div>
  )
}

export default NoData
