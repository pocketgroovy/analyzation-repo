import style from './style.module.css'

const Tab1 = ({ size }: any) => {
  return (
    <>
      <div className={size > 1024 ? `${style['tab-1']}` : `${style['tab-mobile']}`}>
        <div className={style['text-1']}>
          <div className={style['special-text']}>#</div>
          <div className={style['number-text']}>01</div>
        </div>
        <div className={style['text-2']}>道内事業展開支援</div>
        <div className={size > 1024 ? `${style['text-3']}` : `${style['text-3-mobile']}`}>
          北海道フリークのビジネスリーダーが
          <br />
          アドバイザーサポートとして参画し、
          <br />
          北海道を盛り上げる事業展開をサポート！
        </div>
        <div className={style['text-4']}></div>
        {/* <div className={style['tab-1-text-5']}>Learn more…</div> */}
      </div>
    </>
  )
}

export default Tab1
