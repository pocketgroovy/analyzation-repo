import { Dialog } from '@mui/material'
import style from './style.module.css'
import CloseIcon from '@mui/icons-material/Close';
export interface Props {
  onClose: () => void
}

const JobPromptPaymentModal = (props: Props) => {
  return (
    <>
      <Dialog open={true} onClose={props.onClose}>
        <div className={style['messages-status-change']}>
          <div className={style['modal-title-area']}>
            <h2 className={[style['modal_title'], style['messages-status-change__h']].join(' ')}>
              <i className={[style['fa'], style['fa-exclamation-triangle'], style['fa-lg']].join(' ')} aria-hidden="true"></i>
              &nbsp;&nbsp;決済を完了させてください
            </h2>
            <i className={[style['fa'], style['fa-times'], style['fa-lg']].join(' ')} aria-hidden="true" onClick={props.onClose}><CloseIcon /></i>
          </div>
          <div className={style['messages-status-change__box']}>
            <p className={style['messages-status-change__text']}>
              <span className={style['first-message']}>起用キャストがオファーを承諾しステータスが変更されました。</span>
              <br />
              <br />
              オファー管理から【決済へ進む】ボタンをクリックして、オファーを確定させてください。 <br />
              決済が完了すると、契約が成立いたします。 <br />
              <img src="/images/client/settlement_image.png" />
              <br />
              <a
                className={style['settlement-link']}
                href="https://guide.cloudcasting.jp/howtouse/settlement/"
                rel="noreferrer"
                target="_blank"
              >
                決済方法について詳しくはこちら
              </a>
            </p>
          </div>
        </div>
      </Dialog>
    </>
  )
}

export default JobPromptPaymentModal
