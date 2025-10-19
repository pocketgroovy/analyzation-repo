import LeftContent from './leftContent'
import RightContent from './rightContent'
import ButtonArea from './buttonArea'
import LoginBanner from './loginBanner'
import Tab from './tabs'
import style from './style/style.module.css'

const TopContent = ({
  data,
  profileCode,
  goToTab,
  alliance,
  isLikeModel,
  onClickLikeModel,
  onClickOffer,
  active,
  onChangeTab,
}: any) => {
  return (
    <>
      <div className={style['main-content']}>
        <LeftContent data={data} profileCode={profileCode} />
        <RightContent
          goToTab={goToTab}
          alliance={alliance}
          isLogin={data?.isLogin}
          data={data}
          profileCode={profileCode}
        />
      </div>
      <ButtonArea
        isLikeModel={isLikeModel}
        onClickLikeModel={onClickLikeModel}
        onClickOffer={onClickOffer}
        data={data}
      />
      {!alliance && (
        <div className={style['sp']}>
          <LoginBanner isLogin={data?.isLogin} goToTab={goToTab} />
        </div>
      )}
      <div className="section-tab" style={{ scrollMarginTop: 63 }}>
        <Tab active={active} onChangeTab={onChangeTab} isLogin={data?.isLogin} />
      </div>
    </>
  )
}

export default TopContent
