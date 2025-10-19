import React from 'react'
import Button from '../../common/Button/Button'
import styles from './edit-profile.module.css'
const EditProfile = () => {
  return (
    <div className={styles.wrap}>
      <div className={styles.heading}>プロフィール編集</div>
      <div className={styles.text}>プロフィールを公開するとすべてのオファーに参加できます</div>
      <a href="/cast/profile/profile">
        <Button variant="linear-gradient" style={{ borderRadius: 0, padding: 16, marginBottom: 40 }}>
          プロフィールを編集する
        </Button>
      </a>
    </div>
  )
}

export default EditProfile
