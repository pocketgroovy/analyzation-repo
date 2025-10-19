import { Fragment, useState, useEffect } from 'react'
import style from './mobileStyle.module.css'

const FooterMobile = () => {
  const [lastScrollPosition, setLastScrollPosition] = useState(0)
  const [isScrollup, setScrollup] = useState(false)

  useEffect(() => {
    const handleScroll = () => {
      const currentScrollPosition = window.pageYOffset || document.documentElement.scrollTop
      if (currentScrollPosition > lastScrollPosition) {
        setScrollup(true)
      } else {
        setScrollup(false)
      }

      setLastScrollPosition(currentScrollPosition)
    }

    window.addEventListener('scroll', handleScroll)

    return () => {
      window.removeEventListener('scroll', handleScroll)
    }
  }, [lastScrollPosition])

  return (
    <Fragment>
      <div className={style['footer']}>
        <div className={style['footer-image']}></div>
        <div className={style['footer-link-1']}>
          <div className={style['footer-link-text']}>運営会社</div>
          <div className={style['footer-link-text']}>株式会社バースディ</div>
          <div className={style['footer-link-text']}>札幌市中央区北５条西６丁目１−３</div>
          <div className={style['footer-link-text']}>011-302-8800</div>
        </div>
        <div
          className={`${isScrollup ? style['footer-contact-show'] : style['footer-contact-not-show']}`}
          onClick={() => {
            window.open('https://forms.gle/oG951JvZxeTTY9CG7', '_blank')
          }}
        >
          <div className={style['content-left']}>
            <div className={style['footer-text-1']}></div>
            <div className={style['footer-text-2']}>お問い合わせはこちら</div>
          </div>
        </div>
      </div>
    </Fragment>
  )
}

export default FooterMobile
