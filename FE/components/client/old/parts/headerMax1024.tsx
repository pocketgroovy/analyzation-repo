import style from '../../../ProfilePage/Header/headerLoginClient/headerLogin.module.css';
import { castCategoryGenreValue, categories } from '../../../common/castCategoryGenreValue.js';
import React, { useState } from 'react';
import { useRouter } from 'next/router';

const HeaderMax1024 = ({ genre, isLogin }: any) => {
    const [searchKeyword, setSearchKeyword] = useState<any>('');
    const [push, setPush] = useState<any>(false);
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
            <div className={[style['menucover'], style['max1024'], push ? style.on : null].join(' ')}></div>
            <a href="javascript:void(0)"
                className={[style['header-hbgbtn'], style['max1024'], push ? style.pushed : null].join(' ')}
                onClick={() => { setPush(!push) }}></a>

            <div className={[style['menupanel'], style['max1024'], push ? style.open : null].join(' ')}>
                <div className={style['menupanel__inner']}>
                    <div className={style['menupanel__head']}>
                        <a href="/client/login-form" className={style['menupanel__login']}><span>ログイン</span></a>
                        <a href="/client/public/register" className={style['menupanel__signin']}>無料で新規登録</a>
                        <form className={style['menupanel__search']} style={{ fontFamily: "inherit" }}
                            onSubmit={onHandleSearchKeyword}>
                            <input type="text" placeholder="キャスト検索" value={searchKeyword}
                                onChange={(e) => setSearchKeyword(e.target.value)} />
                            <a href="javascript:void(0)" onClick={onHandleSearchKeyword}></a>
                        </form>
                    </div>
                    <ul className={style['hbgmenu']}>
                        <li className={style['hbgmenu__item']}><a href="/">HOME</a></li>
                        <li className={style['hbgmenu__item']}>
                            <a href="/category">ジャンルから探す</a>
                            {castCategoryGenreValue.map((category: any, index: any) => {
                                <ul className={style['hbgmenu__child']}>
                                    <li className={style['hbgmenu__child__item']}>
                                        <a href="javascript:void(0)" onClick={() => { categories[index] = !categories[index] }}>{category.label}</a>
                                        {categories[index] ? <ul className={style['hbgmenu__grandchild']}>
                                            <li className={style['hbgmenu__grandchild__item']}><a href={`/genre/${category.code}`}>{category.label}</a></li>
                                            {category.map((genre: any, index: any) => { <li className={style['hbgmenu__grandchild__item']}><a href={`/castlist/${genre.code}`}>{genre.label}</a></li> })}
                                        </ul> : null}
                                    </li>
                                </ul>
                            })}
                        </li>
                    </ul>
                    <div className={style['sp-alliancemenu']}>
                        <h3 className={style['sideheading']}><a href="/collaboration" style={{ fontSize: "24px", fontWeight: "300" }}>注目のコラボ</a></h3>
                        <ul className={style['sidemenu']}>
                            <li className={[style['sidemenu__item'], style['flexbox']].join(' ')}><a href="/collaboration/benesse">
                                <img src="/images/client/alliance/logo_39.png" alt="ベネッセ サンキュ！" />
                                <span className={style['sidemenu__item__text']}>30代主婦支持率No.1<br />生活情報誌</span>
                            </a></li>
                            <li className={[style['sidemenu__item'], style['flexbox']].join(' ')}><a href="/collaboration/with">
                                <img src="/images/client/alliance/logo_with.png" alt="with girls" />
                                <span className={style['sidemenu__item__text']}>オシゴト女子の為の<br />ファッション誌</span>
                            </a></li>
                            <li className={[style['sidemenu__item'], style['flexbox']].join(' ')}><a href="/collaboration/vivigirl">
                                <img src="/images/client/alliance/logo_vivi.png" alt="ViVigirl" />
                                <span className={style['sidemenu__item__text']}>最新トレンド満載の<br />ファッション誌</span>
                            </a></li>
                            <li className={[style['sidemenu__item'], style['flexbox']].join(' ')}><a href="/collaboration/album">
                                <img src="/images/client/alliance/logo_album.png" alt="ALBUM" />
                                <span className={style['sidemenu__item__text']}>フォロワー48万超！<br />超人気サロン</span>
                            </a></li>
                        </ul>
                        <div className={[style['sidetextlink'], style['text-right']].join(' ')}><a href="/collaboration">注目のコラボ一覧</a></div>
                    </div>

                    <div className={style['menupanel__footer']}>
                        <div className={style['panelhelplink']}><a href="https://guide.cloudcasting.jp">ヘルプ・ご利用ガイド</a></div>
                        <div className={style['paneltel']}>
                            <p className={style['paneltel__tel']}>050-3816-4240</p>
                            <p className={style['paneltel__caption']}>受付時間 10:00 - 18:00（土日祝休み）</p>
                        </div>
                        <div className={[style['sidebnr'], style['white']].join(' ')}><a href="/contact/">メールでのお問い合わせ</a></div>
                    </div>
                </div>
            </div>
        </>

    )
}
export default HeaderMax1024;