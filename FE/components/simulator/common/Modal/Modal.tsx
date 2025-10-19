import { Dialog } from '@mui/material'
import style from './style.module.css'
import Link from 'next/link'

export interface Props {
  onClose: () => void
}

const Modal = (props: Props) => {
  return (
    <>
      <Dialog
        open={true}
        maxWidth="md"
        PaperProps={{
          style: {
            borderRadius: '8px',
            boxShadow: '0 2px 10px 0 rgba(0, 0, 0, 0.5);',
          },
        }}
      >
        <div className={style['modal-title']}>
          <img src="/images/client/warn-icon_1.png" />
          注意事項
        </div>
        <div className={style['modal-block']}>
          <div className={style['modal-subtitle']}>
            本サービスで算出する金額はあくまで目安です。ご理解の上ご利用ください。
          </div>
          <ul className={style['modal-note']}>
            <li>
              本システムで算出される金額はあくまでも目安であり、依頼主や依頼内容、依頼を受ける本人・所属プロダクションの意向などにより契約成立となる金額とは異なる場合があります。
            </li>
            <li>
              シミュレーションには、インターネット上での公開情報やクラウドキャスティングでの過去データを参考に推定値として算出しています。タレントの活動状況によって、解析の度に数値が変動する可能性があります。
            </li>
            <li>
              本システムで算出される金額には、企画進行や演出などの費用は加味されていません。広告代理店やキャスティング会社を介して依頼をする場合、別途手数料がかかる場合があります。
            </li>
            <li>
              入力する人名やグループ名が固有名詞として正確に判別できない場合、また、入力された情報が正確でない場合、正しいシミュレーションの結果が算出されない可能性があります。
            </li>
          </ul>
          <div className={style['modal-btn']}>
            <button className={style['modal-btn_back']} onClick={props.onClose}>
              注意事項を理解し、利用を開始する
            </button>
          </div>
        </div>
      </Dialog>
    </>
  )
}

export default Modal
