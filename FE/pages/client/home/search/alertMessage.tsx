import { Dialog } from '@mui/material'
import style from './style/alertMessage.module.css'

const AlertMessage = ({ open, onClose, type }: { open: boolean; onClose: () => void; type: string }) => {
  return (
    <>
      <Dialog
        onClose={onClose}
        open={open}
        maxWidth="xl"
        PaperProps={{
          style: {
            borderRadius: '5px',
            padding: '0',
            boxShadow: '0 2px 10px 0 rgba(0, 0, 0, 0.5); !important',
            width: '600px',
            overflow: 'auto',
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
        {type == '500' && (
          <>
            <div className={style['header']}>エラーが発生しました</div>
            <div className={style['text_error']}>
              500<br></br>
              時間をおいてもう一度操作してください。
            </div>
            <div className={style['footer']}>
              <div className={style['btn-close']} onClick={onClose}>
                はい
              </div>
            </div>
          </>
        )}
        {type == '200' && (
          <>
            <div className={style['text_error']}>お気に入りリストに登録しました</div>
            <div className={style['footer']}>
              <div className={style['btn-close']} onClick={onClose}>
                はい
              </div>
            </div>
          </>
        )}
        {type == '400' && (
          <>
            <div className={style['header']}>エラーが発生しました</div>
            <div className={style['text_error']} style={{ paddingBottom: '0px' }}>
              リクエストの内容が不正です
            </div>
            <div className={style['text_error']}>
              400<br></br>
              時間をおいてもう一度操作してください。
            </div>
            <div className={style['footer']}>
              <div className={style['btn-close']} onClick={onClose}>
                はい
              </div>
            </div>
          </>
        )}
      </Dialog>
    </>
  )
}

export default AlertMessage
