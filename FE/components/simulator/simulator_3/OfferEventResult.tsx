import { useDataParent } from 'hooks/useDataParent'
import { useSearchWiki } from 'hooks/useSearchWiki'
import { useRouter } from 'next/router'
import { adjustCastName, formatCurrency } from 'utils/formats'
import styles from '~/simulator/simulator_2/style.module.css'
import style from './style.module.css'
import Link from 'next/link'

const OfferEventResult = () => {
  const router = useRouter()
  const [dataParent, handleSubmit] = useDataParent()
  const [name, setName] = useSearchWiki()

  const changePage = (url: string) => {
    router.push(url)
  }

  const handleBack = () => {
    handleSubmit({ childOfStep2: 0 })
    changePage('/simulator/simulator_2')
  }

  return (
    <div className={styles['calculator02']}>
      <div className={styles['calculator02_title']}>「イベントへの出演」報酬（ギャラ）のシミュレーション結果</div>
      <div className={styles['calculator02_castName']} style={{marginBottom: '40px'}}>
        <div>{adjustCastName(name)}（{dataParent?.resultWikiAccept?.genreName}）<span>さん</span></div>
        <p className={styles['calculator__confirm-text']}>「イベントへの出演」を依頼する場合の報酬（ギャラ）のシミュレーション結果です</p>
      </div>
      <div className={styles['offer_content']} style={{ paddingBottom: '24px', paddingTop: '25px' }}>
        <div className={style['offer_content-money']}>
          <span>¥{formatCurrency(dataParent.resultOfferEvent?.salaryBelow || 0)}</span>　〜　
          <span>¥{formatCurrency(dataParent.resultOfferEvent?.salaryAbove || 0)}</span>
        </div>
        <div className={[style['offer_content-item'], style['after']].join(' ')}>
          <div className={style['offer_content-title']}>オファーする対象者</div>
          <div className={style['offer_content-result']}>{adjustCastName(name)}</div>
        </div>
        <div className={style['offer_content-item']}>
          <div className={style['offer_content-title']}>イベント出演にかかる拘束時間</div>
          <div className={style['offer_content-result']}>{dataParent.resultOfferEvent?.constraintTimeName}</div>
        </div>
        <div className={style['offer_content-item']}>
          <div className={style['offer_content-title']}>イベント出演の場所</div>
          <div className={style['offer_content-result']}>{dataParent.selectedOfferEvent?.addressId == 1? '都内' : '都内以外'}</div>
        </div>
        {dataParent.selectedOfferEvent?.addressId != 1 && <div className={style['offer_content-item']}>
          <div className={style['offer_content-title']}>都内からの一人あたりの交通費</div>
          <div className={style['offer_content-result']}>{dataParent.resultOfferEvent?.travelExpenseFactor}人分（本人 ＋ 帯同者{dataParent.resultOfferEvent?.travelExpenseFactor - 1}名）</div>
        </div>}
        <div className={style['offer_content-item']}>
          <div className={style['offer_content-title']}>メディア取材</div>
          <div className={style['offer_content-result']}>{dataParent.resultOfferEvent?.mediaAttractionName}</div>
        </div>
        <div className={style['offer_content-item']}>
          <div className={style['offer_content-title']}>イベント告知のための肖像利用</div>
          <div className={style['offer_content-result']}>{dataParent.resultOfferEvent?.useImageToPromoteEventName}</div>
        </div>
        <div className={style['offer_content-note']}>
          <p>［イベント出演のオファーに関する注意事項］</p>
          <ul>
            <li>出演場所が都内の場合でも、地方からの交通費や駐車場代など別途発生する可能性があります。</li>
            <li>タレントの要望により、指定ヘアメイク・スタイリストの費用が発生する可能性があります。</li>
            <li>
              <span>ライブパフォーマンスを依頼する場合、バンド・音響機材等の追加費用が発生する可能性があり</span><br />
              <span style={{marginLeft: '18px'}}>ます。</span>
            </li>
          </ul>
        </div>
      </div>
      <div className={style['btn-area']}>
        <a onClick={handleBack} style={{ marginRight: '30px' }}>お仕事の内容を修正する</a>
        <Link href="/simulator">
          TOPへ
        </Link>
      </div>
    </div>
  )
}

export default OfferEventResult
