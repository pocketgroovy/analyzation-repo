import React, { useState, useEffect } from 'react';
import style from './headerLogin.module.css';
import { useRouter } from 'next/router';

const PostHeader = ({ data, client, isShowIconGuide }: { data: any; client: any; isShowIconGuide?: boolean }) => {
  const [openClientMenu, setOpenClientMenu] = useState(false);
  const [openLoginMenu, setOpenLoginMenu] = useState(false);
  const [searchKeyword, setSearchKeyword] = useState<any>('');
  const router = useRouter();

  useEffect(() => {
    if(!client){
      router.push('/client/login-form');
    }
  }, [])

  const onHandleSearchKeyword = () => {
    if (data?.isLogin) {
      if (searchKeyword != '' && searchKeyword != null) router.push(`/client/cast/search?word=${searchKeyword}`);
      else router.push('/client/cast/search');
    } else {
      if (searchKeyword != '' && searchKeyword != null) router.push(`/client/home/search?keyword=${searchKeyword}`);
      else router.push('/client/home/search');
    }
  };
  
  if(!client){
    return null
  }
  return (
    <>
      <header className={[style['logouttop-header'], style['pc']].join(' ')}>

        <div className={style['top-header-fixed__wrap']}>
          <h1 className={style['top-header-fixed__wrap__logo']}>
            <a href="/client/top">
              <img src="/images/client/after201909/beforelogin/logo.png" alt="クラウドキャスティング" className={style['logo_normal']} />
            </a>
          </h1>
          <ul className={style['header-menu']}>

            {!data ? <div>
              <li className={[style['header-menu__item'], style['person']].join(' ')}>
                <a href="/client/login-form">ログイン</a></li>
              <li className={[style['header-menu__item'], style['greenbtn']].join(' ')}>
                <a href="/client/public/register">無料で新規登録</a>
                <div className={style['header-signup']}>
                  <ul className={style['header-signup__list']}>
                    <li className={style['header-signup__client']}>
                      <a href="/client/public/register">企業の方はこちら</a></li>
                    <li className={style['header-signup__cast']}>
                      <a href="/cast/" target="_blank" rel="noreferrer">キャストの方はこちら</a></li>
                  </ul>
                </div>
              </li>
            </div> : <></>}

            <div
              className={`${style['header-searchbox']}`}
            >
              <input
                type="text"
                className={`${style['header-searchbox__input']}`}
                placeholder="キャスト検索"
                value={searchKeyword}
                onChange={(e) => setSearchKeyword(e.target.value)}
                onKeyPress={event => {
                  if (event.key === 'Enter') {
                    onHandleSearchKeyword()
                  }
                }}
              />
              <a className={style['header-searchbox__btn']} onClick={onHandleSearchKeyword}></a>
            </div>

            <ul className={style['header-menu']}>
              <li className={[style['header-menu__item'], style['fav']].join(' ')}>
                <a href="/client/cast-confirm"><span>お気に入りリスト</span></a></li>
              <li className={[style['header-menu__item'], style['makeoffer']].join(' ')}>
                <a href="/client/create/job"><span>新規オファー作成</span></a></li>
              <li className={[style['header-menu__item'], style['account']].join(' ')}>
                <label className={style['header-menu__account-name']} onClick={() => {setOpenLoginMenu(!openLoginMenu) }}>
                  <span className={style['header-menu__account-icon']} style={{ backgroundImage: client?.icon ? `url('/uploaded/client/${client?.id}/${client?.token}/${client?.icon}')` : "url('/images/client/icon_noImage_register.png')" }}></span>
                  {client?.companyName}
                </label>
                {openLoginMenu ? <ul className={style['header-menu__drop']}>
                  <li>
                    <a href="/client/edit">アカウント設定</a></li>
                  <li>
                    <a href="https://guide.cloudcasting.jp" target="_blank" rel="noreferrer">ヘルプ・ご利用ガイド</a></li>
                  <li>
                    <a href="/contact/">お問い合わせ</a></li>
                  <li>
                    <a href="/client/notification">お知らせ</a></li>
                  <li>
                    <a href="/client/logout">ログアウト</a></li>
                </ul> : null}
              </li>
            </ul>
          </ul>
        </div>
      </header>

      <div className={[style['logouttop-header-margin'], style['sp']].join(' ')}>
        <header className={[style['logouttop-header'], style.sp, style.fixed].join(' ')}>
          <div className={style['top-headerbar-sp__wrap']}>
            <div className={style['top-headerbar-sp__logo']}>
              <a href="/client/top"><img src="/images/client/logo_gray_284x28.png" alt="" /></a></div>
            <ul className={style['top-headerbar-sp__list']}>
              {isShowIconGuide && 
                <li className={style['top-headerbar-sp__list__item']}>
                  <a href="https://guide.cloudcasting.jp/"><img style={{opacity: 0.5}} src="/images/client/newly.png" alt="" /></a>
                </li>
              }
              <li className={style['top-headerbar-sp__list__item']}>
                <a href="/client/message"><img src="/images/client/navi_message.png" alt="" /></a></li>
              <li className={style['top-headerbar-sp__list__item']}>
                <a href="/client/job?tab=0"><img src="/images/client/navi_offer.png" alt="" /></a></li>
              <li className={style['top-headerbar-sp__list__item']}>
                {openClientMenu ?
                  <>
                    <a href="javascript:void(0)" className={style['top-headerbar-sp__btn']} style={{ display: 'none' }} onClick={() => { setOpenClientMenu(true) }}><img src="/images/client/navi_menu.png" alt="" /></a>
                    <a href="javascript:void(0)" className={style['top-headerbar-sp__close']} onClick={() => { setOpenClientMenu(false) }}><img src="/images/client/navi_close.png" alt="" /></a>
                    <div className={style['top-headermenu-sp']}>
                      <ul className={style['top-headermenu-sp__list']}>
                        <li className={[style['top-headermenu-sp__list__item'], style['home']].join(' ')}>
                          <a href="/client/top">ホーム</a></li>
                        <li className={[style['top-headermenu-sp__list__item'], style['offer']].join(' ')}>
                          <a href="/client/job?tab=0">オファー管理</a></li>
                        <li className={[style['top-headermenu-sp__list__item'], style['message']].join(' ')}>
                          <a href="/client/message">メッセージ管理</a></li>
                        <li className={[style['top-headermenu-sp__list__item'], style['cast']].join(' ')}>
                          <a href="/client/cast/search">キャスト検索</a></li>
                        <li className={[style['top-headermenu-sp__list__item'], style['settlement']].join(' ')}>
                          <a href="/client/settlement">決済履歴</a></li>
                        <li className={[style['top-headermenu-sp__list__item'], style['edit']].join(' ')}>
                          <a href="/client/edit">アカウント設定</a></li>
                      </ul>
                      <a href="/client/cast-confirm" className={style['top-headermenu-sp__fav']}><span>お気に入りリスト</span></a>
                      <a href="/client/create/job" className={style['top-headermenu-sp__makeoffer']}><span>新規オファー作成</span></a>
                      <a href="/client/logout" className={style['top-headermenu-sp__logout']}><span>ログアウト</span></a>
                    </div> </> :
                  <> <a href="javascript:void(0)" className={style['top-headerbar-sp__btn']} onClick={() => { setOpenClientMenu(true) }}><img src="/images/client/navi_menu.png" alt="" /></a>
                    <a href="javascript:void(0)" className={style['top-headerbar-sp__close']} style={{ display: 'none' }} onClick={() => { setOpenClientMenu(true) }}><img src="/images/client/navi_close.png" alt="" /></a></>}

              </li>
            </ul>
          </div>
        </header>

      </div>
    </>
  );
};

export default PostHeader;
