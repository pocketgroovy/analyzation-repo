import style from './style/buttonArea.module.css'
import LocalStorage from 'services/localstorage'

type Props = {
  data: any
  isLikeModel: boolean
  onClickLikeModel: () => void
  onClickOffer: () => void
}

const ButtonArea: React.FC<Props> = ({ data, isLikeModel, onClickLikeModel, onClickOffer }) => {
  const onHandleContact = () => {
    LocalStorage.setContactAppointmentCast(`${data?.model?.name} (${data?.model?.profileCode})`)
  }

  return (
    <>
      <div className={style['button-area']}>
        {(!data?.isAlliance || data?.isAllianceCast) && (
          <div className={`${style['offer-button']} ${style['button-container']}`} onClick={onClickOffer}>
            <p className={style['button-link-offer']}>このキャストにオファーする</p>
          </div>
        )}
        <div className={style['contact-button-1']}>
          <div className={style['icon-message']}></div>
          <div onClick={onHandleContact}>
            <a href="/contact/" className={style['button-link']}>
              このキャストについてお問い合わせ
            </a>
          </div>
        </div>

        {(!data?.isAlliance || data?.isAllianceCast) && (
          <>
            {!isLikeModel && (
              <div className={style['button-like']} onClick={onClickLikeModel}>
                <div className={style['icon-heart']}></div>
                <p className={style['button-link']}>お気に入り登録</p>
              </div>
            )}
            {isLikeModel && (
              <div className={style['button-liked']} onClick={onClickLikeModel}>
                <div className={style['icon-heart-liked']}></div>
                <p className={style['button-link']}>登録済み</p>
              </div>
            )}
          </>
        )}
      </div>
    </>
  )
}

export default ButtonArea
