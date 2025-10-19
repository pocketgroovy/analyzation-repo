import style from './footer.module.css';

const PostFooter = ({ alliance }: any) => {

  return (
    <div className={[style["alliance-footer"], style["alliance-footer--login-after"]].join(' ')}>
        <div className={style["alliance-footer__inner"]}>
            <div className={style["alliance-footer__logo"]}><a href="/client/top"><img src={`/uploaded/alliance/${alliance?.allianceId}/${alliance.logoImg}`} /></a></div>
            <div className={style["alliance-footer__flex"]}>
                <ul className={[style["alliance-footer__menu"], style["alliance-footer__menu--50"]].join(' ')}>
                    <li className={[style["alliance-footer__list"], style["alliance-footer__list--50"]].join(' ')}><a href="/client/top">ホーム</a></li>
                    <li className={[style["alliance-footer__list"], style["alliance-footer__list--50"]].join(' ')}><a href="/client/job?tab=0">オファー管理</a></li>
                    <li className={[style["alliance-footer__list"], style["alliance-footer__list--50"]].join(' ')}><a href="/client/message">メッセージ管理</a></li>
                    <li className={[style["alliance-footer__list"], style["alliance-footer__list--50"]].join(' ')}><a href="/client/cast/search">キャスト検索</a></li>
                    <li className={[style["alliance-footer__list"], style["alliance-footer__list--50"]].join(' ')}><a href="/client/cast-confirm">お気に入りリスト</a></li>
                    <li className={[style["alliance-footer__list"], style["alliance-footer__list--50"]].join(' ')}><a href="/client/settlement">決済履歴</a></li>
                    <li className={[style["alliance-footer__list"], style["alliance-footer__list--50"]].join(' ')}><a href="/client/edit">アカウント情報編集</a></li>
                    <li className={[style["alliance-footer__list"], style["alliance-footer__list--50"]].join(' ')}><a href="/client/notification">お知らせ一覧</a></li>
                </ul>
                <ul className={[style["alliance-footer__menu"], style["alliance-footer__menu--white"]].join(' ')}>
                    {alliance.linkUrl1 && <li className={[style["alliance-footer__list"], style["alliance-footer__list--white"]].join(' ')}><a href={alliance.linkUrl1} rel="noreferrer" target="_blank">{alliance.linkText1}</a></li>}
                    {alliance.linkUrl2 && <li className={[style["alliance-footer__list"], style["alliance-footer__list--white"]].join(' ')}><a href={alliance.linkUrl2} rel="noreferrer" target="_blank">{alliance.linkText2}</a></li>}
                    {alliance.linkUrl3 && <li className={[style["alliance-footer__list"], style["alliance-footer__list--white"]].join(' ')}><a href={alliance.linkUrl3} rel="noreferrer" target="_blank">{alliance.linkText3}</a></li>}
                    {alliance.linkUrl4 && <li className={[style["alliance-footer__list"], style["alliance-footer__list--white"]].join(' ')}><a href={alliance.linkUrl4} rel="noreferrer" target="_blank">{alliance.linkText4}</a></li>}
                    {alliance.linkUrl5 && <li className={[style["alliance-footer__list"], style["alliance-footer__list--white"]].join(' ')}><a href={alliance.linkUrl5} rel="noreferrer" target="_blank">{alliance.linkText5}</a></li>}
                </ul>
                <ul className={[style["alliance-footer__menu"], style["alliance-footer__menu--100"]].join(' ')}>
                    {alliance.link2Url1 && <li className={[style["alliance-footer__list"], style["alliance-footer__list--100"]].join(' ')}><a href={alliance.link2Url1} rel="noreferrer" target="_blank" className={style["alliance-footer__list__icon"]}>{alliance.link2Text1}</a></li>}
                    {alliance.link2Url2 && <li className={[style["alliance-footer__list"], style["alliance-footer__list--100"]].join(' ')}><a href={alliance.link2Url2} rel="noreferrer" target="_blank" className={style["alliance-footer__list__icon"]}>{alliance.link2Text2}</a></li>}
                    {alliance.link2Url3 && <li className={[style["alliance-footer__list"], style["alliance-footer__list--100"]].join(' ')}><a href={alliance.link2Url3} rel="noreferrer" target="_blank" className={style["alliance-footer__list__icon"]}>{alliance.link2Text3}</a></li>}
                    {alliance.link2Url4 && <li className={[style["alliance-footer__list"], style["alliance-footer__list--100"]].join(' ')}><a href={alliance.link2Url4} rel="noreferrer" target="_blank" className={style["alliance-footer__list__icon"]}>{alliance.link2Text4}</a></li>}
                    {alliance.link2Url5 && <li className={[style["alliance-footer__list"], style["alliance-footer__list--100"]].join(' ')}><a href={alliance.link2Url5} rel="noreferrer" target="_blank" className={style["alliance-footer__list__icon"]}>{alliance.link2Text5}</a></li>}
                </ul>
                <ul className={[style["alliance-footer__menu"], style["alliance-footer__menu--bottom"]].join(' ')}>
                    <li className={style["alliance-footer__list--guide"]}>
                        <a href={alliance.helpUrl} target="_blank" rel="noreferrer"><span>ヘルプ・ご利用ガイド</span></a>
                    </li>
                    <li className={[style["alliance-footer__list"], style["alliance-footer__list--bottom"]].join(' ')}>
                        <a href={alliance.contactUrl} target="_blank" rel="noreferrer" className={style["alliance-footer__list__icon"]}>その他・ご要望のお問い合わせ</a>
                    </li>
                    <li className={[style["alliance-footer__list"], style["alliance-footer__list--bottom"]].join(' ')}><a href="https://guide.cloudcasting.jp/requirements/" rel="noreferrer" target="_blank" className={style["alliance-footer__list__icon"]}>サービス推奨実績</a></li>
                </ul>
            </div>
        </div>
    </div>
  );
};

export default PostFooter;
