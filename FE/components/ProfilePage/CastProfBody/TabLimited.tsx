import Image from 'next/image'
import Link from 'next/link'
import { getEvaluationClass, productionCheck } from 'utils/myPage'
import style from './style.module.css'

const TabLimited = ({data}: any) => {
  return (
    <>
      <div className={style['mypage-castprof-main']}>
        <div className={style['mypage-castprof-wrap']}>
          <h2 className={style['mypage-castprof-lv2h']}>クライアントからの評価</h2>
          <div className={style['mypage-castprof-score']}>
            <div className={style['mypage-castprof-score__rate']}>
              <Image width={36} height={36}
                src="/images/model/icon_score.png"
                alt="スコア"
              />
              &nbsp;&nbsp;&nbsp;&nbsp;
              <span
                className={[style['mypage-castprof-score__rate__star'], style[getEvaluationClass(data.modelOne)]].join(' ')}
              ></span>
            </div>
            {!data.modelOne.averageEvaluation && <p className={style['mypage-castprof-score__text']}>
              ※出演後クライアントからの評価により<span className={style['star']}>★</span>が付きます
            </p>}
          </div>

          <div className={style['mypage-castprof-btnflex']}>
            <h2 className={style['mypage-castprof-lv2h']}>限定情報</h2>
            <p className={style['mypage-castprof-orange-btn']}>
              <Link href="/cast/profile/profile#setting-limited"><button>限定情報の編集</button></Link>
            </p>
          </div>

          <div className={style['mypage-castprof-limited']}>
            <p className={style['mypage-castprof-limited__text']}>
              ※限定情報は、クラウドキャスティングに登録する事業者のみに公開されます
            </p>
            <ul className={style['mypage-castprof-limited__list']}>
              <li className={style['mypage-castprof-limited__list__item']}>
                <div className={style['mypage-castprof-limited__th']}>未婚・既婚：</div>
                {data.modelOne.hasMarriage !== null ? <div className={style['mypage-castprof-limited__td']}>
                  {data.modelOne.hasMarriage ? '既婚' : '未婚'}
                </div> :
                <div className={style['mypage-castprof-limited__td']}>
                  ---
                </div>}
              </li>
              <li className={style['mypage-castprof-limited__list__item']}>
                <div className={style['mypage-castprof-limited__th']}>子供：</div>
                {data.modelOne.hasChild !== null ? <div className={style['mypage-castprof-limited__td']}>
                  {data.modelOne.hasChild ? 'あり' : 'なし'}
                </div> :
                <div className={style['mypage-castprof-limited__td']}>
                  ---
                </div>}
              </li>
              <li className={style['mypage-castprof-limited__list__item']}>
                <div className={style['mypage-castprof-limited__th']}>体重：</div>
                {data.modelOne.weight ? <div className={style['mypage-castprof-limited__td']}>
                  {data.modelOne.weight}kg
                </div> :
                <div className={style['mypage-castprof-limited__td']}>
                  --- kg
                </div>}
              </li>
              <li className={style['mypage-castprof-limited__list__item']}>
                <div className={style['mypage-castprof-limited__th']}>スリーサイズ：</div>
                <div className={style['mypage-castprof-limited__td']}>
                  <span>B {data.modelOne.bust > 0 ? data.modelOne.bust : "--- "}cm </span>
                  <span>W {data.modelOne.waist > 0 ? data.modelOne.waist : "--- "}cm </span>
                  <span>H {data.modelOne.hip > 0 ? data.modelOne.hip : "--- "}cm</span>
                </div>
              </li>
              <li className={style['mypage-castprof-limited__list__item']}>
                <div className={style['mypage-castprof-limited__th']}>靴のサイズ：</div>
                {data.modelOne.shoeSize ? <div className={style['mypage-castprof-limited__td']}>
                  {data.modelOne.shoeSize}cm
                </div> :
                <div className={style['mypage-castprof-limited__td']}>
                  --- cm
                </div>}
              </li>
              <li className={style['mypage-castprof-limited__list__item']}>
                <div className={style['mypage-castprof-limited__th']}>所属プロダクション：</div>
                <div className={style['mypage-castprof-limited__td']}>{productionCheck(data.modelOne.productionAffiliation, data)}</div>
              </li>
            </ul>
          </div>
        </div>
      </div>
    </>
  )
}

export default TabLimited
