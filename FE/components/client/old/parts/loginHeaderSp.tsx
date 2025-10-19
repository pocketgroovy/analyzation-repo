import style from '../../../ProfilePage/Header/headerLoginClient/headerLogin.module.css'
import React, { useState } from 'react';
const LoginHeaderSP = () => {
    const [openClientMenu, setOpenClientMenu] = useState(false);
    return (
        <>
            <div id="login-header-sp">

                <div className={[style["headerbar-sp"], style.sp, style.max1024].join(' ')} >
                    <div className={[style["headerbar-sp__logo"], style.max1024].join(' ')}>
                        <a href="/client/top">
                            <img src="/images/client/logo_gray_142x14.png" srcSet="/images/client/logo_gray_142x14.png 1x,/images/client/logo_gray_284x28.png 2x" width="142" height="14" alt="クラウドキャスティング" />
                        </a>
                    </div>
                    <ul className={style["headerbar-sp__list max1024"]}>
                        <li className={style['headerbar-sp__list__item']}>
                            <a href="/client/message"><img src="/images/client/navi_message.png" width="18" height="20" alt="メッセージ管理" /></a></li>
                        <li className={style['headerbar-sp__list__item']}>
                            <a href="/client/job?tab=0"><img src="/images/client/navi_offer.png" width="18" height="14" alt="オファー管理" /></a></li>
                        <li className={style['headerbar-sp__list__item']}>

                            {openClientMenu ? <><a href="javascript:void(0)" className={style['headerbar-sp__btn']} style={{ display: 'none' }} onClick={() => { setOpenClientMenu(!openClientMenu) }}><img src="/images/client/navi_menu.png" width="18" height="12" alt="メニュー" /></a>
                                <a href="javascript:void(0)" className={style['headerbar-sp__close']} onClick={() => { setOpenClientMenu(!openClientMenu) }}><img src="/images/client/navi_close.png" width="16" height="16" alt="閉じる" /></a>

                                <div className={style['headermenu-sp']}>
                                    <ul className={style['headermenu-sp__list']}>
                                        <li className={[style['headermenu-sp__list__item'], style['home']].join(' ')}><a href="/client/top">ホーム</a></li>
                                        <li className={[style['headermenu-sp__list__item'], style['offer']].join(' ')}><a href="/client/job?tab=0">オファー管理</a></li>
                                        <li className={[style['headermenu-sp__list__item'], style['message']].join(' ')}><a href="/client/message">メッセージ管理</a></li>
                                        <li className={[style['headermenu-sp__list__item'], style['cast']].join(' ')}><a href="/client/cast/search">キャスト検索</a></li>
                                        <li className={[style['headermenu-sp__list__item'], style['settlement']].join(' ')}><a href="/client/settlement">決済履歴</a></li>
                                        <li className={[style['headermenu-sp__list__item'], style['edit']].join(' ')}><a href="/client/edit">アカウント設定</a></li>
                                    </ul>
                                    <a href="/client/cast-confirm" className={style['headermenu-sp__fav']}><span>お気に入りリスト</span></a>
                                    <a href="/client/create/offer" className={style['headermenu-sp__makeoffer']}><span>新規オファー作成</span></a>
                                    <a href="/client/logout" className={style['headermenu-sp__logout']}><span>ログアウト</span></a>
                                </div>
                            </> :
                                <>
                                    <a href="javascript:void(0)" className={style['headerbar-sp__btn']} onClick={() => { setOpenClientMenu(!openClientMenu) }}><img src="/images/client/navi_menu.png" width="18" height="12" alt="メニュー" /></a>
                                    <a href="javascript:void(0)" className={style['headerbar-sp__close']} style={{ display: 'none' }} onClick={() => { setOpenClientMenu(!openClientMenu) }}><img src="/images/client/navi_close.png" width="16" height="16" alt="閉じる" /></a>
                                </>}
                        </li>
                    </ul>
                </div>
            </div>

        </>

    )
}
export default LoginHeaderSP;