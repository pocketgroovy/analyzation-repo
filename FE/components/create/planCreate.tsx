import style from './plan.module.css'
import { useRouter } from 'next/router'
import Image from 'next/image'
import Link from 'next/link'

const PlanCreate = () => {
  const router = useRouter()
  return (
    <>
      <div className={style['content-container-1']}>
        <div className={style['content-top']}>
          <span className={style['span-1']}>パッケージプラン</span>
          <span className={style['span-3']}>
            インフルエンサーマーケティングにもご活用いただけるお得なパッケージプランなど、オファー作成から運用まで事務局に全てご依頼いただくことも可能です。ぜひご活用ください。
          </span>
          <div>
            <a className={style['detail-link']} href="/contact/">
              お問い合わせはこちら »
            </a>
          </div>
        </div>
      </div>
      <div className={style['content-container-2']}>
        <ul className={style['box-list']}>
          <li className={`${style['box-list-item']} ${style['item-1']}`}>
            <div className={style['item-content']}>
              <span className={style['span-1']}>＼募集から投稿まで、すべてお任せ／</span>
              <span className={style['span-2']}>インフルエンサー大量起用プラン</span>
              <span className={style['span-3']}>
                担当者さまは起用キャストを選定するだけ！
                <br />
                募集からインフルエンサーとのやりとり、投稿報告まですべてお任せいただけます！
              </span>
              <div className={style['item-image']}>
                <a target="_blank" href="https://guide.cloudcasting.jp/document/microinfluencer/" rel="noreferrer">
                  <Image
                    src="/images/client/create/bnr-microinfluencer@3x.png"
                    alt="クラウドキャスティング"
                    width="320"
                    height="80"
                  />
                </a>
              </div>
            </div>
          </li>
          <li className={style['box-list-item']}>
            <div className={style['item-content']}>
              <span className={style['span-1']}>サブスクリプション</span>
              <span className={style['span-2']}>システム利用料定額プラン</span>
              <span className={style['span-3']}>
                オファー毎にかかるシステム利用料を定額にしたプランをご用意しております。
                <br />
                「モデルやインフルエンサーを毎月100名以上起用したい」「新サービスの立ち上げに活用したい」などございましたらこちらがおすすめです。
              </span>
              <div className={style['item-image']}>
                <a target="_blank" href="https://guide.cloudcasting.jp/document/subscription_public/" rel="noreferrer">
                  <Image
                    src="/images/client/create/bnr_subscription_public.png"
                    alt="クラウドキャスティング"
                    width="320"
                    height="80"
                  />
                </a>
              </div>
            </div>
          </li>
          <li className={style['box-list-item']}>
            <div className={style['item-content']}>
              <span className={style['span-1']}>法人向けサービス</span>
              <span className={style['span-2']}>CC丸ごとサポート</span>
              <span className={style['span-3']}>
                出演交渉や段取りなど面倒な工程をすべて”弊社に丸投げ”いただける【CC丸ごとサポートプラン】もご用意しております。
                <br />
                モデルやインフルエンサーとの個別の出演交渉や段取りなどに精通したスタッフに丸ごとお任せただけます。
              </span>
              <div className={style['item-image']}>
                <a target="_blank" href="https://guide.cloudcasting.jp/document/fullsupport/" rel="noreferrer">
                  <Image
                    src="/images/client/create/bnr_fullsupport.png"
                    alt="クラウドキャスティング"
                    width="320"
                    height="80"
                  />
                </a>
              </div>
            </div>
          </li>
        </ul>
      </div>
      <div className={style['content-container-3']}>
        <span className={style['bottom-text']}>お気軽にお問い合わせください</span>
        <div className={style['item-button']}>
          <a className={style['item-button-text']} href="/contact/">
            お問い合わせ
          </a>
        </div>
      </div>
    </>
  )
}

export default PlanCreate
