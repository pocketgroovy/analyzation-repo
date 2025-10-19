import { Dialog } from '@mui/material'
import 'react-datepicker/dist/react-datepicker.css'
import nl2br from 'react-nl2br'
import { useRouter } from 'next/router'
import style from './style.module.css'

export interface Props {
  open: boolean
  onClose: () => void
  text?: string
  profileCode: string
}

const InvoiceModalSuccess = (props: Props) => {
  const router = useRouter()
  const handleSubmit = () => {
    sessionStorage.setItem('tabJobManager', '3')
    sessionStorage.setItem('profileCode', `${props.profileCode}`)
    sessionStorage.setItem('onReload', 'true')
    router.reload()
  }
  return (
    <>
      <Dialog open={props.open} onClose={props.onClose} style={{ maxWidth: 'auto' }}>
        <div className={style['text_error']}>{nl2br(props.text)}</div>
        <div className={style['footer']}>
          <a className={style['btn-close']} onClick={handleSubmit}>
            はい
          </a>
        </div>
      </Dialog>
    </>
  )
}

export default InvoiceModalSuccess
