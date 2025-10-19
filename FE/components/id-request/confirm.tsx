import { useRouter } from 'next/router'
import style from '../../pages/withlab/id-request/confirm.module.css'

export interface Props {
  data: any
  handleSubmit: () => void
  text: string
}

const ConfirmFormRequest = (props: Props) => {
  const router = useRouter()
  const changePage = (url: string) => {
    router.push(url)
  }
  return (
    <div className={style['content']}>
      <div className={style['container']}>
        <div className={style['form-header']}>クラウドキャスティング ID連携申請フォーム</div>
        <div className={style['form-confirm']}>
          <div className={style['form-confirm_title']}>入力内容のご確認</div>
          <div className={[style['form-confirm_text'], style['mt']].join(' ')}>
            <p>{props.text}に登録しているメールアドレス</p>
            <div>{props.text == 'withLab' ? props.data.MailWithLab : props.data.anehimeMail}</div>
          </div>
          <div className={style['form-confirm_text']}>
            <p>クラウドキャスティングに登録しているメールアドレス</p>
            <div>{props.text == 'withLab' ? props.data.MailCloudCasting : props.data.ccMail}</div>
          </div>
          <div className={style['form-confirm_text']}>
            <p>クラウドキャスティングのプロフィールコード</p>
            <div>{props.text == 'withLab' ? props.data.ProfileCode : props.data.profileCodeAnehime}</div>
          </div>
          <div className={style['form-confirm_text']}>
            <p>クラウドキャスティングに登録されているお名前</p>
            <div>
              {props.text === 'withLab'
                ? `${props.data.LastName}　${props.data.FirstName}`
                : `${props.data.lastNameAnehime}　${props.data.firstNameAnehime}`}
            </div>
          </div>
          <div className={style['form-note']}>
            <p>※入力内容をご確認の上、申請ボタンをタップしてください。</p>
            <p style={{ marginTop: '5px' }}>※確認から返信まで1週間程度を頂くことがございます、予めご容赦ください。</p>
          </div>
          <div className={style['form-btn']}>
            <button className={style['form-btn_next']} onClick={props.handleSubmit}>
              ID連携を申請する
            </button>
            <button
              className={style['form-btn_back']}
              onClick={() => {
                props.text == 'withLab' ? changePage('/withlab/id-request') : changePage('/anehime/id-request')
              }}
            >
              戻る
            </button>
          </div>
        </div>
      </div>
      <div className={style['copy-right_confirm']}>© BIJIN&Co.</div>
    </div>
  )
}

export default ConfirmFormRequest
