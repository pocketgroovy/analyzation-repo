import style from './css/error/error.module.css'
import { NextPage } from 'next';
import TagManager from 'react-gtm-module';
import { useEffect } from 'react';
const Error: NextPage = () => {
    useEffect(() => {
        TagManager.initialize({ gtmId: 'GTM-K6DXPC6' });
      }, []);
    return (

        <div>
            <head>
                <meta name="viewport" content="width=device-width, initial-scale=1" />
                <title>500 Internal Server Error</title>
            </head>

            <div className={style['error-page']}>
                <div className={style['error-page__logo']}>
                    <a href="/"><img src="../images/client/logo_gray_377x37_3x.png" alt="" /></a>
                </div>
                <div className={style['error-page__box']}>

                    <h1>500 Internal Server Error</h1>

                    <h2>ERROR!!</h2>

                    <p>エラーが発生しました。<br />
                        時間をおいてもう一度操作してください。</p>

                    <aside>
                        <p className={style['btn']}><a href="/contact/" className={style['error-page__client']}>クライアントのお問い合わせはこちら</a></p>
                        <p className={style['btn']}><a href="/cast/support" className={style['error-page__cast']}>キャストのお問い合わせはこちら</a></p>
                    </aside>

                </div>
            </div>

        </div>
    );
};
export default Error