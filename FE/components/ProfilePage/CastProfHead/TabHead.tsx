import style from './style.module.css'
import Link from 'next/link'

const CastProfileHead = () => {
  return (
    <>
      <div style={{ paddingTop: '42px', backgroundColor: '#fafaf8'}} className={style['mypage-castprof-headtab']}>
        <div className={style['mypage-castprof-headtab__flex']}>
          <p className={style['mypage-castprof-headtab__text']}>公開中のプロフィールが確認できます</p>
          <p className={style['mypage-castprof-headtab__btn']}>
            <Link href="/cast/mypage" passHref>
              <button>マイページへ</button>
            </Link>
          </p>
        </div>
      </div>
    </>
  )
}

export default CastProfileHead
