import style from './allianceLoginForm.module.css'
import React, { useState, useEffect, useCallback } from 'react'
import { useRouter } from 'next/router'
import clientResource from 'services/clientResource'
import LoadingModal from '~/common/Loading/LoadingModal'
import Cookies from 'js-cookie'

const AllianceLoginForm = React.memo(({ subdomain, alliance, csrf }: any) => {
  const [isScrolled, setIsScrolled] = useState(false)
  const [loginError, setLoginError] = useState(false)
  const [checkStatus, setCheckStatus] = useState(false)
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const router = useRouter()
  const [agreementLinkUrl, setAgreementLinkUrl] = useState('https://guide.cloudcasting.jp/terms/')
  const [agreementLinkText, setAgreementLinkText] = useState('クラウドキャスティング利用規約')
  const [showLoading, setShowLoadingStatus] = useState(false)
  const [showPassword, setShowPassword] = useState(false)

  useEffect(() => {
    if (alliance?.agreementLinkUrl) {
      setAgreementLinkUrl(alliance?.agreementLinkUrl)
    }
    if (alliance?.agreementLinkText) {
      setAgreementLinkText(alliance?.agreementLinkText)
    }
  }, [])

  useEffect(() => {
    if (localStorage.getItem('alliance_client_terms') == 'true') {
      setCheckStatus(true)
    }
    if (localStorage.getItem('alliance_client_terms') == 'false') {
      setCheckStatus(false)
    }
  }, [])

  const handleChangeCheckBox = () => {
    localStorage.setItem('alliance_client_terms', `${!checkStatus}`)
    setCheckStatus(!checkStatus)
  }

  const handleSubmit = async (event: any) => {
    event.preventDefault()
    const res = await clientResource.postAllianceLogin(email.trim(), password.trim(), csrf, subdomain)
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
    const queryKeys = Object.keys(router.query)
    if (queryKeys.includes('error')) setLoginError(true)
  }, [router.query])

  return (
    <>
      {showLoading && <LoadingModal show={showLoading} />}
      <div className={style['container']}>
        <h2 className={style['alliance-login__2']}>ログイン</h2>
        <div className={style['alliance-login-wrap']}>
          <div className={`${style['alliance-login-box']} ${style['alliance-login-box--l']}`}>
            <h3 className={style['alliance-login-box__h']}>アカウントをお持ちの方はこちら</h3>
            <form
              className={style['alliance-login-form']}
              name="myForm"
              onSubmit={(e: any) => {
                setShowLoadingStatus(true)
                handleSubmit(e)
              }}
            >
              <ul className={style['alliance-login-form__list']}>
                <li className={style['alliance-login-form__list__item']}>
                  <div className={style['alliance-login-form__th']}>メールアドレス</div>
                  <div className={style['alliance-login-form__td']}>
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
                <li className={style['alliance-login-form__list__item']}>
                  <div className={style['alliance-login-form__th']}>パスワード</div>
                  <div className={style['alliance-login-form__td']}>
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
              <input name="subdomain" type="text" value={subdomain} hidden />
              <div className={style['alliance-login-form__check']}>
                <label>
                  <input
                    name="terms"
                    type="checkbox"
                    required
                    checked={checkStatus}
                    onChange={() => handleChangeCheckBox()}
                  />
                  <span className={style['alliance-login-form__check__icon']}>
                    <a href={agreementLinkUrl} target="_blank" rel="noreferrer">
                      {agreementLinkText}
                    </a>
                    に同意する
                  </span>
                </label>
              </div>
              {loginError && (
                <div className={style['alliance-login-error']}>
                  <p className={style['alliance-login-error__text']}>
                    メールアドレスまたはパスワードが正しくありません
                  </p>
                </div>
              )}
              <div className={style['alliance-login__submit']}>
                <button className={style['submit-button']} type="submit">
                  ログイン
                </button>
              </div>
            </form>
            <a href="/client/public/password-reset" className={style['alliance-login-links__forgotpw']}>
              パスワードを忘れた方はこちら
            </a>
          </div>
          {!(subdomain == 'miha' || subdomain == 'miha-travel' || subdomain == 'gcast') && (
            <div className={style['alliance-login-box']}>
              <h3 className={style['alliance-login-box__h']}>初めての方はこちら</h3>
              <p className={style['alliance-login-box__text']}>初めての方はこちらから登録（無料）ができます。</p>
              <div className={style['alliance-login__submit']}>
                <div
                  className={style['submit-button']}
                  onClick={() => {
                    window.location.href = '/client/public/register'
                  }}
                >
                  新規登録
                </div>
              </div>
            </div>
          )}
        </div>
      </div>
    </>
  )
})

AllianceLoginForm.displayName = 'AllianceLoginForm'

export default AllianceLoginForm
