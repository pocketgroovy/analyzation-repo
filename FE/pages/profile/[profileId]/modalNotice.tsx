import React, { useEffect, useState } from 'react'
import style from './style/modalNotice.module.css'
import { Dialog } from '@mui/material'

const ModalNotice = ({ onClose }: { onClose: any }) => {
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
    <Dialog
      onClose={(event, reason) => {
        if (reason && reason == 'escapeKeyDown') onClose()
      }}
      open={true}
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
          marginTop: `${windowSize > 768 ? '10px' : '12px'}`,
          marginX: `${windowSize > 768 ? 'auto' : '12px'}`,
        },
      }}
    >
      <div className={style['blacklist']}>
        <header>
          <h2>注意事項アイコン</h2>
        </header>
        <div className={style['blacklist__caption']}>
          <p className={`${style['blacklist__iconcap']} ${style['pc']}`}>
            <img src="/images/FE/cast/profile/warn_ttl.png" alt="" />
          </p>
          <p>
            １度目の注意で
            <img src="/images/FE/cast/profile/warn-icon_1.png" alt="" className={style['warn-icon']} />
            付与→２度目で
            <img src="/images/FE/cast/profile/warn-icon_2.png" alt="" className={style['warn-icon']} />
            付与
            <br />
            継続的な改善がみられた場合にはアイコンの取り消し、
            <br />
            改善がみられない場合は強制退会となります。
          </p>
        </div>
        <ul className={style['blacklist__iconlist']}>
          <li>
            <p className={style['blacklist__iconcap']}>
              <img src="/images/FE/cast/profile/warn-icon_1-1.png" alt="" className={style['warn-icon']} />
              <img src="/images/FE/cast/profile/warn-icon_1-2.png" alt="" className={style['warn-icon']} />
            </p>
            <div className={style['blacklist__text']}>
              <p>
                <strong>ドタキャン</strong>
                過去にドタキャン歴があります。起用の際はご注意ください。
              </p>
              <ul className={`${style['blacklist__conf']} ${style['pc']}`}>
                <li>・日時や場所 / 内容の最終確認</li>
                <li>・１週前 / 前日の参加意思確認</li>
              </ul>
              <p className={style['blacklist__guide']}>
                <a href="https://guide.cloudcasting.jp/attention-icon/" target="_blank" rel="noreferrer">
                  <img src="/images/FE/cast/profile/icon_more_green.png" alt="" className={style['warn-icon']} />
                  このキャストの対処法について
                </a>
              </p>
            </div>
          </li>
          <li>
            <p className={style['blacklist__iconcap']}>
              <img src="/images/FE/cast/profile/warn-icon_2-1.png" alt="" className={style['warn-icon']} />
              <img src="/images/FE/cast/profile/warn-icon_2-2.png" alt="" className={style['warn-icon']} />
            </p>
            <div className={style['blacklist__text']}>
              <p>
                <strong>遅刻注意</strong>
                過去に遅刻歴があります。起用の際はご注意ください。
              </p>
              <ul className={`${style['blacklist__conf']} ${style['pc']}`}>
                <li>・日時や場所 / 内容の最終確認</li>
                <li>・集合時間や緊急連絡先の通達</li>
              </ul>
              <p className={style['blacklist__guide']}>
                <a href="https://guide.cloudcasting.jp/attention-icon/" target="_blank" rel="noreferrer">
                  <img src="/images/FE/cast/profile/icon_more_green.png" alt="" className={style['warn-icon']} />
                  このキャストの対処法について
                </a>
              </p>
            </div>
          </li>
          <li>
            <p className={style['blacklist__iconcap']}>
              <img src="/images/FE/cast/profile/warn-icon_3-1.png" alt="" className={style['warn-icon']} />
              <img src="/images/FE/cast/profile/warn-icon_3-2.png" alt="" className={style['warn-icon']} />
            </p>
            <div className={style['blacklist__text']}>
              <p>
                <strong>撮影注意</strong>
                宣材写真が古い、または不正確な可能性があります。
              </p>
              <ul className={`${style['blacklist__conf']} ${style['pc']}`}>
                <li>・お顔や髪型わかる直近の写真の確認</li>
                <li>・全身の姿がわかる直近の写真の確認</li>
              </ul>
              <p className={style['blacklist__guide']}>
                <a href="https://guide.cloudcasting.jp/attention-icon/" target="_blank" rel="noreferrer">
                  <img src="/images/FE/cast/profile/icon_more_green.png" alt="" className={style['warn-icon']} />
                  このキャストの対処法について
                </a>
              </p>
            </div>
          </li>
          <li>
            <p className={style['blacklist__iconcap']}>
              <img src="/images/FE/cast/profile/warn-icon_4-1.png" alt="" className={style['warn-icon']} />
              <img src="/images/FE/cast/profile/warn-icon_4-2.png" alt="" className={style['warn-icon']} />
            </p>
            <div className={style['blacklist__text']}>
              <p>
                <strong>SNS注意</strong>過去に依頼内容への未対応歴があります。
              </p>
              <ul className={`${style['blacklist__conf']} ${style['pc']}`}>
                <li>・SNS上でPRいただきたい内容の明確な提示</li>
                <li>・投稿時期や回数など条件の再確認</li>
              </ul>
              <p className={style['blacklist__guide']}>
                <a href="https://guide.cloudcasting.jp/attention-icon/" target="_blank" rel="noreferrer">
                  <img src="/images/FE/cast/profile/icon_more_green.png" alt="" className={style['warn-icon']} />
                  このキャストの対処法について
                </a>
              </p>
            </div>
          </li>
        </ul>
        <footer className={style['blacklist__footer']}>
          <a className={style['blacklist__btn']} onClick={onClose}>
            閉じる
          </a>
        </footer>
      </div>
    </Dialog>
  )
}

export default ModalNotice
