
import HeaderLogo from "../old/parts/headerLogo";
import HeaderMax1024 from "../old/parts/headerMax1024";
import HeaderMin1025 from "../old/parts/headerMin1025";
import LoginHeaderSP from "../old/parts/loginHeaderSp";
import style from '../../ProfilePage/Header/headerLoginClient/headerLogin.module.css'
const Header = ({ data, client }: any) => {
    return (
        <header className={style["header-bl"]}>
            <HeaderLogo isLogin={data.isLogin} />
            <HeaderMin1025 isLogin={data.isLogin} noSearch={data.noSearch} client={client} />
            {data.isLogin ? <LoginHeaderSP /> : <HeaderMax1024 categories={data.categories} genre={data.genre} />}

            </header>

    )
}
export default Header;