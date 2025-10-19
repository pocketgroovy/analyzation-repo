import style from './style/modalBenefit.module.css'
import { Dialog } from '@mui/material'
import { useState, useEffect } from 'react'
import Link from 'next/link'

const ModalBenefit = ({ showModal, handleCloseModal, alliance }: any) => {
  const [windowSize, setWindowSize] = useState(1024)

  useEffect(() => {
    function handleResize() {
      if (typeof window !== 'undefined') {
        setWindowSize(window.innerWidth)
      }
    }
    handleResize()
    window.addEventListener('resize', handleResize)
    return () => {
      window.removeEventListener('resize', handleResize)
    }
  }, [])

  return (
    <>
      <Dialog
        onClose={(event, reason) => {
          if (reason && reason == 'escapeKeyDown') handleCloseModal()
        }}
        open={showModal}
        maxWidth="xl"
        sx={{
          '& .MuiDialog-container': {
            alignItems: 'baseline',
            overflowY: 'auto',
          },
          '& .MuiBackdrop-root': {
            opacity: '0.6 !important',
          },
          '& .MuiDialog-paper': {
            maxHeight: 'unset',
            overflowY: 'hidden',
            boxShadow: '0 5px 15px 0 rgba(0, 0, 0, 0.5) !important',
            marginTop: `${windowSize > 768 ? '100px' : '12px'}`,
            marginX: `${windowSize > 768 ? 'auto' : '12px'}`,
          },
        }}
      >
        <div className={style['container']}>
          <div className={style['close']}>
            <div className={style['close-button']} onClick={handleCloseModal}></div>
          </div>
          <div className={style['main-content']}></div>
          <div>
            <div className={style['text-1']}>オファーの登録にはログインが必要です</div>
            <div className={style['text-2']}>ログインするとさまざまな機能がご利用いただけます。</div>
          </div>
          <div className={style['list-image']}>
            <div className={`${style['image-1']} ${style['image']}`}></div>
            <div className={`${style['image-2']} ${style['image']}`}></div>
            <div className={`${style['image-3']} ${style['image']}`}></div>
            <div className={`${style['image-4']} ${style['image']}`}></div>
            <div className={`${style['image-5']} ${style['image']}`}></div>
          </div>
          <div className={`${style['footer-register-link-area']} ${alliance ? style['footer-register-alliance'] : ''}`}>
            {!alliance && (
              <>
                <div className={style['footer-link-left']}>
                  <Link href={'/client/public/register'}>
                    <a className={style['button-register']}>新規登録</a>
                  </Link>
                </div>
                <div className={style['footer-link-right']}>
                  <Link href={'/client/login-form'}>
                    <a className={style['footer-link-text']}>すでにアカウントをお持ちの方はこちらからログイン</a>
                  </Link>
                  <Link href={'/cast'}>
                    <a className={style['footer-link-text']}>キャストとして登録する方はこちら</a>
                  </Link>
                </div>
              </>
            )}
            {alliance && (
              <div className={style['footer-link-left']}>
                <Link href={'/client/login-form'}>
                  <a className={style['button-register']}>ログイン</a>
                </Link>
              </div>
            )}
          </div>
        </div>
      </Dialog>
    </>
  )
}

export default ModalBenefit
