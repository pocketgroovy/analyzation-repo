import Link from 'next/link';
import CastSkill from './CastSkill';
import style from './style.module.css';

const TabSkill = ({data}: any) => {
  return (
    <>
      <div className={style['mypage-castprof-wrap']}>
        <div className={style['mypage-castprof-btnflex']}>
          <h2 className={style['mypage-castprof-lv2h']}>SKILL</h2>
          <p className={style['mypage-castprof-orange-btn']}>
            <Link href="/cast/skilllist">
              <button className={style['btn_orange']}>スキル設定</button>
            </Link>
          </p>
        </div>
        {data?.registCnt > 0 ? (
          <CastSkill data={data} isExtendInfo />
        ) : (
          <div className={style['mypage-castprof-skillsetzero']}>
            <p className={style['mypage-castprof-skillsetzero__text']}>登録はまだありません</p>
            <p className={`${style['mypage-castprof-orange-btn']} ${style['mypage-castprof-orange-btn--center']}`}>
              <Link href="/cast/skilllist">
                <a className={style['btn_orange']}>スキル設定</a>
              </Link>
            </p>
            <div className={style['mypage-castprof-skillsetzero__comment']}>
              <p className={style['mypage-castprof-skillsetzero__comment__title']}>「スキル設定」とは？</p>
              <p className={style['mypage-castprof-skillsetzero__comment__text']}>
                あなたがどんなオファーを受けることができるか？をアピールすることができます。
                <br />
                「これまでの実績」や「参考報酬」を提示いただくことで、よりスムーズに指名オファーを受付けることができます。
              </p>
            </div>
          </div>
        )}
      </div>
    </>
  );
};

export default TabSkill;
