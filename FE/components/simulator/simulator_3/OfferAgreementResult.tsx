import { useDataParent } from 'hooks/useDataParent'
import { useSearchWiki } from 'hooks/useSearchWiki'
import { useRouter } from 'next/router'
import { adjustCastName, formatCurrency } from 'utils/formats'
import styles from '~/simulator/simulator_2/style.module.css'
import style from './style.module.css'
import Link from 'next/link'

const OfferAgreementResult = () => {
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
      <div className={styles['calculator02_title']}>「肖像利用契約」報酬（ギャラ）のシミュレーション結果</div>
      <div className={styles['calculator02_castName']} style={{marginBottom: '40px'}}>
        <div>{adjustCastName(name)}（{dataParent?.resultWikiAccept?.genreName}）<span>さん</span></div>
        <p className={styles['calculator__confirm-text']}>「肖像利用契約」を依頼する場合の報酬（ギャラ）のシミュレーション結果です</p>
      </div>
      <div className={styles['offer_content']} style={{ paddingBottom: '24px', paddingTop: '25px' }}>
        <div className={style['offer_content-money']}>
          <span>¥{formatCurrency(dataParent.resultOfferAgreement?.salaryBelow || 0)}</span>　〜　
          <span>¥{formatCurrency(dataParent.resultOfferAgreement?.salaryAbove || 0)}</span>
        </div>
        <div className={[style['offer_content-item'], style['after']].join(' ')}>
          <div className={style['offer_content-title']}>オファーする対象者</div>
          <div className={style['offer_content-result']}>{adjustCastName(name)}</div>
        </div>
        <div className={style['offer_content-item']}>
          <div className={style['offer_content-title']}>契約したい期間</div>
          <div className={style['offer_content-result']}>{dataParent.resultOfferAgreement?.constraintTimeUseImageName}</div>
        </div>
        <div className={style['offer_content-item']}>
          <div className={style['offer_content-title']}>契約にかかる稼働の有無（撮影含む）</div>
          <div className={style['offer_content-result']}>{dataParent.resultOfferAgreement?.operatingTimeId == 1 ? 'なし' : 'あり'}</div>
        </div>
        <div className={style['offer_content-item']}>
          <div className={style['offer_content-title']}>期間中に予定している稼働回数</div>
          {dataParent.resultOfferAgreement?.operatingTimeId != 1 && <div className={style['offer_content-result']}>{dataParent.resultOfferAgreement?.operatingTimeName}</div>}
        </div>
        <div className={style['offer_content-item']}>
          <div className={style['offer_content-title']}>肖像の利用範囲</div>
          <div className={style['offer_content-result']}>{dataParent.resultOfferAgreement?.scopeOfUseName}</div>
        </div>
        <div className={style['offer_content-item']}>
          <div className={style['offer_content-title']}>競合企業の排他</div>
          <div className={style['offer_content-result']}>{dataParent.resultOfferAgreement?.monopolisticCompetitionName}</div>
        </div>
        <div className={style['offer_content-note']}>
          <p>［肖像利用契約のオファーに関する補足］</p>
          <ul>
            <li>競合排他を要望する業種業態の範囲が広い場合、追加費用が発生する場合があります。</li>
            <li>
              <span>肖像を用いて作成される広告物の内容により、契約時の金額が変動する可能性があります。（演<br /></span>
              <span style={{marginLeft: '18px'}}>出内容によって支払報酬の増加するケースや、制作者の実績や知名度による支払報酬が減額でき</span>
              <span style={{marginLeft: '18px'}}>るケースなど）</span>
            </li>
            <li>タレントの要望により、指定ヘアメイク・スタイリストの費用が発生する可能性があります。</li>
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

export default OfferAgreementResult
