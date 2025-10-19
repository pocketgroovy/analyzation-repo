import React, { useEffect, useState } from 'react';
import { NextPage } from 'next';
import style from './header.module.css';
import Link from 'next/link';
import Image from 'next/image';

const Header: NextPage = () => {
  const [scrollY, setScrollY] = useState(0);
  const [hbgmenuFlg, setHbgmenuFlg] = useState(false);

  useEffect(() => {
    const handleScroll = () => {
      setScrollY(window.scrollY);
    };
    handleScroll();
    window.addEventListener('scroll', handleScroll);
    return () => {
      window.removeEventListener('scroll', handleScroll);
    };
  }, []);

  return (
    <>

<header className={style['pc']}>
  <div className={style['pre-login-top-graybar']}>
    <div className={style['pre-login-top-graybar__inner']}>
      <h1 className={style['pre-login-top-graybar__h1']}>
        CM制作やイベント、インフルエンサーマーケティングに｜タレント・モデルへのお仕事依頼｜クラウドキャスティング
      </h1>
      <ul className={[style['pre-login-top-graybar__menu'], style.pc].join(' ')}>
        <li className={style['pre-login-top-graybar__menu__item']}><a href="/about">クラウドキャスティングとは</a></li>
        <li className={style['pre-login-top-graybar__menu__item']}><a href="/cast/" target="_blank" rel="noreferrer">キャスト登録はこちら</a></li>
        <li className={style['pre-login-top-graybar__menu__item']}><a href="/production">芸能事務所の方はこちら</a></li>
      </ul>
    </div>
  </div>

  <div className={[style['pre-login-top-whitebarscroll'], 60 <= scrollY ? null : style['pre-login-top-whitebarscroll--hidden'] ].join(' ')}>
    <div className={style['pre-login-top-whitebarscroll__inner']}>
      <div className={style['pre-login-top-whitebarscroll__logo']}>
        <a href="/">
          <Image src="/images/client/cc-logo-b.svg" alt="クラウドキャスティング" width="180" height="18" />
        </a>
      </div>
      <div className={style['pre-login-top-whitebarscroll__rightwrap']}>
        <ul className={style['pre-login-top-usermenu']}>
          <li className={style['pre-login-top-usermenu__item']}><a href="/client/home/search">キャスト検索</a></li>
          <li className={style['pre-login-top-usermenu__item']}><a href="/contact/">お問い合わせ</a></li>
          <li className={style['pre-login-top-usermenu__item']}><a href="/client/login-form">ログイン</a></li>
        </ul>
        <ul className={style['pre-login-top-signmenu']}>
          <li className={[style['pre-login-top-signmenu__item'], style['pre-login-top-signmenu__item--signup']].join(' ')}><a href="/client/public/register">新規登録</a></li>
        </ul>
      </div>
    </div>
  </div>

  <div className={[style['pre-login-top-whitebar'], style['pre-login-top-whitebar--hidden']].join(' ')}>
    <div className={style['pre-login-top-whitebar__inner']}>
      <div className={style['pre-login-top-whitebar__logo']}>
        <a href="/">
          <Image src="/images/logouttop/cc-logo.svg" alt="クラウドキャスティング" width="240" height="24" />
        </a>
      </div>
      <div className={style['pre-login-top-whitebar__rightwrap']}>
        <ul className={style['pre-login-top-usermenu']}>
          <li className={style['pre-login-top-usermenu__item']}><a href="/client/home/search">キャスト検索</a></li>
          <li className={style['pre-login-top-usermenu__item']}><a href="/contact/">お問い合わせ</a></li>
          <li className={style['pre-login-top-usermenu__item']}><a href="/client/login-form">ログイン</a></li>
        </ul>
        <ul className={style['pre-login-top-signmenu']}>
          <li className={[style['pre-login-top-signmenu__item'], style['pre-login-top-signmenu__item--signup']].join(' ')}><a href="/client/public/register">新規登録</a></li>
        </ul>
      </div>
    </div>
  </div>
</header>

<header className={style['sp']}>
  <div className={[style['pre-login-top-spscrollheader'], style['pre-login-top-spscrollheader--hidden']].join(' ')}>
    <div className={style['pre-login-top-spheadbar__logo']}>
      <Image src="/images/logouttop/cc-logo.svg" alt="クラウドキャスティング" width="240" height="24" />
    </div>
    <div className={style['pre-login-top-hbgmenu']}>
      <a onClick={() => {setHbgmenuFlg(!hbgmenuFlg)}} className={[style['pre-login-top-hbgmenu__btn'], hbgmenuFlg ? style['pre-login-top-hbgmenu__btn--pushed'] : null ].join(' ')}></a>
      <ul className={[style['pre-login-top-hbgmenulist'], hbgmenuFlg ? style['pre-login-top-hbgmenulist--open'] : null ].join(' ')}>
        <li className={[style['pre-login-top-hbgmenulist__item'], style['pre-login-top-hbgmenulist__item--gray']].join(' ')}>
          <ul className={style['pre-login-top-signmenu']}>
            <li className={style['pre-login-top-signmenu__item']}><a href="/client/login-form">ログイン</a></li>
            <li className={style['pre-login-top-signmenu__item']}><a href="/client/public/register">新規登録</a></li>
          </ul>
        </li>
        <li className={style['pre-login-top-hbgmenulist__item']}><a href="/client/home/search"><span>キャスト検索</span></a></li>
        <li className={style['pre-login-top-hbgmenulist__item']}><a href="/contact/"><span>お問い合わせ</span></a></li>
        <li className={style['pre-login-top-hbgmenulist__item']}><a href="https://guide.cloudcasting.jp" target="_blank" rel="noreferrer"><span>ヘルプ・ご利用ガイド</span></a></li>
        <li className={style['pre-login-top-hbgmenulist__item']}><a href="/about"><span>クラウドキャスティングとは</span></a></li>
        <li className={style['pre-login-top-hbgmenulist__item']}><a href="/cast"><span>キャストとして登録する方はこちら</span></a></li>
        <li className={style['pre-login-top-hbgmenulist__item']}><a href="/production"><span>芸能事務所の方はこちら</span></a></li>
      </ul>
    </div>
  </div>
</header>
    </>

  );
};

export default Header;
