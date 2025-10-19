import style from './style/bottomContent.module.css'
import Link from 'next/link'
import LocalStorage from 'services/localstorage'

const BottomContent = ({ listTags, isLogin, alliance, data }: any) => {
  const onHandleContact = () => {
    LocalStorage.setContactAppointmentCast(`${data?.model?.name} (${data?.model?.profileCode})`)
  }

  return (
    <>
      <div className={style['bottom-content']}>
        {!alliance && (
          <a href="/simulator">
            <div className={style['simulator-banner']}></div>
          </a>
        )}
        {listTags && listTags.length > 0 && (
          <div className={style['list-tags']}>
            <h2 className={style['pubprof-box__h']}>
              <p>関連情報</p>
            </h2>
            <ul className={style['footertags']}>
              {listTags?.map(
                (item: any, index: any) =>
                  item.negativeFlag !== 1 && (
                    <li key={index} className={style['footertags__item']}>
                      {isLogin ? (
                        <a href={`/client/cast/search?search=1&tags=${item.id}&sortColumn=priority&order=desc`}>
                          {item.name}
                        </a>
                      ) : (
                        <a href={`/client/home/search?search=1&tags=${item.id}&sortColumn=priority&order=desc`}>
                          {item.name}
                        </a>
                      )}
                    </li>
                  )
              )}
            </ul>
          </div>
        )}
      </div>
      {!isLogin && !alliance && (
        <>
          <div className={style['benefit-banner']}>
            <div className={style['footer-text']}>
              アカウント登録【無料】<p className={style['footer-text-16']}>で</p>
            </div>
            <div className={style['footer-text']}>
              さまざまな機能<p className={style['footer-text-16']}>がご利用いただけます。</p>
            </div>
            <div className={style['footer-image-area']}>
              <div className={`${style['footer-image-1']} ${style['footer-image']}`}></div>
              <div className={`${style['footer-image-2']} ${style['footer-image']}`}></div>
              <div className={`${style['footer-image-3']} ${style['footer-image']}`}></div>
              <div className={`${style['footer-image-4']} ${style['footer-image']}`}></div>
              <div className={`${style['footer-image-5']} ${style['footer-image']}`}></div>
            </div>
          </div>
          <div className={style['footer-register-link-area']}>
            <div className={style['footer-link-container']}>
              <div className={style['footer-link-left']}>
                <Link href={'/client/public/register'}>
                  <a className={style['button-register']}>新規登録</a>
                </Link>
              </div>
              <div className={style['footer-link-right']}>
                <Link href={'/client/login-form'}>
                  <a className={style['footer-link-text']}>すでにアカウントをお持ちの方はこちらからログイン</a>
                </Link>
                <Link href={'/cast'}>
                  <a className={style['footer-link-text']}>キャストとして登録する方はこちら</a>
                </Link>
              </div>
            </div>
          </div>
        </>
      )}
      {!alliance && (
        <div className={style['footer-support-container']}>
          <div className={style['footer-support-area']}>
            <div className={style['footer-support-area-top']}>
              <div className={style['footer-support-area-top-left']}></div>
              <div className={style['footer-support-area-top-right']}>
                <div className={style['text-1']}>安心サポート</div>
                <div className={style['text-2']}>
                  メールフォームからお問い合わせいただくと、専門スタッフが丁寧にスピード対応いたします。
                  <br />
                  ご要望に合わせてご提案することも可能です。
                  <br />
                  まずはお気軽にお問い合わせください。
                  <br />
                </div>
              </div>
            </div>
            <div className={style['footer-support-area-bottom']}>
              <div className={style['footer-link']} onClick={onHandleContact}>
                <a href="/contact/" className={style['footer-link-contact']}>
                  お問い合わせ
                </a>
              </div>
            </div>
          </div>
        </div>
      )}
    </>
  )
}

export default BottomContent
