import { Dialog } from '@mui/material'
import style from './style.module.css'

export interface Props {
  onClose: () => void
  data?: any
}

const JobMessageAlertModal = (props: Props) => {
  return (
    <>
      <Dialog open={true} onClose={props.onClose} maxWidth='lg'>
        <div className={style['modal-contents']}>
          <div className={style['modal-body']}>
            <p className={style['alert-header']}>エラー</p>
            <p className={style['alert-content']}>この形式のファイルは送信できません。</p>
            <p className={style['alert-content']}>送信できるファイル形式は、10MB以下の</p>
            <p className={style['alert-content']}>jpg、gif、png、pdf、txt、doc、xls、ppt、zipです。</p>
          </div>
          <div
            className={[style['modal-footer'], style['modal-footer-file']].join(' ')}
            style={{ borderBottomRightRadius: '10px', borderBottomLeftRadius: '10px', padding: '10px 20px 10px' }}
          >
            <button className={[style['btn'], style['btn-primary'], style['btn-message-file']].join(' ')} onClick={props.onClose}>
              はい
            </button>
          </div>
        </div>
      </Dialog>
    </>
  )
}

export default JobMessageAlertModal
