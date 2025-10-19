import style from './style.module.css'
const HeadStep = ({ step }: { step: number }) => {
  return (
    <>
      <div className={style['text']}>
        キャスティング報酬<span> シミュレーター</span>
      </div>
      <div className={style['client-breadcrumb']}>
        <ul className={style['client-breadcrumb__list']}>
          <div className={style['client-breadcrumb__list--box']}>
            <li
              className={[style['client-breadcrumb__list__item'], step === 1 && style['current'], style['basic']].join(
                ' '
              )}
            >
              <span>
                <span className={style['client-breadcrumb__list__item-number']}>1</span>
              </span>
            </li>
            <span className={[style['client-breadcrumb__list__item-title'], step === 1 && style['current']].join(' ')}>
              対象者情報
            </span>
          </div>
          <div className={style['after1']}></div>
          <div className={style['client-breadcrumb__list--box']}>
            <li
              className={[style['client-breadcrumb__list__item'], step === 2 && style['current'], style['date']].join(
                ' '
              )}
            >
              <span>
                <span className={style['client-breadcrumb__list__item-number']}>2</span>
              </span>
            </li>
            <span className={style['client-breadcrumb__list__item-title']}>お仕事の内容</span>
          </div>
          <div className={style['after2']}></div>
          <div className={style['client-breadcrumb__list--box']}>
            <li
              className={[style['client-breadcrumb__list__item'], step === 3 && style['current'], style['index']].join(
                ' '
              )}
            >
              <span>
                <span className={style['client-breadcrumb__list__item-number']}>3</span>
              </span>
            </li>
            <span className={style['client-breadcrumb__list__item-title']}>シミュレーション結果</span>
          </div>
        </ul>
      </div>
    </>
  )
}

export default HeadStep
