import style from './style/loginModal.module.css'
import { Dialog } from '@mui/material'
import React from 'react'
import { TransitionProps } from '@mui/material/transitions'
import Slide from '@mui/material/Slide'

const Transition = React.forwardRef(function Transition(
  props: TransitionProps & {
    children: React.ReactElement<any, any>
  },
  ref: React.Ref<unknown>
) {
  return <Slide direction="down" ref={ref} {...props} />
})

const LoginModal = ({ open, onClose, screenWidth }: { open: boolean; onClose: () => void; screenWidth: any }) => {
  return (
    <>
      <Dialog
        TransitionComponent={Transition}
        onClose={onClose}
        open={open}
        maxWidth="xl"
        PaperProps={{
          style: {
            borderRadius: '0px',
            padding: '0',
            boxShadow: '0 2px 10px 0 rgba(0, 0, 0, 0.5); !important',
            width: screenWidth > 768 ? '70%' : '84%',
          },
        }}
        sx={{
          '& .MuiDialog-container': {
            alignItems: 'baseline',
          },
          '& .MuiBackdrop-root': {
            opacity: '0.6 !important',
          },
          '& .MuiDialog-paper': {
            boxShadow: '0 2px 10px 0 rgba(0, 0, 0, 0.5); !important',
          },
        }}
      >
        <div className={style['modal-before-login']}>
          <div className={style['btn-close']}>
            {/* <img onClick={onClose} src="/images/client/icon_close_blue_black.png" /> */}
            <div className={style['modal-close']} onClick={onClose}>
              ×
            </div>
          </div>
          <p className={style['pubprof-modal__catch']}>ログインするとできること</p>
          <p className={style['pubprof-modal__text']}>
            CLOUDCASTINGにログインすると
            <br />
            さらに詳しい情報をご確認いただけます。
          </p>
          <table className={`${style['pubprof-modal__contents']} ${style['pc']}`}>
            <tr>
              <td className={style['pubprof-modal__list']}>
                <img src="/images/FE/client/search/popup_icon_sns.png" alt="" />
              </td>
              <td className={style['pubprof-modal__list']}>
                <img src="/images/FE/client/search/popup_icon_coin.png" alt="" />
              </td>
              <td className={style['pubprof-modal__list']}>
                <img src="/images/FE/client/search/popup_icon_review.png" alt="" />
              </td>
              <td className={style['pubprof-modal__list']}>
                <img src="/images/FE/client/search/popup_icon_lock.png" alt="" />
              </td>
            </tr>
            <tr>
              <td className={style['pubprof-modal__list']}>
                フォロワー数の推移や​
                <br />
                エンゲージメント率​
              </td>
              <td className={style['pubprof-modal__list']}>
                インフルエンサーや​
                <br />
                モデルとしての参考報酬
              </td>
              <td className={style['pubprof-modal__list']}>
                参加したオファーに​
                <br />
                対するクライアント評価​
              </td>
              <td className={style['pubprof-modal__list']}>
                登録クライアントのみに​
                <br />
                公開された限定情報​
              </td>
            </tr>
          </table>
          <table className={`${style['pubprof-modal__contents']} ${style['sp']}`}>
            <tr>
              <td className={style['pubprof-modal__list']}>
                <img src="/images/FE/client/search/popup_icon_sns.png" alt="" />
              </td>
              <td className={style['pubprof-modal__list']}>
                <img src="/images/FE/client/search/popup_icon_coin.png" alt="" />
              </td>
            </tr>
            <tr>
              <td className={`${style['pubprof-modal__list']} ${style['pubprof-modal__list-text']}`}>
                フォロワー数の推移や​
                <br />
                エンゲージメント率​
              </td>
              <td className={`${style['pubprof-modal__list']} ${style['pubprof-modal__list-text']}`}>
                インフルエンサーや​
                <br />
                モデルとしての参考報酬
              </td>
            </tr>
            <tr>
              <td className={style['pubprof-modal__list']}>
                <img src="/images/FE/client/search/popup_icon_review.png" alt="" />
              </td>
              <td className={style['pubprof-modal__list']}>
                <img src="/images/FE/client/search/popup_icon_lock.png" alt="" />
              </td>
            </tr>
            <tr>
              <td className={`${style['pubprof-modal__list']} ${style['pubprof-modal__list-text']}`}>
                参加したオファーに​
                <br />
                対するクライアント評価​
              </td>
              <td className={`${style['pubprof-modal__list']} ${style['pubprof-modal__list-text']}`}>
                登録クライアントのみに​
                <br />
                公開された限定情報​
              </td>
            </tr>
          </table>
          <div className={style['pubprof-modal__signup']}>
            <a href="/client/public/register" className={style['pubprof-modal__bnr']} target="_blank">
              新規登録（無料）
            </a>
            <p className={style['text-login']}>
              既にアカウントをお持ちの方はこちら
              <a href="/client/login-form" target="_blank">
                【ログイン】
              </a>
            </p>
          </div>
        </div>
      </Dialog>
    </>
  )
}

export default LoginModal
