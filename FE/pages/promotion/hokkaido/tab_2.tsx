import style from './style.module.css'

const Tab2 = ({ size }: any) => {
  return (
    <>
      <div className={size > 1024 ? `${style['tab-2']}` : `${style['tab-mobile']}`}>
        <div className={style['text-1']}>
          <div className={style['special-text']}>#</div>
          <div className={style['number-text']}>02</div>
        </div>
        <div className={style['text-2']}>北海道事業体験ツアー</div>
        <div className={style['text-3']}>
          HKKAIDO FREAKSの
          <br />
          ビジネス体験ツアーが
          <br />
          新しい出会いと可能性を生む
        </div>
        <div className={style['tab-2-text-4']}>
          <div className={style['circle-text-1']}>体験ツアー例</div>
          <div className={style['circle-text-2']}>
            ニセコ：新設観光施設への招待
            <br />
            厚真：牧場での北海道牛の試食
            <br />
            大樹：宇宙関連事業視察
            <br />
            余市：ぶどう収穫＆ワイン試飲
          </div>
        </div>
        {/* <div className={style['text-5']}>Learn more…</div> */}
      </div>
    </>
  )
}

export default Tab2
