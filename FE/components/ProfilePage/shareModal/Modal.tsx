import React, { useEffect, useRef, useState } from 'react';
import style from './modalShare.module.css';

const ShareModal = ({ show, onClose, model }: any) => {
  return <>
    <div id="shareModal" className={[style['modal'], style[show ? 'openmodal' : 'closemodal']].join(' ')} >

      <div className={`${style[show ? 'modal-content' : 'modal-content-out']} `}>
        <div className={`${style['block']} `} >
          <div className={`${style['profile-modal']} `} id="modal-main">
            <a href="javascript:void(0);" className={`${style['modal-close']} `} onClick={() => onClose()}></a>
            <div className={`${style['profile-modal__item']} `}>SHARE</div>
            <div className={`${style['profile-modal-sns']} `}>
              <div className={`${style['profile-modal-sns__twitter']} `}>
                <img src="/images/client/sns/twitter.png" />
                <a href={`https://twitter.com/share?url=https://cloudcasting.jp/profile/${model?.profileCode}`} className={`${style['profile-modal-sns__twitter--item']} `} target="_blank" rel="noreferrer">Twitterでシェア</a>
              </div>
              <div className={`${style['profile-modal-sns__facebook']} `}>
                <img src="/images/client/sns/fb.png" />
                <a href={`https://www.facebook.com/sharer/sharer.php?u=https://cloudcasting.jp/profile/${model?.profileCode}`} className={`${style['profile-modal-sns__facebook--item']} `}>Facebookでシェア</a>
              </div>
              <div className={`${style['profile-modal-sns__line']} `}>
                <img src="/images/client/sns/line.png" />
                <a href={`http://line.me/R/msg/text/?${model?.name}%20%2d%20CLOUDCASTING%0d%0ahttps://cloudcasting.jp/profile/${model?.profileCode}`} className={`${style['profile-modal-sns__line--item']} `}>Lineでシェア</a>
              </div>
              <div className={`${style['profile-modal-sns__QR']} `}>
                <img src="/images/client/sns/qr.png" />
                <a href="javascript:void(0);" className={`${style['profile-modal-sns__QR--item']} `} onClick={() => { onClose() }}>QRコードを表示</a>
              </div>
            </div>
            <div className={`${style['profile-modal__bottom']} `}>
              <a href="javascript:void(0);" className={`${style['profile-modal__bottom--close']} `} onClick={() => onClose()}>閉じる</a>
            </div>
          </div>
        </div>
      </div>
    </div>
  </>
};


export default ShareModal;
