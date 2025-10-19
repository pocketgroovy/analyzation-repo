import Link from 'next/link'
import React from 'react'
import Button from '~/common/Button/Button'
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome'
import Router from 'next/router'
import { faSearch } from '@fortawesome/free-solid-svg-icons'

import styles from './footer-cast.module.css'


const FooterCast = () => {
  const LinkFooterCastList = [
    { content: 'ヘルプ・ご利用ガイド', href: 'https://cast-guide.cloudcasting.jp/', target: '_blank' },
    { content: 'お問い合わせ', href: '/cast/support', target: '_blank' },
    { content: '利用規約', href: 'https://guide.cloudcasting.jp/terms/', target: '_blank' },
    { content: '商標・特許', href: 'https://guide.cloudcasting.jp/ip/', target: '_blank' },
    { content: 'プライバシーポリシー', href: 'https://www.bijin-co.jp/company/privacypolicy.html', target: '_blank' },
    {
      content: '情報セキュリティポリシー',
      href: 'https://www.bijin-co.jp/company/securitypolicy.html',
      target: '_blank',
    },
    {
      content: '外部送信規律に関する公表事項',
      href: 'https://guide.cloudcasting.jp/external_service/',
      target: '_blank',
    },
    { content: '特定商取引法に基づく表示', href: 'https://guide.cloudcasting.jp/transaction/', target: '_blank' },
    { content: '企業情報', href: 'https://www.bijin-co.jp/company/', target: '_blank' },
  ]
  return (
    <div>
       
            <footer className={styles.footer}>
      <ul className={styles.linkList}>
        {LinkFooterCastList.map((item: any, index: number) => (
          <li key={index} className={styles.linkItem}>
            <Link passHref href={item.href}>
              <a target={item?.target ?? '_self'} className={styles.linkContent}>
                {item.content}
              </a>
            </Link>
          </li>
        ))}
      </ul>
      <div className={styles.footerEnd}>© BIJIN&Co.</div>
    </footer>
    </div>
   
  )
}

export default FooterCast
