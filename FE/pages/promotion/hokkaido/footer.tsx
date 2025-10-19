import style from './style.module.css'

const Footer = () => {
  return (
    <>
      <div className={style['footer']}>
        <div className={style['footer-image']}></div>
        <div className={style['footer-link-1']}>
          <div className={style['footer-link-text']}>運営会社</div>
          <div className={style['footer-link-text']}>株式会社バースディ</div>
          <div className={style['footer-link-text']}>札幌市中央区北５条西６丁目１−３</div>
          <div className={style['footer-link-text']}>011-302-8800</div>
        </div>
      </div>
    </>
  )
}

export default Footer
