import React, { useEffect, useRef } from 'react'
import Modal from '../../../components/common/Modal/Modal'
import Button from '../../common/Button/Button'
import styles from './error-modal.module.css'

const ErrorModal = ({ show, onClose, title, content, displayCloseBtn = false }: any) => {
  const ref: any = useRef(null)

  useEffect(() => {
    document.addEventListener('mousedown', handleClickOutside)
    document.addEventListener('keydown', handleKeyDown)
    return () => {
      document.removeEventListener('mousedown', handleClickOutside)
      document.removeEventListener('keydown', handleKeyDown)
    }
  })

  const handleClickOutside = (e: any) => {
    if (!ref?.current?.contains(e.target)) {
      onClose()
    }
  }

  const handleKeyDown = (e: any) => {
    if (e.key === 'Escape') {
      onClose()
    }
  }
  
  return (
    <Modal show={show} center index={200}>
      <div className={styles.wrap} ref={ref}>
        <button
          className={[styles.btnClose, displayCloseBtn ? styles?.enable : ''].join(' ')}
          onClick={onClose}
        ></button>
        <div className={styles.title}>{title}</div>
        <div className={styles.content} dangerouslySetInnerHTML={{ __html: content }}></div>
        <div style={{ padding: '1rem', fontSize: '1rem', lineHeight: 1, margin: '1.25rem 1rem' }}>
          <Button style={{ padding: '1rem', fontSize: '1rem', lineHeight: 1 }} onClick={onClose}>
            閉じる
          </Button>
        </div>
      </div>
    </Modal>
  )
}

export default ErrorModal
