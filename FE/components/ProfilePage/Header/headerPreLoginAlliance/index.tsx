import React, { useState } from 'react';
import style from '../../alliance/common.module.css';
import { useRouter } from 'next/router';

const HeaderLogin = ({ data }: any) => {
  const [openHbgMenu, setOpenHbgMenu] = useState(false);
  const router = useRouter();
  return (
    <header className={style["alliance-header"]}>
      <div className={[style["alliance-header__inner"], style.pc].join(' ')}>
        <div className={style["alliance-header__logo"]}><a href="/"><img src={`/uploaded/alliance/${data?.allianceId}/${data?.logoImg}`} /></a></div>
        <div className={style["alliance-header__right"]}>
          <ul className={style["alliance-header__usermenu"]}>
            <li className={style["alliance-header__usermenu--contact"]}>
              <a href={`${data?.contactUrl}`}>お問い合わせ</a>
            </li>
            <li className={style["alliance-header__usermenu--help"]}>
              <a href={`${data?.helpUrl}`} target="_blank" rel="noreferrer">ヘルプ・ご利用ガイド</a>
            </li>
          </ul>
          <div className={style["alliance-header__login-form"]}><a href="/client/login-form">ログイン</a></div>
        </div>
      </div>

      <div className={[style["alliance-spscrollheader"], style.sp].join(' ')}>
        <div className={style["alliance-spscrollheader__l"]}>
          <div className={style["alliance-spheadbar__logo"]}>
            <img src={`/uploaded/alliance/${data?.allianceId}/${data?.logoImg}`} alt="" />
          </div>
        </div>
        <div className={style["alliance-spscrollheader__r"]}>
          <div className={style["alliance-header__login-form"]}><a href="/client/login-form">ログイン</a></div>
        </div>
        <div className={style["alliance-hbgmenu"]}>
          <a href="javascript:void(0)" className={[style["alliance-hbgmenu__btn"], openHbgMenu ? style["alliance-hbgmenu__btn--pushed"] : ''].join(' ')} onClick={() => { setOpenHbgMenu(!openHbgMenu) }}></a>
          <ul className={[style["alliance-hbgmenulist"], openHbgMenu ? style["alliance-hbgmenulist--open"] : ''].join(' ')}>
            <li className={[style["alliance-hbgmenulist__item"], style['alliance-hbgmenulist__item--contact']].join(' ')}>
              <a href={`${data?.contactUrl}`}><span>お問い合わせ</span></a>
            </li>
            <li className={[style["alliance-hbgmenulist__item"], style['alliance-hbgmenulist__item--help']].join(' ')}>
              <a href={`${data?.helpUrl}`} target="_blank" rel="noreferrer"><span>ヘルプ</span></a>
            </li>
            <li className={style["alliance-hbgmenulist__item"]}><a href="/about"><span>クラウドキャスティングとは</span></a></li>
          </ul>
        </div>
      </div>
    </header>
  );
};

export default HeaderLogin;
