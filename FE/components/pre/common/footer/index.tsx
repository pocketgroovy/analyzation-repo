import Image from 'next/image'
import { useState } from 'react'
import style from './footer.module.css'
import Link from 'next/link'
const numberWithCommas = (text: any) => {
  return text?.toString()?.replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}

const Footer = ({ castCount }: { castCount: any }) => {
  const [scrollY, setScrollY] = useState(0)

  return (
    <div>
      <footer className={style['logoutfooter']}>
        <div className={style['logoutfooter__bggrayrow']}>
          <div className={style['logoutfooter__castnum']}>
            現在の登録キャスト数：
            <span className={style['logoutfooter__castnum__em']}>{numberWithCommas(castCount)}</span>人
          </div>
        </div>
        <div className={style['logoutfooter__bggrayrow']}>
          <div className={style['logoutfooter3col']}>
            <div className={style['logoutfooter3col__col']}>
              <h3 className={style['logoutfooter3col__h']}>サービス</h3>
              <ul className={style['logoutfooter-sitemap']}>
                <li className={style['logoutfooter-sitemap__item']}>
                  <a href="/">トップページ</a>
                </li>
                <li className={style['logoutfooter-sitemap__item']}>
                  <a href="/client/public/register">クライアント会員登録（無料）</a>
                </li>
                <li className={style['logoutfooter-sitemap__item']}>
                  <a href="/client/login-form">クライアントログイン</a>
                </li>
                <li className={style['logoutfooter-sitemap__item']}>
                  <a href="/client/public/password-reset">パスワード再設定</a>
                </li>
                <li className={style['logoutfooter-sitemap__item']}>
                  <a href="/client/home/search">キャスト検索</a>
                </li>
                <li className={style['logoutfooter-sitemap__item']}>
                  <a href="/castlist/">キャスト特集一覧</a>
                </li>
                <li className={style['logoutfooter-sitemap__item']}>
                  <a href="/about">クラウドキャスティングとは？</a>
                </li>
                <li className={style['logoutfooter-sitemap__item']}>
                  <a href="/simulator">キャスティング報酬シミュレーター</a>
                </li>
                <li className={style['logoutfooter-sitemap__item']}>
                  <a href="/sitemap">サイトマップ</a>
                </li>
                <li className={style['logoutfooter-sitemap__item']}>-</li>
                <li className={style['logoutfooter-sitemap__item']}>
                  <a href="/production">芸能事務所向け</a>
                </li>
                <li className={style['logoutfooter-sitemap__item']}>-</li>
                <li className={style['logoutfooter-sitemap__item']}>
                  <a href="/cast/public/register" target="_blank" rel="noreferrer">
                    キャスト会員登録（無料）
                  </a>
                </li>
                <li className={style['logoutfooter-sitemap__item']}>
                  <a href="/cast/login-form" target="_blank" rel="noreferrer">
                    キャストログイン
                  </a>
                </li>
              </ul>
            </div>
            <div className={style['logoutfooter3col__col']}>
              <h3 className={style['logoutfooter3col__h']}>規約・運営・その他</h3>
              <ul className={style['logoutfooter-sitemap']}>
                <li className={style['logoutfooter-sitemap__item']}>
                  <a href="https://guide.cloudcasting.jp/terms/" target="_blank" rel="noreferrer">
                    利用規約
                  </a>
                </li>
                <li className={style['logoutfooter-sitemap__item']}>
                  <a href="https://guide.cloudcasting.jp/ip/" target="_blank" rel="noreferrer">
                    商標・特許
                  </a>
                </li>
                <li className={style['logoutfooter-sitemap__item']}>
                  <a href="https://www.bijin-co.jp/company/privacypolicy.html" target="_blank" rel="noreferrer">
                    プライバシーポリシー
                  </a>
                </li>
                <li className={style['logoutfooter-sitemap__item']}>
                  <a href="https://www.bijin-co.jp/company/securitypolicy.html" target="_blank" rel="noreferrer">
                    情報セキュリティーポリシー
                  </a>
                </li>
                <li className={style['logoutfooter-sitemap__item']}>
                  <a href="https://guide.cloudcasting.jp/external_service/" target="_blank" rel="noreferrer">
                    外部送信規律に関する公表事項
                  </a>
                </li>
                <li className={style['logoutfooter-sitemap__item']}>
                  <a href="https://guide.cloudcasting.jp/transaction/" target="_blank" rel="noreferrer">
                    特定商取引法に基づく表示
                  </a>
                </li>
                <li className={style['logoutfooter-sitemap__item']}>
                  <a href="https://www.bijin-co.jp/company/" target="_blank" rel="noreferrer">
                    企業情報
                  </a>
                </li>
                <li className={style['logoutfooter-sitemap__item']}>
                  <a href="https://guide.cloudcasting.jp/requirements/" target="_blank" rel="noreferrer">
                    サービス利用環境
                  </a>
                </li>
              </ul>
            </div>
            <div className={style['logoutfooter3col__col']}>
              <div className={style['logoutfooter3col__logo']}>
                <a href="/">
                  <Image src="/images/client/cc-logo.png" alt="クラウドキャスティング" width={244} height={24} />
                </a>
              </div>
              <p className={style['logoutfooter3col__caption']}>
                クラウドキャスティングはBIJIN&amp;Co.株式会社の登録商標です
              </p>
              <div className={[style['logoutfooter3col__bnr'], style['logoutfooter3col__bnr--green']].join(' ')}>
                <a href="https://guide.cloudcasting.jp" target="_blank" rel="noreferrer">
                  ヘルプ・ご利用ガイド
                </a>
              </div>
              <p className={style['logoutfooter3col__tel']}>
                <a href="tel:05038164240">050-3816-4240</a>
              </p>
              <p className={style['logoutfooter3col__caption']}>受付時間 10:00 - 18:00（土日祝休み）</p>
              <div className={[style['logoutfooter3col__bnr'], style['logoutfooter3col__bnr--white']].join(' ')}>
                <a href="/contact/">メールでのお問い合わせ</a>
              </div>
            </div>
          </div>
        </div>
        <p className={style['logoutfooter__copyright']}>&copy; BIJIN&amp;Co.</p>
      </footer>
    </div>
  )
}

export default Footer
