import { useEffect, useState } from 'react'
import style from './RecommendModal.module.css'
import { Dialog } from '@mui/material'

export interface Props {
  handleConfirm: () => void
  onClose: () => void
}

const ConfirmModal = (props: Props) => {
  const [windowSize, setWindowSize] = useState(1024)
  useEffect(() => {
    const handleSize = () => {
      setWindowSize(window.innerWidth)
    }
    handleSize()
    window.addEventListener('resize', handleSize)
    return () => {
      window.removeEventListener('resize', handleSize)
    }
  }, [])
  return (
    <>
      <Dialog
        open={true}
        onClose={props.onClose}
        maxWidth="xl"
        sx={{
          '& .MuiDialog-paper': {
            margin: `${windowSize > 768 ? 'auto !important' : '12px auto 0px !important'}`,
          },
        }}
        PaperProps={{
          style: {
            borderRadius: '5px',
            padding: '0',
            boxShadow: '0 5px 15px 0 rgba(0, 0, 0, 0.5) !important',
            width: `${windowSize > 768 ? '500px' : '95vw'}`,
          },
        }}
      >
        <div className={style['block']}>
          <div className={style['confirm-header']}>提案の見送りを送信</div>
          <div className={style['body']}>
            <div className={style['confirm-title']}> 提案の見送りを送信します。よろしいですか？</div>
          </div>

          <div className={style['confirm-footer']}>
            <div className={style['button-1']} onClick={props.onClose}>
              いいえ
            </div>
            <div className={style['button-2']} onClick={props.handleConfirm}>
              はい
            </div>
          </div>
        </div>
      </Dialog>
    </>
  )
}

export default ConfirmModal
