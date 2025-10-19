import React, { useState } from 'react';
import style from './headerLogin.module.css';
import { useRouter } from 'next/router';

const HeaderUnavaiable = () => {
  const [openClientMenu, setOpenClientMenu] = useState(false);
  const [openLoginMenu, setOpenLoginMenu] = useState(false);
  const [searchKeyword, setSearchKeyword] = useState<any>('');
  const router = useRouter();

  const onHandleSearchKeyword = () => {
      if (searchKeyword != '' && searchKeyword != null) router.push(`/client/home/search?keyword=${searchKeyword}`);
      else router.push('/client/home/search');
  };

  const abc = () => {
      return (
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
      )
  }
  

  return (
<>
<div className="header-bl__content">

<ul className="header-menu">
    <li className="header-menu__item person"><a href="/client/login-form">ログイン</a></li>
    <li className="header-menu__item greenbtn">
      <a href="/client/public/register">無料で新規登録</a>
      <div className="header-signup">
        <ul className="header-signup__list">
          <li className="header-signup__client"><a href="/client/public/register">企業の方はこちら</a></li>
          <li className="header-signup__cast"><a href="/cast/" target="_blank">キャストの方はこちら</a></li>
        </ul>
      </div>
    </li>
    <li className="header-menu__item fav"><a href="/client/cast-confirm"><span>お気に入りリスト</span></a></li>
    <li className="header-menu__item makeoffer"><a href="/client/create/offer"><span>新規オファー作成</span></a></li>

    <li className="header-menu__item account">
      <label className="header-menu__account-name">
        {/* <span className="header-menu__account-icon" style="background-image: url('/uploaded/client/{{header.client.id}}/{{header.client.token}}/{{header.client.icon}}')" ng-if="header.client.icon != null"></span>
        <span className="header-menu__account-icon" style="background-image: url('/images/client/icon_noImage_register.png')" ng-if="header.client.icon == null"></span> */}
        Company
      </label>
      <input type="checkbox" id="dropmenu" />
      <ul className="header-menu__drop">
        <li><a href="/client/edit">アカウント設定</a></li>
        <li><a href="https://guide.cloudcasting.jp" target="_blank" rel="noreferrer">ヘルプ・ご利用ガイド</a></li>
        <li><a href="/contact/">お問い合わせ</a></li>
        <li><a href="/client/notification">お知らせ</a></li>
        <li><a href="/client/logout">ログアウト</a></li>
      </ul>
    </li>

</ul>
</div>
</>
  );
};

export default HeaderUnavaiable;
