import React, { useEffect, useRef, useState } from 'react';
import style from './modalShare.module.css';
import { useRouter } from 'next/router';
import { formatShareUrl } from '../../../utils/formats';
import Link from 'next/link';
const FACEBOOK = 'FACEBOOK';
const TWITTER = 'TWITTER';
const LINE = 'LINE';
// @ts-ignore
const ModalShare = ({ onClose }) => {
  const router = useRouter();

  const handleCloseClick = (e: any) => {
    e.preventDefault();
    onClose();
  };

  const createUrlShare: any = (social: string) => {
    return formatShareUrl(router.asPath, social);
  };

  return (
    <div className={`${style['modal-content']} `} id="profile_share_modal">
      <div className={style['profile-modal']} id="modal-main">
        <a href="#" onClick={handleCloseClick} className={style['pubprof-modal__close']}></a>
        <div className={style['profile-modal__item']}>SHARE</div>
        <div className={style['profile-modal-sns']}>
          <div className={style['profile-modal-sns__twitter']}>
            <img src="/images/client/sns/twitter.png" />
            <Link href={createUrlShare(TWITTER)}>
              <a className={style['profile-modal-sns__twitter--item']}>Twitterでシェア</a>
            </Link>
          </div>
          <div className={style['profile-modal-sns__facebook']}>
            <img src="/images/client/sns/fb.png" />
            <Link href={createUrlShare(FACEBOOK)}>
              <a className={style['profile-modal-sns__facebook--item']}>Facebookでシェア</a>
            </Link>
          </div>
          <div className={style['profile-modal-sns__line']}>
            <img src="/images/client/sns/line.png" />
            <Link href={createUrlShare(FACEBOOK)}>
              <a className={style['profile-modal-sns__line--item']}>Lineでシェア</a>
            </Link>
          </div>
          <div className={style['profile-modal-sns__QR']}>
            <img src="/images/client/sns/qr.png" />
            <a className={style['profile-modal-sns__QR--item']}  onClick={handleCloseClick}>
              QRコードを表示
            </a>
          </div>
        </div>
        <div className={style['profile-modal__bottom']}>
          <a className={style['profile-modal__bottom--close']} onClick={handleCloseClick}>
            閉じる
          </a>
        </div>
      </div>
    </div>
  );
};

export default ModalShare;
