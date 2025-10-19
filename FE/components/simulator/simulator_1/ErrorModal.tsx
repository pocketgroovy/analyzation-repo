import { Dialog } from '@mui/material'
import style from './style.module.css'

export interface Props {
  onClose: () => void
}

const ErrorModal = (props: Props) => {
  return (
    <>
      <Dialog open={true} onClose={props.onClose} maxWidth="md">
        <div className={style['modal-content']}>
          <div className={style['btn-close']}>
            <img onClick={props.onClose} src="/images/client/icon_close_blue_black.png" />
          </div>
          <div className={style['modal-block']}>
            <div className={style['modal-title']}>※正しく検索、計算できない可能性があります</div>
            <div className={style['modal-btn']} style={{justifyContent: 'center'}}>
              <button className={style['modal-btn_back']} onClick={props.onClose}>
                戻って修正する
              </button>
            </div>
          </div>
        </div>
      </Dialog>
    </>
  )
}

export default ErrorModal
