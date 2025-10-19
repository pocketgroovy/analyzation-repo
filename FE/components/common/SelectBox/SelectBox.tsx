import React from 'react'

import styles from './SelectBox.module.css'
type SelectProps = {
  items: any[]
  value: string | undefined
  disable?: boolean
  onChange: (value: string) => void
}
const SelectBox: React.FC<SelectProps> = ({ items, value = '', onChange = () => {}, disable }) => {
  const handleChange = (event: any) => {
    onChange(event.target.value as string)
  }

  return (
    <div className={styles.wrap}>
      <select value={value} className={styles.selectList} onChange={handleChange} disabled={disable}>
        {items.map((option: any) => (
          <option value={option.value} key={option.value} className={styles.selectItem}>
            {option.label}
          </option>
        ))}
      </select>
    </div>
  )
}

export default SelectBox
