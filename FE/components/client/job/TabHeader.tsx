import { useState } from 'react';
import OfferHead from './OfferHead';
import style from './style.module.css';

const TabHeader = ({ onChange, data }: any) => {
  const [active, setActive] = useState(1);
  const handleChangeTab = (value: number) => {
    setActive(value);
    onChange(value);
  };
  return (
    <>
      <div className={`${style['head-menu']}`} style={{ margin: '6rem 0 0 10.25rem', padding: '0 1.5rem 0 0', backgroundColor: '#f6f6f9' }}>
        <div className={[style['menu'], style['pc']].join(' ')}>
          <a href='/client/job?tab=0' onClick={()=>handleChangeTab(1)} className={`${style["menu_item"]} ${style[active === 1 ? "current" : ""]}`}>
            すべて（<span className={style['menu_num']}>{data.counts.allCount}</span>）
          </a>
          <a href='/client/job?tab=1' onClick={()=>setActive(2)} className={`${style["menu_item"]} ${style[active === 2 ? "current" : ""]}`}>
            審査（<span className={style['menu_num']}>{data.counts.examinationCount}</span>）
          </a>
          <a href='/client/job?tab=2' onClick={()=>setActive(3)} className={`${style["menu_item"]} ${style[active === 3 ? "current" : ""]}`}>
            掲載中（<span className={style['menu_num']}>{data.counts.wantedCount}</span>）
          </a>
          <a href='/client/job?tab=3' onClick={()=>setActive(4)} className={`${style["menu_item"]} ${style[active === 4 ? "current" : ""]}`}>
            掲載終了（<span className={style['menu_num']}>{data.counts.postExitCount}</span>）
          </a>
          <a href='/client/job?tab=4' onClick={()=>setActive(5)} className={`${style["menu_item"]} ${style[active === 5 ? "current" : ""]}`}>
            終了（<span className={style['menu_num']}>{data.counts.endCount}</span>）
          </a>
        </div>
        <OfferHead data={data} />
      </div>
    </>
  );
};

export default TabHeader;
