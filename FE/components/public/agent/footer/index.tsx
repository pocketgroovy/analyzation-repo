import React, { useEffect, useState } from 'react';
import { useRouter } from 'next/router';
import style from './footer.module.css';
import Link from 'next/link';

const Footer = () => {

  return (

    <div className={style['agency-copyright']}>
    <ul className={style['agency-copyright__list']}>
        <li className={style['agency-copyright__list__item']}><a href="/contact/" target="_blank" rel="noreferrer">お問い合わせ</a></li>
        <li className={style['agency-copyright__list__item']}><a href="https://guide.cloudcasting.jp/terms/" target="_blank" rel="noreferrer">利用規約</a></li>
        <li className={style['agency-copyright__list__item']}><a href="https://guide.cloudcasting.jp/ip/" target="_blank" rel="noreferrer">商標・特許</a></li>
        <li className={style['agency-copyright__list__item']}><a href="https://www.bijin-co.jp/company/privacypolicy.html" target="_blank" rel="noreferrer">プライバシーポリシー</a></li>
        <li className={style['agency-copyright__list__item']}><a href="https://www.bijin-co.jp/company/securitypolicy.html" target="_blank" rel="noreferrer">情報セキュリティ</a></li>
        <li className={style['agency-copyright__list__item']}><Link href="https://guide.cloudcasting.jp/external_service/"><a target="_blank" rel="noreferrer">外部送信規律に関する公表事項</a></Link></li>
        <li className={style['agency-copyright__list__item']}><a href="https://guide.cloudcasting.jp/transaction/" target="_blank" rel="noreferrer">特定商取引法に基づく表記</a></li>
        <li className={style['agency-copyright__list__item']}><a href="https://www.bijin-co.jp/company/" target="_blank" rel="noreferrer">企業情報</a></li>
    </ul>
    <p className={style['agency-copyright__pic']}><img src="/images/client/agency/footer-logo.png" width="180" height="18" /></p>
    <p className={style['agency-copyright__text']}>Copyright &copy; BIJIN&amp;Co.  All rights reserved.</p>

    </div>
  );
};

export default Footer;
