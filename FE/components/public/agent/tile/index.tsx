import React, { useEffect, useState } from 'react';
import tilecss from './tile.module.css';
import { Link as Scroll } from 'react-scroll';

const Tile = ({ agentCode }: { agentCode: any; }) => {


  let [scrollY, setScrollY] = useState(0);
  let [flg, setflg] = useState(false);

  useEffect(() => {

  
    const handleScroll = () => {
      window.scrollY <= scrollY ? setflg(true) : setflg(false);
      scrollY = window.scrollY;
      setScrollY(scrollY)
    };
  

    handleScroll();
    window.addEventListener('scroll', handleScroll);
    return () => {
    };
  }, []);


  const scrollToTop = () => {
    window.scrollTo({
      top: 0,
      behavior: 'smooth'
    });
  };

  return (
    <div>
		<div className={[tilecss['logouttop-side-area'], tilecss['pc'], 0 < scrollY ? null : tilecss['hidden']].join(' ')}>
			<div className={tilecss['logouttop-r-banner']}>
				<p className={[tilecss['logouttop-side-btn'], tilecss['logouttop-side-btn--yellow']].join(' ')}><a href={`/client/public/register/agency/form?code=${agentCode}`}>新規登録</a></p>
				<p className={[tilecss['logouttop-side-btn'], tilecss['logouttop-side-btn--green']].join(' ')}><a href="/contact/">お問い合わせ</a></p>
			</div>
      <p className={tilecss['logouttop__gototop']}><Scroll to="top" smooth={true} duration={500} offset={-130}></Scroll></p>
		</div>

		<div className={[tilecss['logouttop-side-area'], tilecss['sp'], 0 < scrollY ? null : tilecss['hidden']].join(' ')}>
      <p className={tilecss['logouttop__gototop']}><Scroll to="top" smooth={true} duration={500} offset={-130}></Scroll></p>
		</div>
		<div className={[tilecss['logouttop-r-banner'], tilecss['foot_fix_btn'], tilecss['sp'], flg ? null : tilecss['js_hide']].join(' ')}>
    <p className={[tilecss['logouttop-side-btn'], tilecss['logouttop-side-btn--yellow']].join(' ')}><a href={`/client/public/register/agency/form?code=${agentCode}`}>新規登録</a></p>
    <p className={[tilecss['logouttop-side-btn'], tilecss['logouttop-side-btn--green']].join(' ')}><a href="/contact/">お問い合わせ</a></p>
  </div>
  </div>
  );
};

export default Tile;
