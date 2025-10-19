import style from './style/topPage.module.css'

const TopPage = ({ openModal, isLogin, checkLoginAlliance }: any) => {
  return (
    <>
      {!isLogin && !checkLoginAlliance && (
        <div className={style['lp-search-details']}>
          <p className={style['lp-search-details-text']}>
            ログインすることでより詳しい検索機能をご利用いただけます。
            <br className={style['sp']} />
            <span className={style['lp-search-details-link']} onClick={() => openModal()}>
              詳しくはこちら
            </span>
          </p>
        </div>
      )}
      <div className={style['lb-breadcrumb']}>
        <ul className={style['lb-breadcrumb__list']}>
          <li className={style['lb-breadcrumb__list__item home']}>
            <a className={style['lb-breadcrumb__list__item__pc']} href="/">
              トップページ
              <span className={style['pc']}>（どんなタレント・キャスティングも、カンタン、スマートに発注）</span>
            </a>
          </li>
          <li className={style['lb-breadcrumb__list__item']}>キャスト検索</li>
        </ul>
      </div>
    </>
  )
}

export default TopPage
