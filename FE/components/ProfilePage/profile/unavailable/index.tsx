import Header from "../../../client/common/loginHeader";
import stylePage from './headerUnavailable.module.css'
import Footer from '../../Footer/default';
import FooterAlliance from '../../Footer/alliance';

const Unavaiable = ({ data, client, castgenreList }: any) => {
    return (
        <><div className={stylePage['area-pubprof']}>
            <div className={[stylePage['area-pubprof-pc'], stylePage.pc].join(' ')}>
                <div className={stylePage['area-pubprof-main']}>
                    <Header data={data} client={client} />
                    <div className={stylePage['area-pubprof-top']}>
                        <div className={stylePage['area-undefined']}>
                            <div className={stylePage['lp-prof-undefined']}>
                                <div className={stylePage['lp-prof-undefined__wrap']}>
                                    <p className={stylePage['lp-prof-undefined__text']}></p>
                                    <p className={stylePage['lp-prof-undefined__catch']}>このアカウントは一般非公開です</p>
                                    <p className={stylePage['lp-prof-undefined__catch']}>【<a href="/client/login-form" style={{color:'#51b8b9'  , borderBottomWidth:'1px', borderStyle:'solid'}}>クラウドキャスティングにログイン</a>】してご確認ください</p>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <div className={[stylePage['area-pubprof-sp'], stylePage.sp].join(' ')}>
                <Header data={data} client={client} />
                <div className={stylePage['area-pubprof-top']}>
                    <div className={stylePage['area-undefined']}>
                        <div className={stylePage['lp-prof-undefined']}>
                            <div className={stylePage['lp-prof-undefined__wrap']}>
                                <p className={stylePage['lp-prof-undefined__text']}></p>
                                <p className={stylePage['lp-prof-undefined__catch']}>このアカウントは一般非公開です</p>
                                <p className={stylePage['lp-prof-undefined__catch']}>【<a href="/client/login-form" style={{color:'#51b8b9'  , borderBottomWidth:'1px', borderStyle:'solid'}}>クラウドキャスティングにログイン</a>】してご確認ください</p>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
        {!data.isAlliance ? <Footer data={data} castgenreList={castgenreList}></Footer> : <FooterAlliance footer={data.alliance} />}
        </>
    )
}

export default Unavaiable;