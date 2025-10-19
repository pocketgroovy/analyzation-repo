import React from 'react'

import styles from './CheckBox.module.css'

type CheckBoxProps = {
  checked: boolean
  label: string
  onToggle: any
}
const CheckBox: React.FC<CheckBoxProps> = ({ checked, label, onToggle }) => {
  return (
    <div
      className={styles.wrapper}
      onClick={onToggle}
      style={{
        backgroundImage: `url(${
          !checked ? '/images/model/icon_searchlist.png' : '/images/model/icon_searchlist2.png'
        })`,
      }}
    >
      {label}
    </div>
  )
}

export default CheckBox
