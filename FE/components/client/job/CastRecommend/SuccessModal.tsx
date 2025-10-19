import style from './RecommendModal.module.css'
import { Dialog } from '@mui/material'
import { useEffect, useState } from 'react'

export interface Props {
  onClose: () => void
}

const SuccessModal = (props: Props) => {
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
          <div className={style['body']}>
            <div className={style['success-text']}> 提案の見送りが送信されました</div>
          </div>
          <div className={style['confirm-footer']}>
            <div className={style['button-2']} onClick={props.onClose}>
              はい
            </div>
          </div>
        </div>
      </Dialog>
    </>
  )
}

export default SuccessModal
