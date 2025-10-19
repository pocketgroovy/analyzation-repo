import { Dialog } from '@mui/material'
import style from './style.module.css'
import { useRouter } from 'next/router'

export interface Props {
  onClose: () => void
  profileCode: string
}

const FinishModal = (props: Props) => {
  const router = useRouter()

  const handleClode = () => {
    props.onClose
    sessionStorage.setItem('tabJobManager', '4')
    sessionStorage.setItem('profileCode', `${props.profileCode}`)
    sessionStorage.setItem('onReload', 'true')
    router.reload()
  }
  return (
    <>
      <Dialog open={true} onClose={props.onClose} style={{ maxWidth: 'auto' }}>
        <div className={style['content']}>
          <div className={style['text']}>
            修正依頼の送信が完了いたしました。
            <br />
            ありがとうございました。
          </div>
          <div className={style['footer']}>
            <div className={style['btn-submit']} onClick={handleClode}>
              閉じる
            </div>
          </div>
        </div>
      </Dialog>
    </>
  )
}

export default FinishModal
