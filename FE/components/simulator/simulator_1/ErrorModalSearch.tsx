import { Dialog } from '@mui/material'
import style from './style.module.css'

export interface Props {
  onClose: () => void
  onSubmit: () => void
}

const ErrorModalSearch = (props: Props) => {
  return (
    <>
      <Dialog open={true} onClose={props.onClose} maxWidth="md">
        <div className={style['modal-content']}>
          <div className={style['btn-close']}>
            <img onClick={props.onClose} src="/images/client/icon_close_blue_black.png" />
          </div>
          <div className={style['modal-block']}>
            <div className={style['modal-title']}>入力された名前が固有名詞として判定できない可能性があります。</div>
            <div className={style['modal-text']}>
              正しいシミュレーションができない可能性があります。
              <br />
              このまま入力を続けますか？
            </div>
            <div className={style['modal-btn']}>
              <button className={style['modal-btn_next']} onClick={props.onSubmit}>このまま続ける</button>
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

export default ErrorModalSearch
