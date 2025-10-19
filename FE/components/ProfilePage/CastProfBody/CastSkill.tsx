import Link from 'next/link'
import nl2br from 'react-nl2br'
import { formatCurrency } from 'utils/formats'
import { openNewTab, whichGenreName } from 'utils/myPage'
import style from './style.module.css'

const CastSkill = ({ data, isExtendInfo }: any) => {
  return (
    <>
      <ul className={style['mypage-castprof-skillset']}>
        {data?.skill?.map((item: any, index: number) => (
          <li key={index} className={style['mypage-castprof-skillset__item']}>
            <div className={style['mypage-castprof-skillset__label']}>
              <span>{whichGenreName(item.skillGenreId, data)}</span>
            </div>
            <p className={style['mypage-castprof-skillset__title']}>{item.title}</p>
            <div className={style['mypage-castprof-skillset-table']}>
              <div className={style['mypage-castprof-skillset-table__row']}>
                <p className={style['mypage-castprof-skillset-table__th']}>参考報酬</p>
                <p className={style['mypage-castprof-skillset-table__td']}>
                  {item.referencePrice > 0 ? formatCurrency(item.referencePrice) + '円〜' : 0}
                </p>
              </div>
              <div className={style['mypage-castprof-skillset-table__row']}>
                <p className={style['mypage-castprof-skillset-table__th']}>内容</p>
                <p className={`${style['mypage-castprof-skillset-table__td']} ${style['noborder']}`}>
                  {nl2br(item.detail)}
                </p>
              </div>
              {isExtendInfo && (
                <>
                  <div className={style['mypage-castprof-skillset-table__row']}>
                    <p className={style['mypage-castprof-skillset-table__th']}>期間</p>
                    <p className={style['mypage-castprof-skillset-table__td']}>{item.period}</p>
                  </div>
                  <div className={style['mypage-castprof-skillset-table__row']}>
                    <p className={style['mypage-castprof-skillset-table__th']}>実績</p>
                    <p className={style['mypage-castprof-skillset-table__td']}>
                      {item.achivementUrl !== null && item.achivementUrl != '' && (
                        <span
                          onClick={() => {
                            openNewTab(`${item.achivementUrl}`)
                          }}
                        >
                          【詳細を見る】
                        </span>
                      )}
                    </p>
                  </div>
                  <div className={style['mypage-castprof-skillset-table__row']}>
                    <p className={style['mypage-castprof-skillset-table__th']}>注意事項</p>
                    <p className={`${style['mypage-castprof-skillset-table__td']} ${style['noborder']}`}>
                      {nl2br(item.caution)}
                    </p>
                  </div>
                </>
              )}
            </div>
          </li>
        ))}
      </ul>
    </>
  )
}

export default CastSkill
