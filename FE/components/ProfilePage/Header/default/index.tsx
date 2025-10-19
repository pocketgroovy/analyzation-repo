import React, { useEffect, useState } from 'react';
import { NextPage } from 'next';
import style from './header.module.css';
import Link from 'next/link';

const Header: NextPage = () => {
  const [scrollY, setScrollY] = useState(0);
  const [logouttop, setLogouttop] = useState(false);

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

      <header className={[style['logouttop-header'], style.pc].join(' ')}>
        <div className={style['logouttop-graybar']}>
          <h1 className={style['logouttop-graybar__h1']}>
            日本最大級のタレント・モデルの【仕事依頼・講師依頼サイト】クラウドキャスティング｜CLOUDCASTING
          </h1>
          <ul className={[style['logouttop-graybar__menu'], style.pc].join(' ')}>
            <li className={style['logouttop-graybar__menu__item']}>
              <a href="/about">クラウドキャスティングとは</a></li>
            <li className={style['logouttop-graybar__menu__item']}>
              <a href="/cast/" target="_blank">仕事をお探しの方はこちら</a></li>
            <li className={style['logouttop-graybar__menu__item']}>
              <a href="/production">芸能事務所の方はこちら</a></li>
            <li className={style['logouttop-graybar__menu__item']}>
              <a href="/sitemap">サイトマップ</a></li>
          </ul>
        </div>

        <div className={[style['logouttop-whitebarscroll'], scrollY <= 60 ? style['logouttop-whitebarscroll--hidden'] : null].join(' ')}>
          <div className={style['logouttop-whitebarscroll__inner']}>
            <div className={style['logouttop-whitebarscroll__logo']}>
              <a href="/">
                <p className={style['logouttop-whitebarscroll__logo__caption']}>タレント・キャスティングをカンタン、スマートに</p>
                <img src="/images/client/cc-logo.png" alt="クラウドキャスティング" />
              </a>
            </div>
            <div className={style['logouttop-whitebarscroll__rightwrap']}>
              <ul className={style['logouttop-usermenu']}>
                <li className={[style['logouttop-usermenu__item'], style['logouttop-usermenu__item--search']].join(' ')}>
                  <a href="/client/home/search">キャストを探す</a></li>
                <li className={[style['logouttop-usermenu__item'], style['logouttop-usermenu__item--contact']].join(' ')}>
                  <a href="/contact/">お問い合わせ</a></li>
                <li className={[style['logouttop-usermenu__item'], style['logouttop-usermenu__item--help']].join(' ')}>
                  <a href="https://guide.cloudcasting.jp" target="_blank" rel="noreferrer">ヘルプ</a></li>
              </ul>
              <ul className={style['logouttop-signmenu']}>
                <li className={[style['logouttop-signmenu__item'], style['logouttop-signmenu__item--signin']].join(' ')}>
                  <a href="/client/login-form">ログイン</a></li>
                <li className={[style['logouttop-signmenu__item'], style['logouttop-signmenu__item--signup']].join(' ')}>
                  <a href="/client/public/register">会員登録</a></li>
              </ul>
            </div>
          </div>
        </div>

        <div className={[scrollY <= 60 ? style['logouttop-whitebar'] : null, style['logouttop-whitebar--hidden']].join(' ')}>
          <div className={style['logouttop-whitebar__inner']}>
            <div className={style['logouttop-whitebar__logo']}>
              <a href="/">
                <p className={style['logouttop-whitebar__logo__caption']}>タレント・キャスティングをカンタン、スマートに</p>
                <img src="/images/client/cc-logo.png" alt="クラウドキャスティング" />
              </a>
            </div>
            <div className={style['logouttop-whitebar__rightwrap']}>
              <ul className={style['logouttop-usermenu']}>
                <li className={[style['logouttop-usermenu__item'], style['logouttop-usermenu__item--search']].join(' ')}>
                  <a href="/client/home/search">キャストを探す</a></li>
                <li className={[style['logouttop-usermenu__item'], style['logouttop-usermenu__item--contact']].join(' ')}>
                  <a href="/contact/">お問い合わせ</a></li>
                <li className={[style['logouttop-usermenu__item'], style['logouttop-usermenu__item--help']].join(' ')}>
                  <a href="https://guide.cloudcasting.jp" target="_blank" rel="noreferrer">ヘルプ</a></li>
              </ul>
              <ul className={style['logouttop-signmenu']}>
                <li className={[style['logouttop-signmenu__item'], style['logouttop-signmenu__item--signin']].join(' ')}>
                  <a href="/client/login-form">ログイン</a></li>
                <li className={[style['logouttop-signmenu__item'], style['logouttop-signmenu__item--signup']].join(' ')}>
                  <a href="/client/public/register">会員登録</a></li>
              </ul>
            </div>
          </div>
        </div>
      </header>

      <header className={[style['logouttop-header'], style.sp].join(' ')}>
        <div className={style['logouttop-spsignmenu']}>
          <ul className={style['logouttop-signmenu']}>
            <li className={[style['logouttop-signmenu__item'], style['logouttop-signmenu__item--signin']].join(' ')}>
              <a href="/client/login-form">ログイン</a></li>
            <li className={[style['logouttop-signmenu__item'], style['logouttop-signmenu__item--signup']].join(' ')}>
              <a href="/client/public/register">会員登録</a></li>
          </ul>
        </div>
        <div className={[style['logouttop-spheadbar'], style.sp].join(' ')}>
          <div className={style['logoutto-spheadbar__l']}>
            <p className={style['logoutto-spheadbar__caption']}>タレント・キャスティングをカンタン、スマートに</p>
            <div className={style['logouttop-spheadbar__logo']}>
              <a href="/">
                <img src="/images/client/cc-logo.png" alt="クラウドキャスティング" />
              </a>
            </div>
            <div className={[style['logouttop-hbgmenu'], style['logouttop-hbgmenu--60'], scrollY > 1 ? style['logouttop-hbgmenu--60--hidden'] : ''].join(' ')}>
              <a href="javascript:void(0)"
                className={[style['logouttop-hbgmenu__btn'], logouttop ? style['logouttop-hbgmenu__btn--pushed'] : ' '].join(' ')}
                onClick={() => { setLogouttop(!logouttop) }}></a>
              <ul className={[style['logouttop-hbgmenulist'], logouttop ? style['logouttop-hbgmenulist--open'] : ''].join(' ')}>
                <li className={[style['logouttop-hbgmenulist__item'], style['logouttop-hbgmenulist__item--gray']].join(' ')}>
                  <ul className={style['logouttop-signmenu']}>
                    <li className={[style['logouttop-signmenu__item'], style['logouttop-signmenu__item--signin']].join(' ')}>
                      <a href="/client/login-form">ログイン</a></li>
                    <li className={[style['logouttop-signmenu__item'], style['logouttop-signmenu__item--signup']].join(' ')}>
                      <a href="/client/public/register">会員登録</a></li>
                  </ul>
                </li>
                <li className={[style['logouttop-hbgmenulist__item'], style['logouttop-hbgmenulist__item--search']].join(' ')}>
                  <a href="/client/home/search"><span>キャストを探す</span></a></li>
                <li className={[style['logouttop-hbgmenulist__item'], style['logouttop-hbgmenulist__item--contact']].join(' ')}>
                  <a href="/contact/"><span>お問い合わせ</span></a></li>
                <li className={[style['logouttop-hbgmenulist__item'], style['logouttop-hbgmenulist__item--help']].join(' ')}>
                  <a href="https://guide.cloudcasting.jp" target="_blank" rel="noreferrer"><span>ヘルプ</span></a></li>
                <li className={style['logouttop-hbgmenulist__item']}>
                  <a href="/about"><span>クラウドキャスティングとは</span></a></li>
                <li className={style['logouttop-hbgmenulist__item']}>
                  <a href="/cast"><span>仕事をお探しの方はこちら</span></a></li>
                <li className={style['logouttop-hbgmenulist__item']}>
                  <a href="/production"><span>芸能事務所の方はこちら</span></a></li>
                <li className={style['logouttop-hbgmenulist__item']}>
                  <a href="/sitemap"><span>サイトマップ</span></a></li>
              </ul>
            </div>
          </div>
          <div className={style['logoutto-spheadbar__r']}>

          </div>
        </div>
        <div className={style['logouttop-spusermenu']}>
          <ul className={style['logouttop-usermenu']}>
            <li className={[style['logouttop-usermenu__item'], style['logouttop-usermenu__item--search']].join(' ')}>
              <a href="/client/home/search">キャストを探す</a></li>
            <li className={[style['logouttop-usermenu__item'], style['logouttop-usermenu__item--contact']].join(' ')}>
              <a href="/contact/">お問い合わせ</a></li>
            <li className={[style['logouttop-usermenu__item'], style['logouttop-usermenu__item--help']].join(' ')}>
              <a href="https://guide.cloudcasting.jp" target="_blank" rel="noreferrer">ヘルプ</a></li>
          </ul>
        </div>

        <div className={[style['logouttop-spscrollheader'], scrollY <= 60 ? style['logouttop-spscrollheader--hidden'] : ''].join(' ')}>
          <div className={style['logouttop-spscrollheader__l']}>
            <p className={style['logouttop-spscrollheader__caption']}>タレント・キャスティングをカンタン、スマートに</p>
            <div className={style['logouttop-spheadbar__logo']}>
              <img src="/images/client/cc-logo.png" alt="クラウドキャスティング" />
            </div>
          </div>
          <div className={style['logouttop-spscrollheader__r']}>
          </div>
          <div className={style['logouttop-hbgmenu']}>
            <a href="javascript:void(0)"
              className={[style['logouttop-hbgmenu__btn'], logouttop ? style['logouttop-hbgmenu__btn--pushed'] : ' '].join(' ')}
              onClick={() => { setLogouttop(!logouttop) }}></a>
            <ul className={[style['logouttop-hbgmenulist'], logouttop ? style['logouttop-hbgmenulist--open'] : ''].join(' ')}>
              <li className={[style['logouttop-hbgmenulist__item'], style['logouttop-hbgmenulist__item--gray']].join(' ')}>
                <ul className={style['logouttop-signmenu']}>
                  <li className={[style['logouttop-signmenu__item'], style['logouttop-signmenu__item--signin']].join(' ')}>
                    <a href="/client/login-form">ログイン</a></li>
                  <li className={[style['logouttop-signmenu__item'], style['logouttop-signmenu__item--signup']].join(' ')}>
                    <a href="/client/public/register">会員登録</a></li>
                </ul>
              </li>
              <li className={[style['logouttop-hbgmenulist__item'], style['logouttop-hbgmenulist__item--search']].join(' ')}>
                <a href="/client/home/search"><span>キャストを探す</span></a></li>
              <li className={[style['logouttop-hbgmenulist__item'], style['logouttop-hbgmenulist__item--contact']].join(' ')}>
                <a href="/contact/"><span>お問い合わせ</span></a></li>
              <li className={[style['logouttop-hbgmenulist__item'], style['logouttop-hbgmenulist__item--help']].join(' ')}>
                <a href="https://guide.cloudcasting.jp" target="_blank" rel="noreferrer"><span>ヘルプ</span></a></li>
              <li className={style['logouttop-hbgmenulist__item']}>
                <a href="/about"><span>クラウドキャスティングとは</span></a></li>
              <li className={style['logouttop-hbgmenulist__item']}>
                <a href="/cast"><span>仕事をお探しの方はこちら</span></a></li>
              <li className={style['logouttop-hbgmenulist__item']}>
                <a href="/production"><span>芸能事務所の方はこちら</span></a></li>
              <li className={style['logouttop-hbgmenulist__item']}>
                <a href="/sitemap"><span>サイトマップ</span></a></li>
            </ul>
          </div>
        </div>
      </header>
    </>

  );
};

export default Header;
