import Link from 'next/link'
import { openNewTab } from 'utils/myPage'
import Profile from './profile'
import style from './style.module.css'
import TopProf from './TopProf'

const CastProfLeft = ({ data }: any) => {
  return (
    <>
      <div className={style['mypage-castprof-sub']}>
        <TopProf data={data} />
        <p className={style['mypage-castprof-castindex__orange-btn']}>
          <Link href="/cast/profile/profile#setting-sns" passHref>
            <button>SNS更新</button>
          </Link>
        </p>

        {data.modelOne.logo != null && (
          <div className={style['mypage-castprof-castindex__production_logo']}>
            {data.modelOne.logo.castGenreImage == null ? (
              <img
                className={style['mypage-castprof-castindex__production_logo__image']}
                src="/images/enterprise/prod-noimage.png"
                alt=""
              />
            ) : (
              <img
                className={style['mypage-castprof-castindex__production_logo__image']}
                src={`/uploaded/castlist/${data.modelOne.logo.tagCastListId}/${data.modelOne.logo.castGenreImage}`}
                alt=""
              />
            )}
            {data.modelOne.logo.urlCode != null && (
              <span
                className={style['mypage-castprof-castindex__production_logo__link']}
                onClick={() => {
                  openNewTab(`/castlist/${data.modelOne.logo.urlCode}`)
                }}
              >
                所属キャスト一覧
              </span>
            )}
          </div>
        )}
        <Profile data={data} />
        <div className={style['mypage-castprof-castindex__orange-btn']}>
          <Link href="/cast/setting" passHref>
            <button>各種設定</button>
          </Link>
        </div>
      </div>
    </>
  )
}

export default CastProfLeft
