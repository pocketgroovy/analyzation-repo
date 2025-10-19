import { useRouter } from 'next/router'
import { useEffect, useState } from 'react'
import Tile from '~/pre/common/tile'
import style from '../default/footer.module.css'

const FooterAdmin = ({isShowGoTop} : {isShowGoTop?: boolean}) => {
  const [scrollY, setScrollY] = useState(0)
  const [searchValue, setSearchValue] = useState<string>('')
  const router = useRouter()

  useEffect(() => {
    const handleScroll = () => {
      setScrollY(window.scrollY)
    }
    handleScroll()
    window.addEventListener('scroll', handleScroll)
    return () => {
      window.removeEventListener('scroll', handleScroll)
    }
  }, [])

  const scrollToTop = () => {
    window.scrollTo({
      top: 0,
      behavior: 'smooth',
      /* you can also use 'auto' behaviour
         in place of 'smooth' */
    })
  }

  return (
    <>
      <div>
        <footer className={style['area-footer-publish']}>
          <div className={style['area-footer-publish__inner']}>
            <div className={style['area-footer-publish__content2']}>
              <div className={style['footerdata']}>
                <div className={style['footerdata__num']}>
                  現在の登録キャスト数<span>17,649</span>人
                </div>
                <div className={style['footerdata__brand']}>
                  <img src="/images/client/footer/logo.png" alt="" />
                  <p>クラウドキャスティングはBIJIN&amp;Co.株式会社の登録商標です。</p>
                </div>
              </div>
              <hr className={style['footerhr']} />
              <div className={style['footermenu']}>
                <div className={style['footermenu__col']}>
                  <h3 className={style['footermenu__h']}>サービス</h3>
                  <ul className={style['footermenu__list']}>
                    <li className={style['footermenu__list__item']}>
                      <a href="/">HOME</a>
                    </li>
                    <li className={style['footermenu__list__item']}>
                      <a href="/client/public/register">クライアント新規登録（無料）</a>
                    </li>
                    <li className={style['footermenu__list__item']}>
                      <a href="/client/login-form">ログイン</a>
                    </li>
                    <li className={style['footermenu__list__item']}>
                      <a href="/client/public/password-reset">パスワード再設定</a>
                    </li>
                    <li className={style['footermenu__list__item']}>
                      <a href="/client/home/search">キャスト検索</a>
                    </li>
                    <li className={style['footermenu__list__item']}>
                      <a href="/castlist/">キャスト特集一覧</a>
                    </li>
                    <li className={style['footermenu__list__item']}>
                      <a href="/sitemap">サイトマップ</a>
                    </li>
                    <li className={style['footermenu__list__item']}>-</li>
                    <li className={style['footermenu__list__item']}>
                      <a href="/cast" target="_blank" rel="noreferrer">
                        CLOUDCASTING for CAST
                      </a>
                    </li>
                    <li className={style['footermenu__list__item']}>
                      <a href="/cast/public/register" target="_blank" rel="noreferrer">
                        キャスト新規登録（無料）
                      </a>
                    </li>
                  </ul>
                </div>
                <div className={style['footermenu__col']}>
                  <h3 className={style['footermenu__h']}>規約・運営・その他</h3>
                  <ul className={style['footermenu__list']}>
                    <li className={style['footermenu__list__item']}>
                      <a href="https://guide.cloudcasting.jp/terms/" target="_blank" rel="noreferrer">
                        利用規約
                      </a>
                    </li>
                    <li className={style['footermenu__list__item']}>
                      <a href="https://guide.cloudcasting.jp/ip/" target="_blank" rel="noreferrer">
                        商標・特許
                      </a>
                    </li>
                    <li className={style['footermenu__list__item']}>
                      <a href="https://www.bijin-co.jp/company/privacypolicy.html" target="_blank" rel="noreferrer">
                        プライバシーポリシー
                      </a>
                    </li>
                    <li className={style['footermenu__list__item']}>
                      <a href="https://www.bijin-co.jp/company/securitypolicy.html" target="_blank" rel="noreferrer">
                        情報セキュリティポリシー
                      </a>
                    </li>
                    <li className={style['footermenu__list__item']}>
                      <a href="https://guide.cloudcasting.jp/transaction/" target="_blank" rel="noreferrer">
                        特定商取引法に基づく表示
                      </a>
                    </li>
                    <li className={style['footermenu__list__item']}>
                      <a href="https://www.bijin-co.jp/company/" target="_blank" rel="noreferrer">
                        企業情報
                      </a>
                    </li>
                  </ul>
                </div>
                <div className={style['footermenu__col']}>
                  <a
                    href="https://guide.cloudcasting.jp/"
                    className={style['footermenu__bnr']}
                    target="_blank"
                    rel="noreferrer"
                  >
                    ヘルプ・ご利用ガイド
                  </a>
                  <ul className={style['footermenu__list']}>
                    <li className={style['footermenu__list__item']}>
                      <a href="https://guide.cloudcasting.jp/requirements/" target="_blank" rel="noreferrer">
                        サービス推奨環境
                      </a>
                    </li>
                    <li className={style['footermenu__list__item']}>
                      <a href="/contact/" target="_blank" rel="noreferrer">
                        ご要望・お問い合わせメールフォーム
                      </a>
                    </li>
                  </ul>
                  <ul className={style['footermenu__sns']}>
                    <li className={[style['footermenu__sns__item'], style['twitter']].join(' ')}>
                      <a href="https://twitter.com/cloudcasting_cc" target="_blank" rel="noreferrer"></a>
                    </li>
                    <li className={[style['footermenu__sns__item'], style['facebook']].join(' ')}>
                      <a href="https://www.facebook.com/bijintokei.japan" target="_blank" rel="noreferrer"></a>
                    </li>
                    <li className={[style['footermenu__sns__item'], style['instagram']].join(' ')}>
                      <a href="https://www.instagram.com/bijinandco/" target="_blank" rel="noreferrer"></a>
                    </li>
                  </ul>
                </div>
              </div>
            </div>
          </div>
          <p className={style['area-footer-publish__cr']}>© BIJIN&amp;Co.</p>
          {!isShowGoTop ? null : scrollY < 100 ? null : <Tile />}
        </footer>
      </div>
    </>
  )
}

export default FooterAdmin
