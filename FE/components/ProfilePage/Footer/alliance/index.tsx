import React, { useEffect, useState } from 'react'
import style from './footer.module.css'

const FooterAlliance = ({ footer }: any) => {
  const defaultLink = 'https://guide.cloudcasting.jp/terms/'
  const defaultText = '利用規約'
  const [scrollY, setScrollY] = useState(0)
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
    <div id="footer-pre-login">
      <div className={style['alliance-copyright']}>
        <ul className={style['alliance-copyright__list']}>
          <li className={style['alliance-copyright__list__item']}>
            <a
              href={`${footer?.agreementLinkUrl ? footer.agreementLinkUrl : defaultLink}`}
              target="_blank"
              rel="noopener noreferrer"
            >
              {footer?.agreementLinkText ? footer.agreementLinkText : defaultText}
            </a>
          </li>
          <li className={style['alliance-copyright__list__item']}>
            <a href="https://guide.cloudcasting.jp/ip/" target="_blank" rel="noopener noreferrer">
              商標・特許
            </a>
          </li>
          <li className={style['alliance-copyright__list__item']}>
            <a href="https://www.bijin-co.jp/company/privacypolicy.html" target="_blank" rel="noopener noreferrer">
              プライバシーポリシー
            </a>
          </li>
          <li className={style['alliance-copyright__list__item']}>
            <a href="https://www.bijin-co.jp/company/securitypolicy.html" target="_blank" rel="noopener noreferrer">
              情報セキュリティポリシー
            </a>
          </li>
          <li className={style['alliance-copyright__list__item']}>
            <a href="https://guide.cloudcasting.jp/external_service/" target="_blank" rel="noopener noreferrer">
              外部送信規律に関する公表事項
            </a>
          </li>
          <li className={style['alliance-copyright__list__item']}>
            <a href="https://guide.cloudcasting.jp/transaction/" target="_blank" rel="noopener noreferrer">
              特定商取引法に基づく表示
            </a>
          </li>
          <li className={style['alliance-copyright__list__item']}>
            <a href="https://www.bijin-co.jp/company/" target="_blank" rel="noopener noreferrer">
              企業情報
            </a>
          </li>
        </ul>
        <p className={style['alliance-copyright__text']}>&copy; BIJIN&amp;Co.</p>
      </div>
    </div>
  )
}

export default FooterAlliance
