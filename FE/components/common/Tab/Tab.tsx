import React from 'react'

import styles from './Tab.module.css'

type TabItem = {
  label: string
}
type TabProps = {
  active: string | number
  items: TabItem[]
  onClickTab: (arg: any) => void
}

const Tab: React.FC<TabProps> = ({ active, items, onClickTab = () => {} }) => {
  return (
    <div className={styles.wrap}>
      <ul className={styles.tabList}>
        {items?.map((item: any, index: number) => (
          <li
            key={index}
            className={[styles.tabItem, active === index + 1 ? styles.active : ''].join(' ')}
            onClick={() => onClickTab(index + 1)}
          >
            <div className={styles.tabButton}>{item.label}</div>
          </li>
        ))}
      </ul>
    </div>
  )
}

export default Tab
