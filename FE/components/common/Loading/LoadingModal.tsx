import React, { useEffect, useState } from 'react'
import { createPortal } from 'react-dom'

import styles from './Loading.module.css'
const LoadingModal = ({ show = true }) => {
  const [element, setElement] = useState<any>(null)

  useEffect(() => {
    if (document) {
      setElement(document.body)
    }
  }, [])

  if (!element || !show) {
    return null
  }

  return createPortal(
    <div className={styles.wrap}>
      <div className={styles.messageContainer}>
        <div className={styles.message}>Loading...</div>
      </div>
    </div>,
    element
  )
}

export default LoadingModal
