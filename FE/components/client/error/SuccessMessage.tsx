import { Dialog } from '@mui/material'
import 'react-datepicker/dist/react-datepicker.css'
import nl2br from 'react-nl2br'
import style from './style.module.css'

export interface Props {
  onSuccess?: () => void
  onClose: () => void
  text?: string
}

const SuccessMessage = (props: Props) => {
  return (
    <>
      <Dialog open={true} onClose={props.onClose} style={{ maxWidth: 'auto' }}>
        <div className={style['text_error']}>{nl2br(props.text)}</div>
        <div className={style['footer']}>
          <a
            className={style['btn-close']}
            onClick={() => {
              props.onClose()
            }}
          >
            はい
          </a>
        </div>
      </Dialog>
    </>
  )
}

export default SuccessMessage
