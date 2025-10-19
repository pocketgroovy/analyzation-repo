import style from './style.module.css'

const Tab3 = ({ size }: any) => {
  return (
    <>
      <div className={size > 1024 ? `${style['tab-3']}` : `${style['tab-mobile']}`}>
        <div className={style['text-1']}>
          <div className={style['special-text']}>#</div>
          <div className={style['number-text']}>03</div>
        </div>
        <div className={style['text-2']}>
          Earth boat
          <br />
          オーナーシップ事業
        </div>
        <div className={style['text-3']}>
          北海道の自然を満喫できる
          <br />
          トレーラーハウス事業と
          <br />
          オーナー参加希望者をマッチング。
        </div>
        <div className={style['tab-3-text-4']}></div>
        {/* <div className={style['tab-3-text-5']}>Learn more…</div> */}
      </div>
    </>
  )
}

export default Tab3
