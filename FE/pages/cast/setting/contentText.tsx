import Link from 'next/link'
import style from './style.module.css'

const ContentText = () => {
  return (
    <div className={style['content-text']}>
      <div className={style['tittle-field']}>メルマガでお困りですか？</div>
      <div className={style['text-field']}>
        <div className={style['bold-text']}>■メルマガが届かない</div>
        <div className={style['normal-text']}>以下の可能性が考えられます。</div>
        <div className={style['bold-text']}>（１）ドメイン指定受信設定をしている</div>
        <div className={style['normal-text']}>
          →「<span className={style['red-color-text']}>@cloudcasting.jp</span>」を追加登録してください。
        </div>
        <div className={style['blank-row']}></div>
        <div className={style['bold-text']}>（２）迷惑メールのフォルダへ振り分けられている</div>
        <div className={style['normal-text']}>
          Yahoo!メールやGmailなどのフリーメールサービスの設定で自動的に迷惑メールのフォルダへ移動される場合があります。
        </div>
        <div className={style['normal-text']}>
          →<span className={style['red-color-text']}>迷惑メールのフォルダに振り分けられていないか</span>
          ご確認ください。
        </div>
      </div>
      <div className={style['blank-row']}></div>
      <div className={style['text-field']}>
        <div className={style['bold-text']}>■必ず受け取るメールについて</div>
        <div className={style['normal-text']}>
          以下のメールはメールマガジン設定とは別にすべてのキャストに送信しています。
        </div>
        <div className={style['bold-text']}>・取引に関する通知メール</div>
        <div className={style['normal-text']}>
          指名オファー、募集オファーのステータス変更時、稼働日前日リマインド連絡、オファー完了後の完了報告など
        </div>
        <div className={style['red-color-text']}>
          メッセージ通知や合否通知の受け取り設定はできません
          <br />
          重要事項やメンテナンスのお知らせはご登録頂いている皆さまにお送りします
        </div>
        <br />
        <div className={style['normal-text']}>
          LINEで取引に関する通知を受け取る場合は
          <Link href="/cast/setting/line">
            <a style={{ color: '#f9a826', textDecoration: 'underline', cursor: 'pointer', fontWeight: 'normal' }}>LINE通知設定</a>
          </Link>
          から連携を行ってください
        </div>
      </div>
    </div>
  )
}

export default ContentText
