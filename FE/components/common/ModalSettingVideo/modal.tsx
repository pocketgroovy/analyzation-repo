import { Dialog } from '@mui/material'
import style from './style.module.css'

export interface Props {
  onClose: () => void
}

const ModalSettingVideo = (props: Props) => {
  return (
    <>
      <Dialog
        open={true}
        onClose={props.onClose}
        maxWidth="md"
        PaperProps={{
          style: {
            borderRadius: '8px',
            boxShadow: '0 2px 10px 0 rgba(0, 0, 0, 0.5);'
          },
        }}
      >
        <div className={style['container']}>
          <div className={style['icon-close']} onClick={props.onClose}>
            <img src="/images/client/icon_close_blue_black.png" />
          </div>
          <div className={style['title']}>ー容量が大きい動画の対処法ー</div>
          <div className={style['box-area']}>
            <div className={style['box-area_title']}>1.ファイルストレージサービスを利用する</div>
            <p>GoogleドライブやDropboxなどのストレージサービスに動画をアップロードし「共有」などから「リンクをコピー」してください。</p>
            <span>※ストレージサービスにデータをアップロードして共有する際は、ファイルへのアクセス権限を「リンクを知っている全員」が見れるように設定をしてください。</span>
          </div>
          <div className={style['box-area']}>
            <div className={style['box-area_title']}>2.YouTubeを利用する</div>
            <p>YouTubeにアップロードした動画を「限定公開」に設定し、共有からURLをコピーしてください。</p>
          </div>
          <div className={style['box-area']}>
            <div className={style['box-area_title']}>3.ファイル転送サービスを利用する</div>
            <p>ギガファイル便などに動画をアップロードしダウンロードURLをコピーしてください。</p>
            <a href='https://gigafile.nu/' target='_blank' rel="noreferrer">ギガファイル便はこちら</a><br />
            <span>※ダウンロード期限切れを防ぐため、ファイル保持期限は最大の日程を設定してください。</span>
          </div>
          <div className={style['note']}>上記の内容でもできない場合は事務局までお問い合わせください。</div>
          <div style={{textAlign: 'center'}}><a className={style['link']} href='https://cloudcasting.jp/cast/support' target='_blank' rel="noreferrer">お問い合わせ</a></div>
        </div>
      </Dialog>
    </>
  )
}

export default ModalSettingVideo
