import { Dialog } from '@mui/material'
import style from '../style.module.css'

export interface Props {
  onClose: () => void
  onConfirm: () => void
}

const ConfirmModal = (props: Props) => {
  return (
    <>
      <Dialog open={true} onClose={props.onClose} maxWidth="lg">
        <div className={style['block-confirm']}>
          <button id="close" style={{ display: 'none' }}></button>
          <div className={style['modal-header']} style={{ fontSize: '16px', padding: '24px' }}>
            メッセージ送信
          </div>
          <div style={{ padding: '20px' }}>
            <p style={{ marginTop: '5px', fontSize: '12px' }}>メッセージを送信します。よろしいですか？</p>
          </div>
          <div style={{padding: 0}} className={style['modal-footer']}>
            <div className={style['increase-btn']}>
              <a
                onClick={props.onConfirm}
                className={style['increase-btn__approve']}
                style={{
                  padding: '10px 20px',
                  borderRadius: '4px',
                  fontSize: '14px',
                  color: '#fff',
                  backgroundColor: '#56b8b8',
                  cursor: 'pointer'
                }}
              >
                はい
              </a>
              <a
                className={style['increase-btn__cancel']}
                style={{ padding: '10px 20px', borderRadius: '4px', fontSize: '14px', marginLeft: '5px' }}
                onClick={props.onClose}
              >
                いいえ
              </a>
            </div>
          </div>
        </div>
      </Dialog>
    </>
  )
}

export default ConfirmModal
