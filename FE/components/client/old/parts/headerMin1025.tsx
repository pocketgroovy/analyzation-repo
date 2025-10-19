import style from '../../../ProfilePage/Header/headerLoginClient/headerLogin.module.css'
import React, { useState } from 'react';
import { useRouter } from 'next/router';
const HeaderMin1025 = ({ isLogin, noSearch, client }: any) => {
    const [searchKeyword, setSearchKeyword] = useState<any>('');
    const router = useRouter();

    const onHandleSearchKeyword = () => {
        if (isLogin) {
            if (searchKeyword != '' && searchKeyword != null) router.push(`/client/cast/search?word=${searchKeyword}`);
            else router.push('/client/cast/search');
        } else {
            if (searchKeyword != '' && searchKeyword != null) router.push(`/client/home/search?keyword=${searchKeyword}`);
            else router.push('/client/home/search');
        }
    };
    return (
        <>
            <div className={style['header-bl__content']}>

                {noSearch ? null : <>
                    <form className={style['header-searchbox']}>
                        <input type="text" className={style['header-searchbox__input']} placeholder="キャスト検索" value={searchKeyword}
                            onChange={(e) => setSearchKeyword(e.target.value)} />
                        <a href="javascript:void(0)" className={style['header-searchbox__btn']} onClick={onHandleSearchKeyword}></a>
                    </form>
                </>}

                <ul className={style['header-menu']}>


                    {isLogin ? <>
                        <li className={[style['header-menu__item'], style['fav']].join(' ')}><a href="/client/cast-confirm"><span>お気に入りリスト</span></a></li>
                        <li className={[style['header-menu__item'], style['makeoffer']].join(' ')}><a href="/client/create/offer"><span>新規オファー作成</span></a></li>

                        <li className={[style['header-menu__item'], style['account']].join(' ')}>
                            <label className={style['header-menu__account-name']} htmlFor="dropmenu">
                                <span className={style['header-menu__account-icon']} style={{ backgroundImage: client.icon ? `url(/uploaded/client/${client.id}/${client.token}/${client.icon})` : "url('/images/client/icon_noImage_register.png')" }}></span>
                                {client.companyName}
                            </label>
                            <input type="checkbox" id="dropmenu" />
                            <ul className={style['header-menu__drop']}>
                                <li><a href="/client/edit">アカウント設定</a></li>
                                <li><a href="https://guide.cloudcasting.jp" target="_blank" rel="noopener noreferrer">ヘルプ・ご利用ガイド</a></li>
                                <li><a href="/contact/">お問い合わせ</a></li>
                                <li><a href="/client/notification">お知らせ</a></li>
                                <li><a href="/client/logout">ログアウト</a></li>
                            </ul>
                        </li>

                    </> :
                        <>
                            <li className={[style['header-menu__item'], style['person']].join(' ')}><a href="/client/login-form">ログイン</a></li>
                            <li className={[style['header-menu__item'], style['greenbtn']].join(' ')}>
                                <a href="/client/public/register">無料で新規登録</a>
                                <div className={style['header-signup']}>
                                    <ul className={style['header-signup__list']}>
                                        <li className={style['header-signup__client']}><a href="/client/public/register">企業の方はこちら</a></li>
                                        <li className={style['header-signup__cast']}><a href="/cast/" target="_blank" rel="noopener noreferrer">キャストの方はこちら</a></li>
                                    </ul>
                                </div>
                            </li>
                        </>}

                </ul>
            </div>
        </>

    )
}
export default HeaderMin1025;