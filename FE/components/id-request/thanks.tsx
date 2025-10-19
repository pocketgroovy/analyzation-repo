import style from '../../pages/withlab/id-request/confirm.module.css'

export interface Props {
  handleSubmit: () => void
  text: string
}

const ThanksComponent = (props: Props) => {
  return (
    <div style={{ backgroundColor: '#f7f7fb', height: '100vh' }}>
      <div className={style['container']}>
        <div className={style['form-header']}>クラウドキャスティング ID連携申請フォーム</div>
        <div className={style['form-confirm']}>
          <div className={style['form-confirm_title']}>申請が完了しました</div>
          <div className={style['form-thank']}>
            申請のご連絡ありがとうございます。
            <br />
            申請いただいた内容を確認の上、ご登録頂いているメールアドレス宛にご連絡をいたします。
            確認から返信まで1週間程度を頂くことがございます、予めご容赦ください。
            <br />
          </div>
          <div className={style['form-btn_thanks']}>
            <button onClick={props.handleSubmit}>{props.text == 'withLab' ? 'with' : props.text}マイページに戻る</button>
          </div>
        </div>
      </div>
      <div className={style['copy-right']}>© BIJIN&Co.</div>
    </div>
  )
}

export default ThanksComponent
