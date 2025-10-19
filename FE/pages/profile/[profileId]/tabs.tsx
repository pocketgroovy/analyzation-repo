import React from 'react'
import styles from './style/tabs.module.css'

type TabProps = {
  active: string
  onChangeTab: (arg: any) => void
  isLogin: boolean
}

const Tab: React.FC<TabProps> = ({ active, onChangeTab, isLogin }) => {
  return (
    <>
      <div className={styles['list-tab']}>
        <div
          className={`${styles['tab-item-1']} ${styles['tab-item']} ${active == 'top' ? styles['active'] : ''}`}
          onClick={() => onChangeTab('top')}
        >
          <p className={styles['button-link-1']}>プロフィールTOP</p>
        </div>
        <div
          className={`${styles['tab-item-2']} ${styles['tab-item']} ${active == 'limited' ? styles['active'] : ''}`}
          onClick={() => onChangeTab('limited')}
        >
          {!(isLogin && active == 'limited') && <div className={styles['icon-lock']} />}
          <p className={styles['button-link-2']}>会員限定情報</p>
        </div>
      </div>
    </>
  )
}

export default Tab
