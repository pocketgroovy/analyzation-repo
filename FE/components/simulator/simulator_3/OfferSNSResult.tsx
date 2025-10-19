import { useSearchWiki } from 'hooks/useSearchWiki'
import styles from '~/simulator/simulator_2/style.module.css'
import style from './style.module.css'
import { useDataParent } from 'hooks/useDataParent'
import { useRouter } from 'next/router'
import { adjustCastName, formatCurrency } from 'utils/formats'
import Link from 'next/link'

const OfferSNSResult = () => {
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
      <div className={styles['calculator02_title']}>「SNSでのPR」報酬（ギャラ）のシミュレーション結果</div>
      <div className={styles['calculator02_castName']} style={{ marginBottom: '40px' }}>
        <div>
          {adjustCastName(name)}（{dataParent?.resultWikiAccept?.genreName}）<span>さん</span>
        </div>
        <p className={styles['calculator__confirm-text']}>
          「SNSでのPR」を依頼する場合の報酬（ギャラ）のシミュレーション結果です
        </p>
      </div>
      <div className={styles['offer_content']} style={{ paddingBottom: '24px', paddingTop: '25px' }}>
        <div className={style['offer_content-money']}>
          <span>¥{formatCurrency(dataParent.resultOfferSNS?.salaryBelow || 0)}</span>　〜　
          <span>¥{formatCurrency(dataParent.resultOfferSNS?.salaryAbove || 0)}</span>
        </div>
        <div className={[style['offer_content-item'], style['after']].join(' ')}>
          <div className={style['offer_content-title']}>PRを投稿してほしいSNS・メディア</div>
          {dataParent.selectedOfferSNS?.selectSNSId == 0 && (
            <div className={style['offer_content-result']}>Twitter</div>
          )}
          {dataParent.selectedOfferSNS?.selectSNSId == 1 && (
            <div className={style['offer_content-result']}>Instagram</div>
          )}
          {dataParent.selectedOfferSNS?.selectSNSId == 2 && (
            <div className={style['offer_content-result']}>YouTube</div>
          )}
          {dataParent.selectedOfferSNS?.selectSNSId == 3 && (
            <div className={style['offer_content-result']}>TikTok</div>
          )}
        </div>
        <div className={style['offer_content-item']}>
          <div className={style['offer_content-title']}>PR投稿作成に伴う遠方への移動の有無</div>
          <div className={style['offer_content-result']}>{dataParent.resultOfferSNS?.snsOperationName}</div>
        </div>
        <div className={style['offer_content-item']}>
          <div className={style['offer_content-title']}>PR投稿してほしい回数</div>
          {dataParent.resultOfferSNS?.snsOperationName != 1 && (
            <div className={style['offer_content-result']}>{dataParent.resultOfferSNS?.numberOfPostsOnSnsName}</div>
          )}
        </div>
        <div className={style['offer_content-item']}>
          <div className={style['offer_content-title']}>PR投稿の二次利用</div>
          <div className={style['offer_content-result']}>
            {dataParent.resultOfferSNS?.secondaryUseSnsId == 0 ? 'なし' : 'あり'}
          </div>
        </div>
        {dataParent.resultOfferSNS?.secondaryUseSnsId != 0 && (
          <div className={style['offer_content-item']}>
            <div className={style['offer_content-title']}>投稿物の二次利用をする場合の期間</div>
            {dataParent.resultOfferSNS?.secondaryUseSnsId != 0 && (
              <div className={style['offer_content-result']}>{dataParent.resultOfferSNS?.secondaryUseSnsName}</div>
            )}
          </div>
        )}
        <div className={style['offer_content-note']}>
          <p>［SNSでのPRのオファーに関する補足］</p>
          <ul>
            <li>本人やプロダクションの意向によりSNSでのPRを受け付けていない場合があります。</li>
            <li>フォロワーに有益なPRとならない場合、PRの依頼を断られる場合がございます。</li>
            <li>
              <span>投稿物の二次利用に関する考え方はプロダクションにより異なります。多くの媒体ので二次利</span>
              <br />
              <span style={{ marginLeft: '18px' }}>用を希望する場合、肖像利用契約を行うことをお薦めします。</span>
            </li>
            <li>
              <span>SNSでのPRでは、競合排他要望を受け付けていない場合が多く、希望する場合は肖像利用契約を</span>
              <br />
              <span style={{ marginLeft: '18px' }}>行うことをお薦めします。</span>
            </li>
          </ul>
        </div>
      </div>
      <div className={style['btn-area']}>
        <a onClick={handleBack} style={{ marginRight: '30px' }}>
          お仕事の内容を修正する
        </a>
        <Link href="/simulator">TOPへ</Link>
      </div>
    </div>
  )
}

export default OfferSNSResult
