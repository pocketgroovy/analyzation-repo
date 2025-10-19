import React, { useState } from 'react';
import style from '../../Header/headerLoginAlliance/headerLoginAlliance.module.css';
import { useRouter } from 'next/router';

const HeaderLoginAlliance = ({ alliance, client }: any) => {
  const [openClientMenu, setOpenClientMenu] = useState(false);
  const [openLogintMenu, setOpenLoginMenu] = useState(false);
  const [searchKeyword, setSearchKeyword] = useState<any>('');
  const router = useRouter();
  const onHandleSearchKeyword = () => {
    if (client?.isLogin) {
      if (searchKeyword != '' && searchKeyword != null) router.push(`/client/cast/search?word=${searchKeyword}`);
      else router.push('/client/cast/search');
    } else {
      if (searchKeyword != '' && searchKeyword != null) router.push(`/client/home/search?keyword=${searchKeyword}`);
      else router.push('/client/home/search');
    }
  };
  return (
    <header className={style['alliance-header']}>
      <div className={[style['alliance-header__inner'], style.pc].join(' ')}>
        <div className={style['alliance-header__logo']}>
          <a href="/client/top"><img src={`/uploaded/alliance/${alliance?.allianceId}/${alliance?.logoImg}`} /></a></div>
        <div className={style['alliance-header__right']}>
          <form
            className={`${style['header-searchbox']}`}
            onSubmit={onHandleSearchKeyword}
          >
            <input
              type="text"
              className={`${style['header-searchbox__input']}`}
              placeholder="キャスト検索"
              value={searchKeyword}
              onChange={(e) => setSearchKeyword(e.target.value)}
            />
            <a className={style['header-searchbox__btn']} onClick={onHandleSearchKeyword}></a>
          </form>
          <ul className={style['alliance-header__usermenu']}>
            <li className={style['alliance-header__usermenu--fav']}>
              <a href="/client/cast-confirm"><span>お気に入りリスト</span></a></li>
          </ul>
          <div className={style['alliance-header__makeoffer']}>
            <a href="/client/create/job"><span>新規オファー作成</span></a></div>
          <ul>
            <li className={[style['header-menu__item'], style['account']].join(' ')}>
              <label className={style['header-menu__account-name']} onClick={() => { setOpenLoginMenu(!openLogintMenu) }}>
                <span className={style['header-menu__account-icon']} style={{
                  backgroundImage: client?.icon != null ? `url('/uploaded/client/${client?.id}/${client?.token}/${client?.icon}')`
                    : `url('/images/FE/client/icon_noImage_register.png')`
                }} ></span>
                {client?.companyName}
              </label>
              {openLogintMenu ? <ul className={style['header-menu__drop']}>
                <li>
                  <a href="/client/edit">アカウント設定</a></li>
                <li>
                  <a href={alliance?.helpUrl} target="_blank" rel="noreferrer">ヘルプ・ご利用ガイド</a></li>
                <li>
                  <a href="/contact/">お問い合わせ</a></li>
                <li>
                  <a href="/client/notification">お知らせ</a></li>
                <li>
                  <a href="/client/logout">ログアウト</a></li>
              </ul> : null}
            </li>
          </ul>
        </div>
      </div>

      <div className={[style['alliance-header-sp__wrap'], style['sp']].join(' ')}>
        <div className={style['alliance-header-sp__logo']}>
          <a href="/client/top"><img src={`/uploaded/alliance/${alliance?.id}/${alliance?.logoImg}`} alt="" /></a></div>
        <ul className={style['alliance-header-sp__list']}>
          <li className={style['alliance-header__account']}>
            <a href="/client/edit"
              style={{
                backgroundImage: client?.icon ? `url('/uploaded/client/${client?.id}/${client?.token}/${client?.icon}')`
                  : '/images/FE/client/icon_noImage_register.png'
              }}>
            </a>
          </li>
          <li className={style['alliance-header-sp__list__item']}>
            {
              openClientMenu ? <>            <a href="javascript:void(0)" className={style['alliance-header-sp__btn']} style={{ display: 'none' }} onClick={() => { setOpenClientMenu(false) }}><img src="/images/FE/client/navi_menu.png" alt="" /></a>
                <a href="javascript:void(0)" className={style['alliance-header-sp__close']} onClick={() => { setOpenClientMenu(false) }}><img src="/images/FE/client/navi_close.png" alt="" /></a></> : <>
                <a href="javascript:void(0)" className={style['alliance-header-sp__btn']} onClick={() => { setOpenClientMenu(true) }}><img src="/images/FE/client/navi_menu.png" alt="" /></a>
                <a href="javascript:void(0)" className={style['alliance-header-sp__close']} style={{ display: 'none' }} onClick={() => { setOpenClientMenu(true) }}><img src="/images/FE/client/navi_close.png" alt="" /></a>
              </>
            }
            {openClientMenu ? <div className={style['alliance-headermenu-sp']} >
              <ul className={style['alliance-headermenu-sp__list']}>
                <li className={[style['alliance-headermenu-sp__list__item'], style['alliance-headermenu-sp__list__item--home']].join(' ')}>
                  <a href="/client/top">ホーム</a></li>
                <li className={[style['alliance-headermenu-sp__list__item'], style['alliance-headermenu-sp__list__item--offer']].join(' ')}>
                  <a href="/client/job?tab=0">オファー管理</a></li>
                <li className={[style['alliance-headermenu-sp__list__item'], style['alliance-headermenu-sp__list__item--message']].join(' ')}>
                  <a href="/client/message">メッセージ管理</a></li>
                <li className={[style['alliance-headermenu-sp__list__item'], style['alliance-headermenu-sp__list__item--cast']].join(' ')}>
                  <a href="/client/cast/search">キャスト検索</a></li>
                <li className={[style['alliance-headermenu-sp__list__item'], style['alliance-headermenu-sp__list__item--settlement']].join(' ')}>
                  <a href="/client/settlement">決済履歴</a></li>
                <li className={[style['alliance-headermenu-sp__list__item'], style['alliance-headermenu-sp__list__item--edit']].join(' ')}>
                  <a href="/client/edit">アカウント設定</a></li>
                <li className={[style['alliance-headermenu-sp__list__item'], style['alliance-headermenu-sp__list__item--fav']].join(' ')}>
                  <a href="/client/cast-confirm">お気に入りリスト</a></li>
                <li className={[style['alliance-headermenu-sp__list__item'], style['alliance-headermenu-sp__list__item--info']].join(' ')}>
                  <a href="/client/notification">お知らせ一覧</a></li>
                <li className={[style['alliance-headermenu-sp__list__item'], style['alliance-headermenu-sp__list__item--new']].join(' ')}>
                  <a href="/client/create/job">新規オファー作成</a></li>
              </ul>
              {alliance?.link2Url1 || alliance?.link2Url2 || alliance?.link2Url3 || alliance?.link2Url4 || alliance?.link2Url5 ?
                <ul className={style['alliance-headermenu-sp__link']}>
                  {alliance?.link2Url1 ? <li className={style['alliance-headermenu-sp__link__list']}>
                    <a href={alliance?.link2Url1} target="_blank" rel="noreferrer">{alliance?.link2Text1}</a></li> : <></>}
                  {alliance?.link2Url2 ? <li className={style['alliance-headermenu-sp__link__list']}>
                    <a href={alliance?.link2Url2} target="_blank" rel="noreferrer">{alliance?.link2Text2}</a></li> : <></>}
                  {alliance?.link2Url3 ? <li className={style['alliance-headermenu-sp__link__list']}>
                    <a href={alliance?.link2Url3} target="_blank" rel="noreferrer">{alliance?.link2Text3}</a></li> : <></>}
                  {alliance?.link2Url4 ? <li className={style['alliance-headermenu-sp__link__list']}>
                    <a href={alliance?.link2Url4} target="_blank" rel="noreferrer">{alliance?.link2Text4}</a></li> : <></>}
                  {alliance?.link2Url5 ? <li className={style['alliance-headermenu-sp__link__list']}>
                    <a href={alliance?.link2Url5} target="_blank" rel="noreferrer">{alliance?.link2Text5}</a></li> : <></>}
                </ul> : <></>}
              <a href="/client/logout" className={style['alliance-headermenu-sp__logout']}><span>ログアウト</span></a>
            </div> : <></>}
          </li>
        </ul>
      </div>
    </header>
  );
};

export default HeaderLoginAlliance;
