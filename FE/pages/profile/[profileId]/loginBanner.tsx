import style from './style/loginBanner.module.css'
import Link from 'next/link'

const LoginBanner = ({ isLogin, goToTab }: any) => {
  return (
    <>
      <div className={style['side-bnr-login-pc']}>
        <div className={style['container']}>
          {!isLogin && (
            <>
              <a href="/client/public/register">
                <div className={style['side-bnr-login']} />
              </a>
              <p className={style['link-login']}>
                <Link href={'/client/login-form'}>
                  <a target="_blank" rel="noopener noreferrer">
                    アカウントをお持ちの方はこちらからログイン
                  </a>
                </Link>
              </p>
            </>
          )}
          {isLogin && <div className={style['side-bnr-limited']} onClick={goToTab}></div>}
        </div>
      </div>
    </>
  )
}

export default LoginBanner
