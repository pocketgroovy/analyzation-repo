import style from './style.module.css'
import 'react-image-lightbox/style.css'
import { changeUrlImageToIcon } from 'utils/formats'
const CastPhoto = ({ image, onSelect, isSmallImg }: any) => {
  return (
    <>
      <li className={`${style['mypage-castprof-upimg__item']} ${style['usrimg_s']}`} onClick={onSelect}>
        {isSmallImg ? (
          <a style={{ backgroundImage: `url(${changeUrlImageToIcon(image.src)})` }}></a>
        ) : (
          <a style={{ backgroundImage: `url(${image.src})` }}></a>
        )}
        <span className={style['mypage-castprof-upimg__zoom']} onClick={onSelect}></span>
      </li>
    </>
  )
}

export default CastPhoto
