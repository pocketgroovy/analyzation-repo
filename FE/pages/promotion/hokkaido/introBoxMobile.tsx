import style from './mobileStyle.module.css'

const IntroBoxMobile = () => {
  return (
    <>
      <div className={style['intro-box']}>
        <div className={style['intro-content-1']}></div>
        <div className={style['intro-content-2']}></div>
        <div className={style['intro-content-3']}>Natural Assets</div>
        <div className={style['intro-content-4']}>
          <span className={style['content-4-text']}>
            北海道には、日本だけでなく世界中を魅了することができる
            <br />
            自然・文化・食材・観光などの広大な資産が多く眠っています。
            <br />
            各界のリーダーたちを筆頭にした組織“北海道フリークス”が
            <br />
            さまざまな形で、北海道の産業、資産と全国をつないでいくことで、
            <br />
            ビジネス・文化・人あらゆる面で、新たな可能性を広げていきます。
          </span>
        </div>
        <div className={style['intro-content-5']}></div>
      </div>
    </>
  )
}

export default IntroBoxMobile
