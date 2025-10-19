import React, { useEffect, useState } from 'react'
import { createPortal } from 'react-dom'

import styles from './Loading.module.css'
const Loading = ({ show = true }) => {
  const [element, setElement] = useState<any>(null)

  useEffect(() => {
    if (document) {
      setElement(document.body)
    }
  }, [])
  // useEffect(() => {
  //   if (show) {
  //     document.body.style.overflowY = 'hidden'
  //   } else {
  //     document.body.style.overflowY = 'auto'
  //   }
  // }, [show])

  if (!element || !show) {
    return null
  }

  return createPortal(
    <div className={styles.wrap}>
      <div className={styles.messageContainer}>
        <div className={styles.message}>
          <img src='/images/client/Loading.gif' />
        </div>
      </div>
    </div>,
    element
  )
}

export default Loading
