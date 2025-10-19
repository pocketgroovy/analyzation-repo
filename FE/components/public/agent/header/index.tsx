import React, { useEffect, useState } from 'react';
import {Link as Scroll} from "react-scroll"
import style from './header.module.css';

const Header = ({ agentCode }: { agentCode: any; }) => {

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
    <header id="header" className={[style['agency-header'], 60 <= scrollY ? null : style['agency-header--69'] ].join(' ')}>
    <h1 className={style['agency-header__logo']}><a href=""></a></h1>
    <a className={[style['agency-header__menu'], style['sp'], hbgmenuFlg ? style['pushed'] : null ].join(' ')} onClick={() => {setHbgmenuFlg(!hbgmenuFlg)}}></a>
    <div className={style['navbg']}>
      <nav className={[style['agency-header__nav'], hbgmenuFlg ? style['open'] : null ].join(' ')} >
        <p className={style['sp']}><a href={`/client/public/register/agency/form?code=${agentCode}`}>新規登録</a></p>
        <ul>
          <li className={style['agency-header__list__item']}><Scroll to="resolve-link" smooth={true} duration={500}>サービスの特徴</Scroll></li>
          <li className={style['agency-header__list__item']}><Scroll to="price-link" smooth={true} duration={500} offset={-90}>ご利用料金</Scroll></li>
          <li className={[style['agency-header__list__item'], style['sp']].join(' ')}><a href="/contact/">お問い合わせ</a></li>
        </ul>
        <p className={style['pc']}><a href={`/client/public/register/agency/form?code=${agentCode}`}>新規登録</a></p>
      </nav>
    </div>
  </header>


  );
};

export default Header;
