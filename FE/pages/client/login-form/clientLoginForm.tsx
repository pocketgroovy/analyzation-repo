import style from './clientLoginForm.module.css'
import Image from 'next/image'
import { useState, useEffect, useCallback } from 'react'
import clientResource from 'services/clientResource'
import { useRouter } from 'next/router'
import LoadingModal from '~/common/Loading/LoadingModal'
import Cookies from 'js-cookie'

const ClientLoginForm = ({ isLogin, csrf }: any) => {
  const [error, setError] = useState(false)
  const [loginError, setLoginError] = useState(false)
  const [isScrolled, setIsScrolled] = useState(false)
  const [checkStatus, setCheckStatus] = useState(true)
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const router = useRouter()
  const [showLoading, setShowLoadingStatus] = useState(false)
  const [showPassword, setShowPassword] = useState(false)

  const handleSubmit = async (event: any) => {
    event.preventDefault()
    const res = await clientResource.postLogin(email.trim(), password.trim(), csrf)
    if (res?.data.data.loginSuccess == true) {
      const beforeUrl = Cookies.get('redirect-url')
      if (beforeUrl) {
        Cookies.remove('redirect-url')
        window.location.href = beforeUrl
      } else {
        window.location.href = '/client/top'
      }
    }
    if (res?.data.data.loginSuccess == false) {
      window.location.href = '/client/login-form?error'
    }
  }

  const scrollToTopSmooth = () => {
    window.scrollTo({
      top: 0,
      behavior: 'smooth',
    })
  }

  useEffect(() => {
    var userAgent = window.navigator.userAgent.toLowerCase()
    const isIE = userAgent.indexOf('msie') >= 0 || userAgent.indexOf('trident') >= 0
    if (isIE) {
      setError(true)
    }
  }, [])

  const handleScroll = useCallback(() => {
    if (window.scrollY == 0) {
      setIsScrolled(false)
    } else {
      setIsScrolled(true)
    }
  }, [])

  useEffect(() => {
    window.addEventListener('scroll', handleScroll)
    return () => {
      window.removeEventListener('scroll', handleScroll)
    }
  }, [handleScroll])

  useEffect(() => {
    if (typeof window !== 'undefined') {
      const userAgent = window.navigator.userAgent.toLowerCase()
      const isIE = userAgent.indexOf('msie') >= 0 || userAgent.indexOf('trident') >= 0
      if (isIE) {
        setError(true)
      }
    }
  }, [])

  useEffect(() => {
    const queryKeys = Object.keys(router.query)
    if (queryKeys.includes('error')) setLoginError(true)
  }, [router.query])

  return (
    <>
      {showLoading && <LoadingModal show={showLoading} />}
      <div
        className={style['container']}
        style={{ marginTop: isLogin ? '62px' : '130px', borderBottom: '1px solid #ddd' }}
      >
        <div className={`${style['public-breadcrumb']} ${style['pc']}`}>
          <ul className={style['public-breadcrumb__list']}>
            <li className={`${style['public-breadcrumb__list__item']} ${style['home']}`}>
              <a href="/">トップページ（どんなタレント・キャスティングも、カンタン、スマートに発注）</a>
            </li>
            <li className={style['public-breadcrumb__list__item']}>クライアントログイン</li>
          </ul>
        </div>
        <div className={style['lp-login-wrap']}>
          <div className={style['lp-login-wrap__inner']}>
            <div className={style['lp-login-top__l']}>
              {error && (
                <div style={{ fontSize: 14, color: '#D0021B', textAlign: 'center' }}>
                  Internet Explorerでは画面が正しく表示されない可能性があります
                </div>
              )}

              <div className={style['lp-login-box']}>
                <h2 className={style['lp-login-box__h']}>
                  <span>お仕事を依頼する方はこちら</span>
                  <br />
                  クライアントログイン
                </h2>
                <form
                  className={style['lp-login-form']}
                  onSubmit={(e: any) => {
                    setShowLoadingStatus(true)
                    handleSubmit(e)
                  }}
                >
                  <ul className={style['lp-login-form__list']}>
                    <li className={style['lp-login-form__list__item']}>
                      <div className={style['lp-login-form__th']}>メールアドレス</div>
                      <div className={style['lp-login-form__td']}>
                        <input
                          name="email"
                          type="text"
                          placeholder="メールアドレス"
                          required
                          autoFocus
                          value={email}
                          onChange={(e) => setEmail(e.target.value)}
                        />
                      </div>
                    </li>
                    <li className={style['lp-login-form__list__item']}>
                      <div className={style['lp-login-form__th']}>
                        パスワード
                        <a className={style['lp-login-links__forgotpw']} href="/client/public/password-reset">
                          パスワードを忘れた方はこちら
                        </a>
                      </div>
                      <div className={style['lp-login-form__td']}>
                        <input
                          name="password"
                          type={showPassword ? 'text' : 'password'}
                          placeholder="パスワード"
                          required
                          value={password}
                          onChange={(e) => setPassword(e.target.value)}
                        />
                        <div
                          className={`${showPassword ? style['icon-show-password'] : style['icon-hide-password']}`}
                          onClick={() => setShowPassword(!showPassword)}
                        ></div>
                      </div>
                    </li>
                  </ul>
                  <ul className={style['lp-login-form__list']}>
                    <li className={style['lp-login-form__list__item']}>
                      <div className={style['lp-login-form__td']}>
                        <input
                          type="checkbox"
                          required
                          checked={checkStatus}
                          onChange={() => setCheckStatus(!checkStatus)}
                        />
                        <a href="https://guide.cloudcasting.jp/terms/" target="_blank" rel="noreferrer">
                          CLOUDCASTING利用規約
                        </a>
                        に同意する
                      </div>
                    </li>
                  </ul>
                  {loginError && (
                    <div className={style['lp-login-error']}>
                      <p className={style['lp-login-error__text']}>メールアドレスまたはパスワードが正しくありません</p>
                    </div>
                  )}
                  <div className={style['lp-login-form__submit']}>
                    <button className={style['submit_button']} type="submit">
                      利用規約に同意してログイン
                    </button>
                  </div>
                </form>
              </div>
              <div className={style['lp-login-links']}>
                <a href="/client/public/register" className={style['lp-login-links__signup']}>
                  アカウントをお持ちでない方はこちらから新規登録
                </a>
              </div>
            </div>
            <div className={`${style['lp-login-cast']} ${style['sp']}`}>
              <a href="/cast/">
                <Image
                  src="/images/FE/client/bnr-cast-sp.png"
                  layout="responsive"
                  width={500}
                  height={120}
                  alt="お仕事を受けたい方はこちら"
                />
              </a>
            </div>
            <div className={style['lp-login-top__r']}>
              <a href="https://guide.cloudcasting.jp/howtouse/offer_correspondence/offer_report/" target='_blank' rel="noreferrer">
                <Image
                  src="/images/FE/client/login/bnr-login-sns@3x.png"
                  width={360}
                  height={400}
                  alt="キャスティング業務を効率化 詳しくはこちら"
                />
              </a>
            </div>
          </div>
          <div className={`${style['lp-login-cast']} ${style['pc']}`}>
            <a href="/cast/">
              <Image src="/images/FE/client/bnr-cast-pc.png" width={930} height={88} alt="お仕事を受けたい方はこちら" />
            </a>
          </div>
        </div>
        <div
          className={`${style['area-footer-publish__gototop']} ${!isScrolled ? style['hidden'] : ''}`}
          onClick={scrollToTopSmooth}
        ></div>
      </div>
    </>
  )
}

export default ClientLoginForm
