import React, { useEffect, useState } from 'react';
import style from './headerLink.module.css';
import Link from 'next/link';
import { formtSilderImageUrl, getAge, getCountry } from '../../../utils/formats';
import ShareModal from '../shareModal/Modal';
import ModalBenefitsOfLogin from '../popupBenefitsOfLogin';
import Cookies from 'js-cookie';
import { FontAwesomeIcon } from "@fortawesome/react-fontawesome"; // Import the FontAwesomeIcon component
import { faBookmark } from "@fortawesome/free-regular-svg-icons"; // import the icons you need
import TaskRequest from './taskRequest';

const HeaderLink = ({ data, active_name, showBenefits }: any) => {

  return (
    <>
      <div className={style['pubprof-headertab']} style={data.isAlliance ? { paddingTop: '57px' } : {}} id="header_links_pc">

        <TaskRequest data={data} showBenefits={showBenefits}></TaskRequest>

        <ul className={style['pubprof-headertab__list']}>
          <li className={[style['pubprof-headertab__list__item'], active_name == 'top' ? style.active : null].join(' ')}><a href={`/profile/${data.model.profileCode}`}><span>TOP</span></a></li>
          <li className={[style['pubprof-headertab__list__item'], active_name == 'skill' ? style.active : null].join(' ')} ><a href={`/profile/${data.model.profileCode}/skill`}><span>SKILL</span></a></li>
          <li className={[style['pubprof-headertab__list__item'], active_name == 'photo' ? style.active : null].join(' ')}><a href={`/profile/${data.model.profileCode}/photo`}><span>PHOTO</span></a></li>


          {data.role ?

            <li className={[style['pubprof-headertab__list__item'], active_name == 'limited' ? style.active : null].join(' ')}><a
              href={`/profile/${data.model.profileCode}/limited`}><span>LIMITED</span></a></li>
            :
            <li className={[style['pubprof-headertab__list__item'], style.lock, active_name == 'limited' ? style.active : ''].join(' ')}>
              <a href="javascript:void(0);" onClick={() => { showBenefits(true) }}><span>LIMITED</span></a>
            </li>
          }
        </ul>
      </div >
    </>

  );
};

export default HeaderLink;
