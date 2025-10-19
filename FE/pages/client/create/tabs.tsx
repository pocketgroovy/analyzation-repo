import React from 'react'
import styles from './Tab.module.css'

type TabItem = {
  label: string,
  subLabel: string
}
type TabProps = {
  active: number
  items: TabItem[]
  onClickTab: (arg: any) => void
}

const Tab: React.FC<TabProps> = ({ active, items, onClickTab }) => {
  return (
    <>
      <ul className={styles.tabList}>
        {items?.map((item: TabItem, index: number) => (
          <li
            key={index}
            className={[styles.tabItem, active === index + 1 ? styles.active : ''].join(' ')}
            onClick={() => onClickTab(index + 1)}
          >
            <div className={styles.tabButton}>
              <div className={styles.tabButtonText}>
                <span className={styles.subLabel}>{item.subLabel}</span>
                <span className={styles.label}>{item.label}</span>
              </div>
            </div>
          </li>
        ))}
      </ul>
    </>
  )
}

export default Tab
