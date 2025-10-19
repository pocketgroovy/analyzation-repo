import React from 'react'
import Button from '../../common/Button/Button'
import styles from './publish-profile.module.css'
const PublishProfile = () => {
  return (
    <div className={styles.wrap}>
      <div className={styles.heading}>プロフィールの公開方法</div>
      <div className={styles.text}>
        プロフィールの公開設定はログイン後、「プロフィール編集」から行っていただくことができます。
      </div>
      <div className={styles.imageBlock}>
        <img src="/images/promotion/withgirl/pc_profile_flow.png" alt="" className={styles.imagePC} />
        <img src="/images/promotion/withgirl/profile_flow_01.png" alt="" className={styles.imageSmall} />
        <img src="/images/promotion/withgirl/profile_flow_02.png" alt="" className={styles.imageSmall} />
      </div>
      <a href="/cast/profile/profile">
        <Button variant="linear-gradient" style={{ borderRadius: 0, padding: 16, marginBottom: 40 }}>
          プロフィールを編集する
        </Button>
      </a>
    </div>
  )
}

export default PublishProfile
