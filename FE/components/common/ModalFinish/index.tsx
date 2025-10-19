import { Dialog } from '@mui/material'
import style from './style.module.css'

export interface Props {
  onClose: () => void
  text: string
  onClick: () => void
}

const ModalFinish = (props: Props) => {
  return (
    <>
      <Dialog open={true} onClose={props.onClose} maxWidth="md">
        <div className={style['container']}>
          <div className={style['icon-close']} onClick={props.onClick}>
            <img src="/images/client/icon_close_blue_black.png" />
          </div>
          <div className={style['text']}>{props.text}</div>
          <div className={style['btn']}>
            <div className={style['btn-close']} onClick={props.onClick}>閉じる</div>
          </div>
        </div>
      </Dialog>
    </>
  )
}

export default ModalFinish
