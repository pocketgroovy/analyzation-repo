import style from '../../../ProfilePage/Header/headerLoginClient/headerLogin.module.css'
const HeaderLogo = ({ isLogin }: any) => {
    return (
        <>

            <h1 className={style["header-bl__logo"]}><a href={isLogin ? '/client/top' : '/'}>
                <img src="/images/client/after201909/beforelogin/logo.png" alt="クラウドキャスティング" className={style["logo_normal"]} />
                <img src="/images/client/after201909/beforelogin/logo_white.png" alt="クラウドキャスティング" className={style["logo_white"]} />
            </a></h1>


        </>

    )
}
export default HeaderLogo;