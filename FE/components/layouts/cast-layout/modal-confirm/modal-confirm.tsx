import React, { useEffect, useRef } from 'react'
import Modal from '../../../../components/common/Modal/Modal'
import Button from '../../../common/Button/Button'
import styles from './modal-confirm.module.css'
const ModalConfirm = ({ show, setShow }: any) => {
  const ref: any = useRef(null)

  useEffect(() => {
    document.addEventListener('mousedown', handleClickOutside)
    return () => {
      document.removeEventListener('mousedown', handleClickOutside)
    }
  })

  const handleClickOutside = (e: any) => {
    if (!ref?.current?.contains(e.target)) {
      setShow(false)
    }
  }
  return (
    <Modal show={show} center index={200}>
      <div className={styles.wrap} ref={ref}>
        <div className={styles.title}>URLのコピー</div>
        <div className={styles.content}>URLをコピーしました。</div>
        <div style={{ padding: '1rem', fontSize: '1rem', lineHeight: 1, margin: '1.25rem 1rem' }}>
          <Button style={{ padding: '1rem', fontSize: '1rem', lineHeight: 1 }} onClick={() => setShow(false)}>
            閉じる
          </Button>
        </div>
      </div>
    </Modal>
  )
}

export default ModalConfirm
