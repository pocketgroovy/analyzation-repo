import style from './offerTopMobile.module.css'
import { useRouter } from 'next/router'
import Link from 'next/link'

const OfferTopMobile = () => {
  const router = useRouter()

  return (
    <>
      <div className={style['top-container']}>
        <div className={style['content']}>
          <span className={style['intro-title']}>はじめてのオファー作成ガイド</span>
          <div className={style['intro-content-box']}>
            <span className={style['intro-content']}>
              クラウドキャスティングでのオファー作成には、むずかしい知識はまったく必要ありません。
              <br />
              費用もオファーが「成立」した後の「決済」ではじめて、成立人数に応じた費用が発生します。
              <br />
              オファー公開後、プロジェクト見直しなどにより起用を見送る場合も、決済前であれば
              <span className={style['intro-content-bold']}>費用は一切かかりません</span>
              <span>。</span>
              <br />
              まずはオファーを登録してみましょう、きっとお探しのキャストが見つかります。
            </span>
          </div>
          <div className={style['iframe-content']}>
            <iframe
              className={style['youtube-iframe']}
              src="https://www.youtube.com/embed/Ns9v59QwthY"
              allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"
              allowFullScreen={true}
            ></iframe>
          </div>
          <div className={style['button-container']}>
            <div className={style['item-button']}>
              <Link href="/client/recruitment/">
                <a className={style['item-button-1']}>募集オファー作成</a>
              </Link>
            </div>
            <div className={`${style['item-button']} ${style['item-button-search']}`}>
              <Link href="/client/cast/search">
                <a className={`${style['item-button-1']} ${style['item-button-2']}`}>指名オファー作成</a>
              </Link>
            </div>
          </div>
        </div>
      </div>
    </>
  )
}

export default OfferTopMobile
